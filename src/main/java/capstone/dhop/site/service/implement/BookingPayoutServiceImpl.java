package capstone.dhop.site.service.implement;

import capstone.dhop.site.exception.ApplicationException;
import capstone.dhop.site.exception.ErrorConstant;
import capstone.dhop.site.model.*;
import capstone.dhop.site.model.enums.StatusEnum;
import capstone.dhop.site.model.enums.WalletTransactionType;
import capstone.dhop.site.repository.PlatformWalletRepository;
import capstone.dhop.site.repository.WalletRepository;
import capstone.dhop.site.repository.WalletTransactionRepository;
import capstone.dhop.site.service.interfaces.BookingPayoutService;
import capstone.dhop.site.service.interfaces.StatusHelperService;
import jakarta.transaction.Transactional;
import java.math.BigDecimal;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
@Slf4j(topic = "Booking Payout Service")
@Transactional
class BookingPayoutServiceImpl implements BookingPayoutService {

    private final WalletRepository walletRepository;
    private final WalletTransactionRepository walletTransactionRepository;
    private final PlatformWalletRepository platformWalletRepository;
    private final StatusHelperService statusHelperService;

    @Override
    public void payDancerForBooking(Booking booking) {
        if (booking == null || booking.getDancer() == null) {
            log.warn("payDancerForBooking called with invalid booking or missing dancer");
            return;
        }
        processPaymentToDancer(booking);
    }

    @Override
    public void payChoreographerForBooking(Booking booking) {
        if (booking == null || booking.getChoreography() == null) {
            log.warn("payChoreographerForBooking called with invalid booking or missing choreography");
            return;
        }
        processPaymentToChoreographer(booking);
    }

