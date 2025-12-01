package capstone.dhop.site.service.implement;

import capstone.dhop.site.exception.ApplicationException;
import capstone.dhop.site.exception.ErrorConstant;
import capstone.dhop.site.model.PlatformWallet;
import capstone.dhop.site.model.Status;
import capstone.dhop.site.model.User;
import capstone.dhop.site.model.Wallet;
import capstone.dhop.site.model.WalletTransaction;
import capstone.dhop.site.model.enums.RoleEnum;
import capstone.dhop.site.model.enums.StatusEnum;
import capstone.dhop.site.model.enums.WalletTransactionType;
import capstone.dhop.site.repository.PlatformWalletRepository;
import capstone.dhop.site.repository.UserRepository;
import capstone.dhop.site.repository.WalletRepository;
import capstone.dhop.site.repository.WalletTransactionRepository;
import capstone.dhop.site.service.interfaces.PlatformFeeService;
import capstone.dhop.site.service.interfaces.StatusHelperService;
import jakarta.transaction.Transactional;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
@Slf4j(topic = "Platform Fee Service")
@Transactional
public class PlatformFeeServiceImpl implements PlatformFeeService {

    private static final BigDecimal PLATFORM_FEE_PERCENTAGE = new BigDecimal("0.20"); // 20%

    private final UserRepository userRepository;
    private final WalletRepository walletRepository;
    private final WalletTransactionRepository walletTransactionRepository;
    private final PlatformWalletRepository platformWalletRepository;
    private final StatusHelperService statusHelperService;

    @Override
    public BigDecimal calculatePlatformFee(BigDecimal basePrice) {
        if (basePrice == null || basePrice.compareTo(BigDecimal.ZERO) <= 0) {
            return BigDecimal.ZERO;
        }
        return basePrice.multiply(PLATFORM_FEE_PERCENTAGE).setScale(2, RoundingMode.HALF_UP);
    }

    @Override
    public BigDecimal calculateFinalPrice(BigDecimal basePrice) {
        if (basePrice == null || basePrice.compareTo(BigDecimal.ZERO) <= 0) {
            return BigDecimal.ZERO;
        }
        BigDecimal platformFee = calculatePlatformFee(basePrice);
        return basePrice.add(platformFee).setScale(2, RoundingMode.HALF_UP);
    }

    @Override
    public Wallet getStaffWallet() {
        // Get current logged-in user
        String userUUID = SecurityContextHolder.getContext().getAuthentication().getName();
        User currentUser = userRepository
                .findByUserUUID(userUUID)
                .orElseThrow(() -> new ApplicationException(ErrorConstant.USER_NOT_FOUND));

        // Check if user is staff
        boolean isStaff = currentUser.getRoles().stream().anyMatch(role -> role.getName() == RoleEnum.STAFF);

        if (!isStaff) {
            // If not staff, get first available staff user
            List<User> staffUsers = userRepository.findAllUsers().stream()
                    .filter(user -> user.getRoles().stream().anyMatch(role -> role.getName() == RoleEnum.STAFF))
                    .filter(user -> user.getWallet() != null)
                    .toList();

            if (staffUsers.isEmpty()) {
                throw new ApplicationException(ErrorConstant.STAFF_WALLET_NOT_FOUND);
            }

            currentUser = staffUsers.get(0);
        }

        Wallet wallet = currentUser.getWallet();
        if (wallet == null) {
            throw new ApplicationException(ErrorConstant.WALLET_NOT_FOUND);
        }

        return wallet;
    }

    @Override
    public Wallet getAdminWallet() {
        List<User> adminUsers = userRepository.findAllUsers().stream()
                .filter(user -> user.getRoles().stream().anyMatch(role -> role.getName() == RoleEnum.ADMIN))
                .filter(user -> user.getWallet() != null)
                .toList();

        if (adminUsers.isEmpty()) {
            throw new ApplicationException(ErrorConstant.ADMIN_WALLET_NOT_FOUND);
        }

        // Get first admin user (single admin wallet)
        User adminUser = adminUsers.get(0);
        Wallet wallet = adminUser.getWallet();
        if (wallet == null) {
            throw new ApplicationException(ErrorConstant.WALLET_NOT_FOUND);
        }

        return wallet;
    }

    @Override
    public PlatformWallet getPlatformWallet() {
        return platformWalletRepository
                .findPlatformWallet()
                .orElseThrow(() -> new ApplicationException(ErrorConstant.PLATFORM_WALLET_NOT_FOUND));
    }

    @Override
    public Long transferPlatformFeeToStaff(BigDecimal amount, Long bookingId) {
        if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
            return null;
        }

