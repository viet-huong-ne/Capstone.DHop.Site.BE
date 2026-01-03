package capstone.dhop.site.cronjob;

import static capstone.dhop.site.model.enums.NotificationEventEnum.BOOKING_CANCELLED;

import capstone.dhop.site.event.NotificationEvent;
import capstone.dhop.site.mapper.NotificationMapper;
import capstone.dhop.site.model.Booking;
import capstone.dhop.site.model.BookingCrewAssignment;
import capstone.dhop.site.model.CrewDanceGroup;
import capstone.dhop.site.model.Status;
import capstone.dhop.site.model.TrainingSession;
import capstone.dhop.site.model.Wallet;
import capstone.dhop.site.model.WalletTransaction;
import capstone.dhop.site.model.enums.StatusEnum;
import capstone.dhop.site.model.enums.WalletTransactionType;
import capstone.dhop.site.repository.BookingCrewAssignmentRepository;
import capstone.dhop.site.repository.BookingRepository;
import capstone.dhop.site.repository.WalletRepository;
import capstone.dhop.site.repository.WalletTransactionRepository;
import capstone.dhop.site.service.interfaces.CrewAvailabilityService;
import capstone.dhop.site.service.interfaces.StatusHelperService;
import capstone.dhop.site.service.interfaces.TrainingSessionService;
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
@Slf4j(topic = "Tự động huỷ booking sau 12h khi chưa được xác nhận")
public class BookingScheduler {
    private final BookingRepository bookingRepository;
    private final StatusHelperService statusHelperService;
    private final WalletRepository walletRepository;
    private final WalletTransactionRepository walletTransactionRepository;
    private final ApplicationEventPublisher applicationEventPublisher;
    private final TrainingSessionService trainingSessionService;
    private final BookingCrewAssignmentRepository bookingCrewAssignmentRepository;
    private final CrewAvailabilityService crewAvailabilityService;

    @Scheduled(cron = "0 0 0 * * *")
    @Transactional
    public void autoCancelUnconfirmedBookings() {
        Instant expiredTime = Instant.now().minus(12, ChronoUnit.HOURS);
        var expiredBookings = bookingRepository.findAllPendingBefore(expiredTime);

        for (Booking booking : expiredBookings) {
            try {
                booking.setStatus(statusHelperService.get(StatusEnum.BOOKING_CANCELLED));

                // Cập nhật trạng thái tất cả TrainingSession thành CANCELLED để release lịch
                if (booking.getTrainingSessions() != null
                        && !booking.getTrainingSessions().isEmpty()) {
                    var sessionCancelledStatus = statusHelperService.get(StatusEnum.SESSION_CANCELLED);
                    for (TrainingSession session : booking.getTrainingSessions()) {
                        session.setStatus(sessionCancelledStatus);
                    }
                }

                // ✅ Cập nhật work status của crew assignments khi auto-cancel booking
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
                                    "Auto-cancel: Crew ID {} work status updated (remaining active bookings: {})",
                                        crew.getId(),
                                        remainingBookings);
                        }
                    }
                    bookingCrewAssignmentRepository.saveAll(booking.getCrewAssignments());
                }

                // Hoàn tiền cho customer
                if (booking.getPrice() != null
                        && booking.getPrice().compareTo(BigDecimal.ZERO) > 0
                        && booking.getCustomer() != null
                        && booking.getCustomer().getWallet() != null) {
                    Wallet wallet = booking.getCustomer().getWallet();
                    BigDecimal refundAmount = booking.getPrice();
                    wallet.setBalance(wallet.getBalance().add(refundAmount));
                    walletRepository.save(wallet);

                    // Tìm WalletTransaction HOLDING ban đầu và cập nhật status
                    wallet.getTransactions().stream()
                            .filter(tx -> tx.getBooking() != null
                                    && tx.getBooking().getId().equals(booking.getId())
                                    && tx.getType() == WalletTransactionType.HOLDING)
                            .findFirst()
                            .ifPresent(holdingTx -> {
                                Status refundedStatus =
                                        statusHelperService.get(StatusEnum.BOOKING_TRANSACTION_REFUNDED);
                                holdingTx.setStatus(refundedStatus);
                            });

                    // Tạo WalletTransaction REFUND
                    Status refundStatus = statusHelperService.get(StatusEnum.BOOKING_TRANSACTION_REFUNDED);
                    WalletTransaction refundTransaction = WalletTransaction.builder()
                            .wallet(wallet)
                            .booking(booking)
                            .type(WalletTransactionType.REFUND)
                            .amount(refundAmount)
                            .description("Trả lại tiền sau khi tự động hủy đơn #" + booking.getId()
                                    + " (quá 12 tiếng chưa được xác nhận)")
                            .status(refundStatus)
                            .build();
                    wallet.getTransactions().add(refundTransaction);
                    walletTransactionRepository.save(refundTransaction);

                    // Cập nhật BookingTransaction status
                    booking.getBookingTransactions().stream()
                            .filter(bt -> StatusEnum.BOOKING_TRANSACTION_PENDING
                                    .getName()
                                    .equals(bt.getStatus().getStatusName()))
                            .findFirst()
                            .ifPresent(bt -> {
                                bt.setStatus(statusHelperService.get(StatusEnum.BOOKING_TRANSACTION_REFUNDED));
                                bt.setType("Đơn hàng đã bị tự động hủy (quá 12 tiếng), tiền đã được hoàn lại");
                            });
                }

                bookingRepository.save(booking);

                // Gửi notification cho customer
                String customerUUID = booking.getCustomer().getUserUUID();
                applicationEventPublisher.publishEvent(new NotificationEvent(
                        this,
                        customerUUID,
                        BOOKING_CANCELLED,
                        NotificationMapper.bookingPendingAutoCancelledForCustomer(booking.getId(), customerUUID)));

                // Gửi notification cho dancer (nếu là dancer booking)
                if (booking.getDancer() != null && booking.getDancer().getUser() != null) {
                    String dancerUUID = booking.getDancer().getUser().getUserUUID();
                    applicationEventPublisher.publishEvent(new NotificationEvent(
                            this,
                            dancerUUID,
                            BOOKING_CANCELLED,
                            NotificationMapper.bookingPendingAutoCancelledForProvider(booking.getId(), dancerUUID)));
                }

                // Gửi notification cho choreographer (nếu là choreographer booking)
                if (booking.getChoreography() != null
                        && booking.getChoreography().getUser() != null) {
                    String choreographerUUID =
                            booking.getChoreography().getUser().getUserUUID();
                    applicationEventPublisher.publishEvent(new NotificationEvent(
                            this,
                            choreographerUUID,
                            BOOKING_CANCELLED,
                            NotificationMapper.bookingPendingAutoCancelledForProvider(
                                    booking.getId(), choreographerUUID)));
                }

                log.info("Booking {} auto-cancelled and refunded (12h timeout)", booking.getId());
            } catch (Exception e) {
                log.error("Error auto-cancelling booking {}: {}", booking.getId(), e.getMessage(), e);
            }
        }

        if (expiredBookings.isEmpty()) {
            log.info("No expired pending bookings found");
        } else {
            log.info("Auto-cancelled {} expired pending bookings", expiredBookings.size());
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

    @Scheduled(cron = "0 0 0 * * *")
    @Transactional
    public void autoRefundWhenBookingCancel() {
        List<Booking> bookingList = bookingRepository.findChoreographerBooking();
        for (Booking booking : bookingList) {
            trainingSessionService.checkCountTrainingSession(booking.getId());
        }
        ;
    }
}
