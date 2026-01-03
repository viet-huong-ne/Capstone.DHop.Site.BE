package capstone.dhop.site.cronjob;

import static capstone.dhop.site.model.enums.NotificationEventEnum.BOOKING_CANCELLED;
import static capstone.dhop.site.model.enums.NotificationEventEnum.BOOKING_REMINDER;

import capstone.dhop.site.event.NotificationEvent;
import capstone.dhop.site.mapper.NotificationMapper;
import capstone.dhop.site.model.*;
import capstone.dhop.site.model.enums.StatusEnum;
import capstone.dhop.site.model.enums.WalletTransactionType;
import capstone.dhop.site.repository.BookingCrewAssignmentRepository;
import capstone.dhop.site.repository.BookingRepository;
import capstone.dhop.site.repository.WalletRepository;
import capstone.dhop.site.service.interfaces.CrewAvailabilityService;
import capstone.dhop.site.service.interfaces.StatusHelperService;
import java.math.BigDecimal;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
@RequiredArgsConstructor
@Slf4j(topic = "Booking Activation Scheduler")
public class BookingActivationScheduler {

    private final BookingRepository bookingRepository;
    private final StatusHelperService statusHelperService;
    private final WalletRepository walletRepository;
    private final ApplicationEventPublisher applicationEventPublisher;
    private final BookingCrewAssignmentRepository bookingCrewAssignmentRepository;
    private final CrewAvailabilityService crewAvailabilityService;
    // Chạy mỗi giờ để:
    // - Nhắc nhở mốc 6h/12h/18h kể từ khi ACTIVATE
    // - Tự động INACTIVATE sau 18h nếu dancer chưa bắt đầu (vẫn ACTIVATE)
    @Scheduled(cron = "0 0 * * * ?")
    @Transactional
    public void autoCancelExpiredActivatedBookings() {
        Instant now = Instant.now();
        Instant expiredTime = now.minus(18, ChronoUnit.HOURS);
        log.info("Checking dancer bookings activated before: {}", expiredTime);

        // Nhắc nhở mốc 6/12/18h
        sendReminders(now);

        var expiredBookings = bookingRepository.findActivatedDancerBefore(expiredTime);

        for (Booking booking : expiredBookings) {
            try {
                log.info(
                        "Auto-inactivating booking {} (activated at: {}, expired 18h)",
                        booking.getId(),
                        booking.getActivatedAt());

                // 1. Cập nhật trạng thái booking thành INACTIVATE
                Status inactivateStatus = statusHelperService.get(StatusEnum.BOOKING_INACTIVATE);
                booking.setPreviousStatus(booking.getStatus());
                booking.setStatus(inactivateStatus);

                // ✅ 2. Cập nhật work status của crew members
                if (booking.getCrewAssignments() != null
                        && !booking.getCrewAssignments().isEmpty()) {
                    Status cancelledStatus = statusHelperService.get(StatusEnum.BOOKING_CANCELLED);

                    for (BookingCrewAssignment assignment : booking.getCrewAssignments()) {
                        // Update assignment status về CANCELLED
                        assignment.setStatus(cancelledStatus);

                        // ✅ Cập nhật work status của crew dựa trên số booking còn lại
                        CrewDanceGroup crew = assignment.getCrew();
                        if (crew != null) {
                            long activeBookingCount = crewAvailabilityService.countActiveBookings(crew.getId());
                            // Trừ 1 vì booking này đang bị cancel (assignment status đã update thành CANCELLED)
                            long remainingBookings = activeBookingCount > 0 ? activeBookingCount - 1 : 0;
                            updateCrewWorkStatus(crew, remainingBookings);
                            log.info(
                                    "Auto-inactivate: Crew ID {} work status updated (remaining active bookings: {})",
                                    crew.getId(),
                                    remainingBookings);
                        }
                    }
                    bookingCrewAssignmentRepository.saveAll(booking.getCrewAssignments());
                }

                // 3. Hoàn tiền cho customer
                if (booking.getPrice() != null && booking.getPrice().compareTo(BigDecimal.ZERO) > 0) {
                    Wallet wallet = booking.getCustomer().getWallet();
                    BigDecimal refundAmount = booking.getPrice();
                    wallet.setBalance(wallet.getBalance().add(refundAmount));
                    walletRepository.save(wallet);

                    // Ghi nhận transaction hoàn tiền
                    Status refundedStatus = statusHelperService.get(StatusEnum.BOOKING_TRANSACTION_REFUNDED);
                    WalletTransaction refundTransaction = WalletTransaction.builder()
                            .wallet(wallet)
                            .booking(booking)
                            .type(WalletTransactionType.REFUND)
                            .amount(refundAmount)
                            .description("Trả lại tiền sau khi tự động chuyển INACTIVATE đơn #" + booking.getId()
                                    + " (quá 18 tiếng chưa bắt đầu làm việc)")
                            .status(refundedStatus)
                            .build();

                    wallet.getTransactions().add(refundTransaction);
                }

                bookingRepository.save(booking);

                // 4. Gửi notification cho customer
                String customerUUID = booking.getCustomer().getUserUUID();
                applicationEventPublisher.publishEvent(new NotificationEvent(
                        this,
                        customerUUID,
                        BOOKING_CANCELLED,
                        NotificationMapper.bookingAutoCancelledForCustomer(booking.getId(), customerUUID)));

                // 5. Gửi notification cho dancer
                if (booking.getDancer() != null && booking.getDancer().getUser() != null) {
                    String dancerUUID = booking.getDancer().getUser().getUserUUID();
                    applicationEventPublisher.publishEvent(new NotificationEvent(
                            this,
                            dancerUUID,
                            BOOKING_CANCELLED,
                            NotificationMapper.bookingAutoCancelledForDancer(booking.getId(), dancerUUID)));
                }

                    log.info("Successfully auto-inactivated booking {}", booking.getId());
            } catch (Exception e) {
                log.error("Error auto-inactivating booking {}: {}", booking.getId(), e.getMessage(), e);
            }
        }

        if (expiredBookings.isEmpty()) {
            log.info("No expired activated dancer bookings found");
        } else {
            log.info("Auto-inactivated {} expired activated dancer bookings", expiredBookings.size());
        }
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

    private void sendReminders(Instant now) {
        var activated = bookingRepository.findAllActivatedDancer();
        long[] thresholds = {6L, 12L, 18L};
        for (Booking booking : activated) {
            if (booking.getActivatedAt() == null) continue;
            double hours = ChronoUnit.MINUTES.between(booking.getActivatedAt(), now) / 60.0;
            for (long t : thresholds) {
                if (hours >= t - 0.5 && hours < t + 0.5) {
                    try {
                        String customerUUID = booking.getCustomer().getUserUUID();
                        applicationEventPublisher.publishEvent(new NotificationEvent(
                                this,
                                customerUUID,
                                BOOKING_REMINDER,
                                NotificationMapper.bookingActivateReminderForCustomer(
                                        booking.getId(), customerUUID, t)));

                        if (booking.getDancer() != null && booking.getDancer().getUser() != null) {
                            String dancerUUID = booking.getDancer().getUser().getUserUUID();
                            applicationEventPublisher.publishEvent(new NotificationEvent(
                                    this,
                                    dancerUUID,
                                    BOOKING_REMINDER,
                                    NotificationMapper.bookingActivateReminderForDancer(
                                            booking.getId(), dancerUUID, t)));
                        }
                    } catch (Exception e) {
                        log.error("Error sending reminder for booking {}: {}", booking.getId(), e.getMessage(), e);
                    }
                    break;
                }
            }
        }
    }
}