    /**
     * Xử lý chuyển tiền cho dancer khi booking hoàn thành
     * - Tách tiền thành 2 phần: basePrice (tiền provider nhận) và platformFee (phí nền tảng)
     * - Chuyển basePrice vào ví dancer (providerAmount = basePrice)
     * - Chuyển platformFee vào ví nền tảng (platform wallet)
     * - Lưu ý: basePrice = customerPrice - platformFee, platformFee = 20% của customerPrice
     * - Tìm WalletTransaction HOLDING ban đầu và cập nhật status
     * - Tạo WalletTransaction PAYMENT cho dancer và platform
     * - Cập nhật BookingTransaction status thành SUCCESS
     */
    private void processPaymentToDancer(Booking booking) {
        // Lấy dancer và wallet của dancer
        Dancer dancer = booking.getDancer();
        User dancerUser = dancer.getUser();
        Wallet dancerWallet = dancerUser.getWallet();

        if (dancerWallet == null) {
            log.warn("Dancer wallet not found for booking ID: {}", booking.getId());
            return;
        }

        // Lấy totalPrice (basePrice sau khi sửa = totalPrice) và platformFee
        BigDecimal totalPrice = booking.getBasePrice(); // Base price = totalPrice (Option 1)
        BigDecimal platformFee = booking.getPlatformFee();

        // Validate
        if (totalPrice == null || totalPrice.compareTo(BigDecimal.ZERO) <= 0) {
            log.warn("Base price (totalPrice) is invalid for booking ID: {}", booking.getId());
            return;
        }
        if (platformFee == null) {
            platformFee = BigDecimal.ZERO;
        }

        // Tính providerAmount (tiền thực nhận của provider sau khi trừ platform fee)
        BigDecimal providerAmount = totalPrice.subtract(platformFee);

        // Tìm WalletTransaction HOLDING ban đầu của booking này
        WalletTransaction holdingTransaction = booking.getCustomer().getWallet().getTransactions().stream()
                .filter(tx -> tx.getBooking() != null
                        && tx.getBooking().getId().equals(booking.getId())
                        && tx.getType() == WalletTransactionType.HOLDING)
                .findFirst()
                .orElse(null);

        // Cập nhật trạng thái của WalletTransaction HOLDING thành PAYED (nếu tìm thấy và chưa được xử lý)
        if (holdingTransaction != null) {
            String currentStatus = holdingTransaction.getStatus() != null
                    ? holdingTransaction.getStatus().getStatusName()
                    : null;

            // Chỉ update nếu chưa được xử lý (chưa REFUNDED hoặc PAYED)
            if (!StatusEnum.BOOKING_TRANSACTION_REFUNDED.getName().equals(currentStatus)
                    && !StatusEnum.WALLET_STATUS_BOOKING_PAYED.getName().equals(currentStatus)) {
                Status payedStatus = statusHelperService.get(StatusEnum.WALLET_STATUS_BOOKING_PAYED);
                holdingTransaction.setStatus(payedStatus);
                walletTransactionRepository.save(holdingTransaction);
            } else {
                log.warn(
                        "HOLDING transaction for booking {} already processed with status: {}. Skipping status update.",
                        booking.getId(),
                        currentStatus);
            }
        }

        // ====== PHẦN 1: Chuyển providerAmount vào ví dancer ======
        BigDecimal currentDancerBalance =
                dancerWallet.getBalance() != null ? dancerWallet.getBalance() : BigDecimal.ZERO;
        dancerWallet.setBalance(currentDancerBalance.add(providerAmount));
        walletRepository.save(dancerWallet);

        // Tạo WalletTransaction DEPOSIT cho dancer (ghi nhận tiền công nhận được)
        Status receivedStatus = statusHelperService.get(StatusEnum.WALLET_STATUS_BOOKING_RECEIVE);
        WalletTransaction dancerPaymentTransaction = WalletTransaction.builder()
                .wallet(dancerWallet)
                .booking(booking)
                .type(WalletTransactionType.DEPOSIT) // tiền vào ví dancer
                .amount(providerAmount)
                .description("Nhận tiền công cho đơn đặt #" + booking.getId() + " đã hoàn thành")
                .status(receivedStatus)
                .build();

        dancerWallet.getTransactions().add(dancerPaymentTransaction);
        walletTransactionRepository.save(dancerPaymentTransaction);

        // ====== PHẦN 2: Chuyển platformFee vào ví nền tảng ======
        if (platformFee.compareTo(BigDecimal.ZERO) > 0) {
            PlatformWallet platformWallet = platformWalletRepository
                    .findPlatformWallet()
                    .orElseThrow(() -> new ApplicationException(ErrorConstant.PLATFORM_WALLET_NOT_FOUND));

            BigDecimal currentPlatformBalance =
                    platformWallet.getBalance() != null ? platformWallet.getBalance() : BigDecimal.ZERO;
            platformWallet.setBalance(currentPlatformBalance.add(platformFee));
            platformWalletRepository.save(platformWallet);

            // Tạo WalletTransaction PLATFORM_FEE cho platform wallet
            WalletTransaction platformTransaction = WalletTransaction.builder()
                    .platformWallet(platformWallet)
                    .booking(booking)
                    .type(WalletTransactionType.PLATFORM_FEE)
                    .amount(platformFee)
                    .description("Platform fee từ booking #" + booking.getId() + " (dancer)")
                    .status(statusHelperService.get(StatusEnum.TRANSACTION_PAID))
                    .build();

            walletTransactionRepository.save(platformTransaction);
        }

        // Cập nhật BookingTransaction status thành SUCCESS
        BookingTransaction bookingTransaction = booking.getBookingTransactions().stream()
                .filter(bt -> StatusEnum.BOOKING_TRANSACTION_PENDING
                        .getName()
                        .equals(bt.getStatus().getStatusName()))
                .findFirst()
                .orElse(null);

        if (bookingTransaction != null) {
            Status transactionSuccessStatus = statusHelperService.get(StatusEnum.BOOKING_TRANSACTION_SUCCESS);
            bookingTransaction.setStatus(transactionSuccessStatus);
            bookingTransaction.setType("Đơn hàng đã thanh toán thành công cho dancer");
        }
    }

