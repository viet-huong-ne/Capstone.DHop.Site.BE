package capstone.dhop.site.service.interfaces;

import capstone.dhop.site.model.PlatformWallet;
import capstone.dhop.site.model.User;
import capstone.dhop.site.model.Wallet;
import java.math.BigDecimal;

/**
 * Service for handling platform fee calculations and wallet operations
 * Follows Single Responsibility Principle - only handles platform fee logic
 */
public interface PlatformFeeService {

    /**
     * Calculate platform fee (20% of base price)
     * @param basePrice Base price before platform fee
     * @return Platform fee amount
     */
    BigDecimal calculatePlatformFee(BigDecimal basePrice);

    /**
     * Calculate final price (base price + platform fee)
     * @param basePrice Base price before platform fee
     * @return Final price including platform fee
     */
    BigDecimal calculateFinalPrice(BigDecimal basePrice);

    /**
     * Get staff wallet for the current staff user processing the transaction
     * @return Staff wallet
     */
    Wallet getStaffWallet();

    /**
     * Get admin wallet (single admin wallet for all platform fees)
     * @return Admin wallet
     */
    Wallet getAdminWallet();

    /**
     * Get platform wallet (dedicated wallet for platform operations)
     * This wallet is used for all platform fees and staff operations
     * @return Platform wallet entity
     */
    PlatformWallet getPlatformWallet();

    /**
     * Transfer platform fee to staff wallet
     * @param amount Platform fee amount
     * @param bookingId Booking ID for transaction description
     * @return WalletTransaction ID
     */
    Long transferPlatformFeeToStaff(BigDecimal amount, Long bookingId);

    /**
     * Transfer platform fee to specific staff wallet
     * @param staffUser Staff user who will receive the platform fee
     * @param amount Platform fee amount
     * @param bookingId Booking ID for transaction description
     * @return WalletTransaction ID
     */
    Long transferPlatformFeeToStaff(User staffUser, BigDecimal amount, Long bookingId);

    /**
     * Settle all platform fees from staff wallet to admin wallet
     * @param staffUserId Staff user ID (optional, if null settles for all staff)
     * @return Total amount settled
     */
    BigDecimal settlePlatformFeesToAdmin(Long staffUserId);
}
