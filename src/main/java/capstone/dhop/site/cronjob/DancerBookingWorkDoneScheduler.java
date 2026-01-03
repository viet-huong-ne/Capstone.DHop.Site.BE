package capstone.dhop.site.cronjob;

import static capstone.dhop.site.model.enums.NotificationEventEnum.BOOKING_COMPLETED;

import capstone.dhop.site.event.NotificationEvent;
import capstone.dhop.site.mapper.NotificationMapper;
import capstone.dhop.site.model.Booking;
import capstone.dhop.site.model.CrewDanceGroup;
import capstone.dhop.site.model.Status;
import capstone.dhop.site.model.enums.StatusEnum;
import capstone.dhop.site.repository.BookingCrewAssignmentRepository;
import capstone.dhop.site.repository.BookingRepository;
import capstone.dhop.site.service.interfaces.BookingPayoutService;
import capstone.dhop.site.service.interfaces.CrewAvailabilityService;
import capstone.dhop.site.service.interfaces.StatusHelperService;
import java.math.BigDecimal;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.List;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
@RequiredArgsConstructor
@Slf4j(topic = "Dancer Booking WorkDone Scheduler")
public class DancerBookingWorkDoneScheduler {

    private final BookingRepository bookingRepository;
    private final StatusHelperService statusHelperService;
    private final ApplicationEventPublisher applicationEventPublisher;
    private final BookingPayoutService bookingPayoutService;
    private final BookingCrewAssignmentRepository bookingCrewAssignmentRepository;
    private final CrewAvailabilityService crewAvailabilityService;

    // Chạy mỗi giờ: auto-complete các booking dancer ở trạng thái WORK_DONE quá 12h (không ở complain)
    @Scheduled(cron = "0 15 * * * ?")
    @Transactional
    public void autoCompleteWorkDone() {
        Instant expiredTime = Instant.now().minus(12, ChronoUnit.HOURS);
        log.info("Checking dancer bookings WORK_DONE before: {}", expiredTime);

        List<Booking> bookings = bookingRepository.findWorkDoneDancerBefore(expiredTime);
        Status completeStatus = statusHelperService.get(StatusEnum.BOOKING_COMPLETE);

        for (Booking booking : bookings) {
            // Bỏ qua nếu đang complain (có complain chưa completed/deny)
            if (booking.getBookingComplain() != null
                    && booking.getBookingComplain().stream()
                            .anyMatch(c -> c.getStatus() != null
                                    && !StatusEnum.COMPLAIN_COMPLETED
                                            .getName()
                                            .equals(c.getStatus().getStatusName())
                                    && !StatusEnum.COMPLAIN_DENY
                                            .getName()
                                            .equals(c.getStatus().getStatusName()))) {
                continue;
            }

            try {
                booking.setPreviousStatus(booking.getStatus());
                booking.setStatus(completeStatus);
                bookingRepository.save(booking);

                // Trả trạng thái crew gốc về ACTIVE để nhận booking mới
                releaseCrewToActive(booking);

                // ====== Xử lý chuyển tiền khi booking hoàn thành ======
                boolean payoutSuccess = false;
                BigDecimal payoutAmount = BigDecimal.ZERO;

                if (booking.getDancer() != null
                        && booking.getPrice() != null
                        && booking.getBasePrice() != null
                        && booking.getPlatformFee() != null) {
                    try {
                        // Thực hiện payout cho dancer
                        bookingPayoutService.payDancerForBooking(booking);
                        // Tính providerAmount (tiền thực nhận = totalPrice - platformFee)
                        BigDecimal totalPrice = booking.getBasePrice(); // Base price = totalPrice (Option 1)
                        BigDecimal platformFee =
                                booking.getPlatformFee() != null ? booking.getPlatformFee() : BigDecimal.ZERO;
                        payoutAmount = totalPrice.subtract(platformFee);
                        payoutSuccess = true;

                        log.info(
                                "✅ Payout thành công cho booking {}: {} VND (totalPrice: {}, platformFee: {})",
                                booking.getId(),
                                payoutAmount,
                                totalPrice,
                                booking.getPlatformFee());
                    } catch (Exception payoutException) {
                        log.error(
                                "❌ Lỗi khi thực hiện payout cho booking {}: {}",
                                booking.getId(),
                                payoutException.getMessage(),
                                payoutException);
                    }
                } else {
                    log.warn(
                            "⚠️ Booking {} không đủ thông tin để payout (dancer: {}, price: {}, basePrice: {}, platformFee: {})",
                            booking.getId(),
                            booking.getDancer() != null,
                            booking.getPrice(),
                            booking.getBasePrice(),
                            booking.getPlatformFee());
                }

                // Notification cho customer
                String customerUUID = booking.getCustomer().getUserUUID();
                applicationEventPublisher.publishEvent(new NotificationEvent(
                        this,
                        customerUUID,
                        BOOKING_COMPLETED,
                        NotificationMapper.bookingCompleted(booking.getId(), customerUUID)));

                // Notification cho dancer
                if (booking.getDancer() != null && booking.getDancer().getUser() != null) {
                    String dancerUUID = booking.getDancer().getUser().getUserUUID();
                    applicationEventPublisher.publishEvent(new NotificationEvent(
                            this,
                            dancerUUID,
                            BOOKING_COMPLETED,
                            NotificationMapper.bookingCompleted(booking.getId(), dancerUUID)));
                }

                // Ghi log chi tiết về giao dịch
                if (payoutSuccess) {
                    log.info(
                            "✅ Auto-completed booking {} từ WORK_DONE sau 12h. Payout: {} VND cho dancer {} (bookingId: {})",
                            booking.getId(),
                            payoutAmount,
                            booking.getDancer() != null && booking.getDancer().getUser() != null
                                    ? booking.getDancer().getUser().getName()
                                    : "N/A",
                            booking.getId());
                } else {
                    log.warn(
                            "⚠️ Auto-completed booking {} từ WORK_DONE sau 12h nhưng KHÔNG có payout (thiếu thông tin hoặc lỗi)",
                            booking.getId());
                }
            } catch (Exception e) {
                log.error("❌ Lỗi khi auto-complete booking {}: {}", booking.getId(), e.getMessage(), e);
            }
        }
    }