        Wallet staffWallet = getStaffWallet();
        return transferPlatformFeeToWallet(staffWallet, amount, bookingId);
    }

    @Override
    public Long transferPlatformFeeToStaff(User staffUser, BigDecimal amount, Long bookingId) {
        if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
            return null;
        }

        if (staffUser == null) {
            throw new ApplicationException(ErrorConstant.USER_NOT_FOUND);
        }

        // Validate staff user has STAFF role
        boolean isStaff = staffUser.getRoles().stream().anyMatch(role -> role.getName() == RoleEnum.STAFF);

        if (!isStaff) {
            throw new ApplicationException(ErrorConstant.STAFF_WALLET_NOT_FOUND);
        }

        Wallet staffWallet = staffUser.getWallet();
        if (staffWallet == null) {
            throw new ApplicationException(ErrorConstant.WALLET_NOT_FOUND);
        }

        return transferPlatformFeeToWallet(staffWallet, amount, bookingId);
    }

    /**
     * Internal method to transfer platform fee to a specific wallet
     */
    private Long transferPlatformFeeToWallet(Wallet wallet, BigDecimal amount, Long bookingId) {

        // Add amount to wallet
        BigDecimal currentBalance = wallet.getBalance() != null ? wallet.getBalance() : BigDecimal.ZERO;
        wallet.setBalance(currentBalance.add(amount));
        walletRepository.save(wallet);

        // Create wallet transaction
        Status successStatus = statusHelperService.get(StatusEnum.TRANSACTION_PAID);
        WalletTransaction transaction = WalletTransaction.builder()
                .wallet(wallet)
                .type(WalletTransactionType.DEPOSIT)
                .amount(amount)
                .description("Platform fee từ booking #" + bookingId)
                .status(successStatus)
                .build();

        transaction = walletTransactionRepository.save(transaction);

        log.info("Platform fee {} transferred to wallet {} for booking #{}", amount, wallet.getId(), bookingId);

        return transaction.getId();
    }

    @Override
    public BigDecimal settlePlatformFeesToAdmin(Long staffUserId) {
        Wallet adminWallet = getAdminWallet();
        BigDecimal totalSettled = BigDecimal.ZERO;

        List<User> staffUsers;
        if (staffUserId != null) {
            // Settle for specific staff
            User staffUser = userRepository
                    .findById(staffUserId)
                    .orElseThrow(() -> new ApplicationException(ErrorConstant.USER_NOT_FOUND));
            staffUsers = List.of(staffUser);
        } else {
            // Settle for all staff
            staffUsers = userRepository.findAllUsers().stream()
                    .filter(user -> user.getRoles().stream().anyMatch(role -> role.getName() == RoleEnum.STAFF))
                    .filter(user -> user.getWallet() != null)
                    .toList();
        }

        for (User staffUser : staffUsers) {
            Wallet staffWallet = staffUser.getWallet();
            if (staffWallet == null
                    || staffWallet.getBalance() == null
                    || staffWallet.getBalance().compareTo(BigDecimal.ZERO) <= 0) {
                continue;
            }

            BigDecimal staffBalance = staffWallet.getBalance();

            // Transfer from staff to admin
            BigDecimal adminCurrentBalance =
                    adminWallet.getBalance() != null ? adminWallet.getBalance() : BigDecimal.ZERO;
            adminWallet.setBalance(adminCurrentBalance.add(staffBalance));
            walletRepository.save(adminWallet);

            // Deduct from staff wallet
            staffWallet.setBalance(BigDecimal.ZERO);
            walletRepository.save(staffWallet);

            // Create transaction records
            Status successStatus = statusHelperService.get(StatusEnum.TRANSACTION_PAID);

            // Admin receives
            WalletTransaction adminTransaction = WalletTransaction.builder()
                    .wallet(adminWallet)
                    .type(WalletTransactionType.DEPOSIT)
                    .amount(staffBalance)
                    .description("Tất toán platform fee từ staff: " + staffUser.getName())
                    .status(successStatus)
                    .build();
            walletTransactionRepository.save(adminTransaction);

            // Staff pays out
            WalletTransaction staffTransaction = WalletTransaction.builder()
                    .wallet(staffWallet)
                    .type(WalletTransactionType.WITHDRAW)
                    .amount(staffBalance)
                    .description("Tất toán platform fee chuyển về admin")
                    .status(successStatus)
                    .build();
            walletTransactionRepository.save(staffTransaction);

            totalSettled = totalSettled.add(staffBalance);

            log.info("Settled {} from staff {} to admin", staffBalance, staffUser.getName());
        }

        return totalSettled;
    }
}
