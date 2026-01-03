package capstone.dhop.site.cronjob;

import static capstone.dhop.site.model.enums.NotificationEventEnum.BOOKING_CANCELLED;

import capstone.dhop.site.event.NotificationEvent;
import capstone.dhop.site.mapper.NotificationMapper;
import capstone.dhop.site.model.Booking;
import capstone.dhop.site.model.Status;
import capstone.dhop.site.model.Wallet;
import capstone.dhop.site.model.WalletTransaction;
import capstone.dhop.site.model.enums.StatusEnum;
import capstone.dhop.site.model.enums.WalletTransactionType;
import capstone.dhop.site.repository.BookingRepository;
import capstone.dhop.site.repository.WalletRepository;
import capstone.dhop.site.repository.WalletTransactionRepository;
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

/**
 * Scheduler để tự động hủy booking chưa thanh toán sau 2 ngày (tính từ createdAt).
 * Nếu booking đã thanh toán nhưng chưa accept sau 2 ngày, cũng sẽ bị hủy và refund.
 */
@Component
@RequiredArgsConstructor
@Slf4j(topic = "Booking Auto Cancel Scheduler")
public class BookingAutoCancelScheduler {

    private final BookingRepository bookingRepository;
    private final StatusHelperService statusHelperService;
    private final ApplicationEventPublisher applicationEventPublisher;
    private final WalletRepository walletRepository;
    private final WalletTransactionRepository walletTransactionRepository;

    /**
     * Chạy mỗi giờ để kiểm tra và auto-cancel booking chưa thanh toán sau 2 ngày
     */
    @Scheduled(cron = "0 0 * * * ?") // Chạy mỗi giờ
    @Transactional
    public void autoCancelUnpaidBookings() {
        Instant twoDaysAgo = Instant.now().minus(2, ChronoUnit.DAYS);
        log.info("Checking unpaid bookings created before: {}", twoDaysAgo);

        // Tìm các booking PENDING, chưa thanh toán, tạo trước 2 ngày
        List<Booking> unpaidBookings = bookingRepository.findPendingUnpaidBookingsBefore(twoDaysAgo);

        Status cancelledStatus = statusHelperService.get(StatusEnum.BOOKING_CANCELLED);

        for (Booking booking : unpaidBookings) {
            try {
                log.info("Auto-cancelling unpaid booking {} (created at: {})", booking.getId(), booking.getCreatedAt());

                // Cập nhật status sang CANCELLED
                booking.setStatus(cancelledStatus);
                bookingRepository.save(booking);

                // Gửi notification cho Customer và Dancer
                String customerUUID = booking.getCustomer().getUserUUID();
                applicationEventPublisher.publishEvent(new NotificationEvent(
                        this,
                        customerUUID,
                        BOOKING_CANCELLED,
                        NotificationMapper.bookingPendingAutoCancelledForCustomer(booking.getId(), customerUUID)));

                if (booking.getDancer() != null && booking.getDancer().getUser() != null) {
                    String dancerUUID = booking.getDancer().getUser().getUserUUID();
                    applicationEventPublisher.publishEvent(new NotificationEvent(
                            this,
                            dancerUUID,
                            BOOKING_CANCELLED,
                            NotificationMapper.bookingPendingAutoCancelledForProvider(booking.getId(), dancerUUID)));
                }

                log.info("Auto-cancelled unpaid booking {}", booking.getId());
            } catch (Exception e) {
                log.error("Error auto-cancelling booking {}: {}", booking.getId(), e.getMessage(), e);
            }
        }

        // Tìm các booking đã thanh toán nhưng chưa accept sau 2 ngày
        List<Booking> paidButNotAcceptedBookings = bookingRepository.findPaidButNotAcceptedBookingsBefore(twoDaysAgo);

        for (Booking booking : paidButNotAcceptedBookings) {
            try {
                log.info(
                        "Auto-cancelling paid but not accepted booking {} (created at: {}, paid at: {})",
                        booking.getId(),
                        booking.getCreatedAt(),
                        booking.getPaidAt());

                // Refund 100% cho customer
                if (booking.getCustomerPrice() != null) {
                    Wallet customerWallet = booking.getCustomer().getWallet();
                    BigDecimal refundAmount = booking.getCustomerPrice();

                    // Cộng tiền lại vào wallet
                    customerWallet.setBalance(customerWallet.getBalance().add(refundAmount));
                    walletRepository.save(customerWallet);

                    // Tạo WalletTransaction REFUND
                    Status refundStatus = statusHelperService.get(StatusEnum.WALLET_STATUS_BOOKING_HOLDING);
                    WalletTransaction refundTransaction = WalletTransaction.builder()
                            .wallet(customerWallet)
                            .booking(booking)
                            .type(WalletTransactionType.REFUND)
                            .amount(refundAmount)
                            .description("Hoàn tiền do booking tự động hủy (chưa được accept sau 2 ngày): "
                                    + refundAmount + " VNĐ")
                            .status(refundStatus)
                            .build();
                    walletTransactionRepository.save(refundTransaction);

                    log.info(
                            "Refunded {} VNĐ to customer for auto-cancelled booking {}", refundAmount, booking.getId());
                }

                // Cập nhật status sang CANCELLED
                booking.setStatus(cancelledStatus);
                bookingRepository.save(booking);

                // Gửi notification cho Customer và Dancer
                String customerUUID = booking.getCustomer().getUserUUID();
                applicationEventPublisher.publishEvent(new NotificationEvent(
                        this,
                        customerUUID,
                        BOOKING_CANCELLED,
                        NotificationMapper.bookingPendingAutoCancelledForCustomer(booking.getId(), customerUUID)));

                if (booking.getDancer() != null && booking.getDancer().getUser() != null) {
                    String dancerUUID = booking.getDancer().getUser().getUserUUID();
                    applicationEventPublisher.publishEvent(new NotificationEvent(
                            this,
                            dancerUUID,
                            BOOKING_CANCELLED,
                            NotificationMapper.bookingPendingAutoCancelledForProvider(booking.getId(), dancerUUID)));
                }

                log.info("Auto-cancelled paid but not accepted booking {}", booking.getId());
            } catch (Exception e) {
                log.error("Error auto-cancelling paid booking {}: {}", booking.getId(), e.getMessage(), e);
            }
        }

        log.info(
                "Auto-cancel completed. Cancelled {} unpaid bookings and {} paid but not accepted bookings",
                unpaidBookings.size(),
                paidButNotAcceptedBookings.size());
    }
}