    private void releaseCrewToActive(Booking booking) {
        // ✅ Sử dụng BookingCrewAssignment và cập nhật work status
        if (booking.getCrewAssignments() == null || booking.getCrewAssignments().isEmpty()) {
            return;
        }

        Status completedStatus = statusHelperService.get(StatusEnum.BOOKING_COMPLETE);

        booking.getCrewAssignments().forEach(assignment -> {
            // Update assignment status thành COMPLETED
            assignment.setStatus(completedStatus);

            // ✅ Cập nhật work status của crew dựa trên số booking còn lại
            CrewDanceGroup crew = assignment.getCrew();
            if (crew != null) {
                long activeBookingCount = crewAvailabilityService.countActiveBookings(crew.getId());
                // Trừ 1 vì booking này đang complete (assignment status đã update thành COMPLETED)
                long remainingBookings = activeBookingCount > 0 ? activeBookingCount - 1 : 0;
                updateCrewWorkStatus(crew, remainingBookings);
                log.info(
                        "Auto-complete: Crew ID {} work status updated (remaining active bookings: {})",
                        crew.getId(),
                        remainingBookings);
            }
        });

        bookingCrewAssignmentRepository.saveAll(booking.getCrewAssignments());
    }

    /**
     * ✅ Helper method: Cập nhật work status của crew dựa trên số booking active
     */
    private void updateCrewWorkStatus(CrewDanceGroup crew, long activeBookingCount) {
        Status newWorkStatus;
        if (activeBookingCount == 0) {
            newWorkStatus = statusHelperService.get(StatusEnum.DANCE_CREW_AVAILABLE);
        } else if (activeBookingCount < 3) {
            newWorkStatus = statusHelperService.get(StatusEnum.DANCE_CREW_BUSY);
        } else {
            newWorkStatus = statusHelperService.get(StatusEnum.DANCE_CREW_FULL);
        }
        crew.setWorkStatus(newWorkStatus);
    }
}
