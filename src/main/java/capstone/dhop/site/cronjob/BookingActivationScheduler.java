package capstone.dhop.site.cronjob;

import static capstone.dhop.site.model.enums.NotificationEventEnum.BOOKING_CANCELLED;

import capstone.dhop.site.event.NotificationEvent;
import capstone.dhop.site.mapper.NotificationMapper;
import capstone.dhop.site.model.Booking;
import capstone.dhop.site.model.CrewDanceGroup;
import capstone.dhop.site.model.Status;
import capstone.dhop.site.model.Wallet;
import capstone.dhop.site.model.WalletTransaction;
import capstone.dhop.site.model.enums.StatusEnum;
import capstone.dhop.site.model.enums.WalletTransactionType;
import capstone.dhop.site.repository.BookingRepository;
import capstone.dhop.site.repository.WalletRepository;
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

    // Chạy mỗi giờ để kiểm tra booking quá 48 tiếng
    @Scheduled(cron = "0 0 * * * ?")
    @Transactional
    public void autoCancelExpiredActivatedBookings() {
        Instant expiredTime = Instant.now().minus(48, ChronoUnit.HOURS);
        log.info("Checking for bookings activated before: {}", expiredTime);

        var expiredBookings = bookingRepository.findAllActivatedBefore(expiredTime);

        for (Booking booking : expiredBookings) {
            try {
                log.info(
                        "Auto-cancelling booking {} (activated at: {}, expired)",
                        booking.getId(),
                        booking.getActivatedAt());

                // 1. Cập nhật trạng thái booking thành CANCELLED
                Status cancelledStatus = statusHelperService.get(StatusEnum.BOOKING_CANCELLED);
                booking.setStatus(cancelledStatus);

                // 2. Cập nhật status của crew members về DANCE_CREW_ACTIVE
                Status crewActiveStatus = statusHelperService.get(StatusEnum.DANCE_CREW_ACTIVE);
                if (booking.getCrewDanceGroups() != null) {
                    for (CrewDanceGroup crew : booking.getCrewDanceGroups()) {
                        crew.setStatus(crewActiveStatus);
                        // Nếu có link về member gốc, cập nhật status member gốc
                        if (crew.getOriginalCrew() != null) {
                            crew.getOriginalCrew().setStatus(crewActiveStatus);
                        }
                    }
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
                            .description("Trả lại tiền sau khi tự động hủy đơn #" + booking.getId()
                                    + " (quá 48 tiếng chưa bắt đầu làm việc)")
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

                log.info("Successfully auto-cancelled booking {}", booking.getId());
            } catch (Exception e) {
                log.error("Error auto-cancelling booking {}: {}", booking.getId(), e.getMessage(), e);
            }
        }

        if (expiredBookings.isEmpty()) {
            log.info("No expired activated bookings found");
        } else {
            log.info("Auto-cancelled {} expired activated bookings", expiredBookings.size());
        }
    }
}