    /**
     * Xử lý chuyển tiền cho choreographer khi booking hoàn thành
     * - Tách tiền thành 2 phần: basePrice (tiền provider nhận) và platformFee (phí nền tảng)
     * - Chuyển basePrice vào ví choreographer (providerAmount = basePrice)
     * - Chuyển platformFee vào ví nền tảng (platform wallet)
     * - Lưu ý: basePrice = customerPrice - platformFee, platformFee = 20% của customerPrice
     * - Tìm WalletTransaction HOLDING ban đầu và cập nhật status
     * - Tạo WalletTransaction PAYMENT cho choreographer và platform
     * - Cập nhật BookingTransaction status thành SUCCESS
     */
    private void processPaymentToChoreographer(Booking booking) {
        // Lấy choreographer và wallet của choreographer
        Choreography choreography = booking.getChoreography();
        if (choreography == null) {
            log.warn("Choreography not found for booking ID: {}", booking.getId());
            return;
        }

        User choreographerUser = choreography.getUser();
        Wallet choreographerWallet = choreographerUser.getWallet();

        if (choreographerWallet == null) {
            log.warn("Choreographer wallet not found for booking ID: {}", booking.getId());
            return;
        }

        // Lấy basePrice (tiền provider nhận) và platformFee từ booking
        // Lưu ý: basePrice = customerPrice - platformFee (đã được tính khi tạo booking)
        //        platformFee = 20% của customerPrice
        BigDecimal providerAmount = booking.getBasePrice(); // Provider nhận = basePrice (không cần trừ platformFee nữa)
        BigDecimal platformFee = booking.getPlatformFee();

        // Validate
        if (providerAmount == null || providerAmount.compareTo(BigDecimal.ZERO) <= 0) {
            log.warn("Base price (providerAmount) is invalid for booking ID: {}", booking.getId());
            return;
        }
        if (platformFee == null) {
            platformFee = BigDecimal.ZERO;
        }

        // Tìm WalletTransaction HOLDING ban đầu của booking này
        WalletTransaction holdingTransaction = booking.getCustomer().getWallet().getTransactions().stream()
                .filter(tx -> tx.getBooking() != null
                        && tx.getBooking().getId().equals(booking.getId())
                        && tx.getType() == WalletTransactionType.HOLDING)
                .findFirst()
                .orElse(null);

        // Cập nhật trạng thái của WalletTransaction HOLDING thành PAYED (nếu tìm thấy và chưa được xử lý)
        if (holdingTransaction != null) {
            String currentStatus = holdingTransaction.getStatus() != null
                    ? holdingTransaction.getStatus().getStatusName()
                    : null;

            // Chỉ update nếu chưa được xử lý (chưa REFUNDED hoặc PAYED)
            if (!StatusEnum.BOOKING_TRANSACTION_REFUNDED.getName().equals(currentStatus)
                    && !StatusEnum.WALLET_STATUS_BOOKING_PAYED.getName().equals(currentStatus)) {
                Status payedStatus = statusHelperService.get(StatusEnum.WALLET_STATUS_BOOKING_PAYED);
                holdingTransaction.setStatus(payedStatus);
                walletTransactionRepository.save(holdingTransaction);
            } else {
                log.warn(
                        "HOLDING transaction for booking {} already processed with status: {}. Skipping status update.",
                        booking.getId(),
                        currentStatus);
            }
        }

        // ====== PHẦN 1: Chuyển providerAmount vào ví choreographer ======
        BigDecimal currentChoreographerBalance =
                choreographerWallet.getBalance() != null ? choreographerWallet.getBalance() : BigDecimal.ZERO;
        choreographerWallet.setBalance(currentChoreographerBalance.add(providerAmount));
        walletRepository.save(choreographerWallet);

        // Tạo WalletTransaction DEPOSIT cho choreographer (ghi nhận tiền công nhận được)
        Status receivedStatus = statusHelperService.get(StatusEnum.WALLET_STATUS_BOOKING_RECEIVE);
        WalletTransaction choreographerPaymentTransaction = WalletTransaction.builder()
                .wallet(choreographerWallet)
                .booking(booking)
                .type(WalletTransactionType.DEPOSIT) // tiền vào ví choreographer
                .amount(providerAmount)
                .description("Nhận tiền công cho booking #" + booking.getId() + " đã hoàn thành")
                .status(receivedStatus)
                .build();

        choreographerWallet.getTransactions().add(choreographerPaymentTransaction);
        walletTransactionRepository.save(choreographerPaymentTransaction);

        // ====== PHẦN 2: Chuyển platformFee vào ví nền tảng ======
        if (platformFee.compareTo(BigDecimal.ZERO) > 0) {
            PlatformWallet platformWallet = platformWalletRepository
                    .findPlatformWallet()
                    .orElseThrow(() -> new ApplicationException(ErrorConstant.PLATFORM_WALLET_NOT_FOUND));

            BigDecimal currentPlatformBalance =
                    platformWallet.getBalance() != null ? platformWallet.getBalance() : BigDecimal.ZERO;
            platformWallet.setBalance(currentPlatformBalance.add(platformFee));
            platformWalletRepository.save(platformWallet);

            // Tạo WalletTransaction PLATFORM_FEE cho platform wallet
            WalletTransaction platformTransaction = WalletTransaction.builder()
                    .platformWallet(platformWallet)
                    .booking(booking)
                    .type(WalletTransactionType.PLATFORM_FEE)
                    .amount(platformFee)
                    .description("Platform fee từ booking #" + booking.getId() + " (choreographer)")
                    .status(statusHelperService.get(StatusEnum.TRANSACTION_PAID))
                    .build();

            walletTransactionRepository.save(platformTransaction);
        }

        // Cập nhật BookingTransaction status thành SUCCESS
        BookingTransaction bookingTransaction = booking.getBookingTransactions().stream()
                .filter(bt -> StatusEnum.BOOKING_TRANSACTION_PENDING
                        .getName()
                        .equals(bt.getStatus().getStatusName()))
                .findFirst()
                .orElse(null);

        if (bookingTransaction != null) {
            Status transactionSuccessStatus = statusHelperService.get(StatusEnum.BOOKING_TRANSACTION_SUCCESS);
            bookingTransaction.setStatus(transactionSuccessStatus);
            bookingTransaction.setType("Đơn hàng đã thanh toán thành công cho choreographer");
        }
    }
}
