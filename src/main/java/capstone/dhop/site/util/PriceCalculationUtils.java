package capstone.dhop.site.util;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

/**
 * Utility class for price calculations
 * Provides methods for calculating booking prices, fees, discounts, and commissions
 * 
 * @author DHop Development Team
 * @version 1.0
 * @since 2024
 */
public final class PriceCalculationUtils {

    // Platform fee percentages
    private static final BigDecimal DEFAULT_PLATFORM_FEE_PERCENTAGE = new BigDecimal("10.00"); // 10%
    private static final BigDecimal VIP_PLATFORM_FEE_PERCENTAGE = new BigDecimal("5.00"); // 5%
    
    // Tax rates
    private static final BigDecimal VAT_RATE = new BigDecimal("10.00"); // 10% VAT
    
    // Discount limits
    private static final BigDecimal MAX_DISCOUNT_PERCENTAGE = new BigDecimal("50.00"); // 50%
    
    // Urgent booking surcharge
    private static final BigDecimal URGENT_BOOKING_SURCHARGE = new BigDecimal("20.00"); // 20%
    
    // Minimum price thresholds
    private static final BigDecimal MIN_BOOKING_PRICE = new BigDecimal("100000"); // 100k VND
    
    // Rounding settings
    private static final int PRICE_SCALE = 2;
    private static final RoundingMode PRICE_ROUNDING_MODE = RoundingMode.HALF_UP;

    // Private constructor to prevent instantiation
    private PriceCalculationUtils() {
        throw new AssertionError("Utility class cannot be instantiated");
    }

    /**
     * Calculate platform fee from booking price
     * @param bookingPrice Booking price
     * @param isVipUser Whether user has VIP status
     * @return Platform fee amount
     */
    public static BigDecimal calculatePlatformFee(BigDecimal bookingPrice, boolean isVipUser) {
        if (bookingPrice == null || bookingPrice.compareTo(BigDecimal.ZERO) <= 0) {
            return BigDecimal.ZERO;
        }
        
        BigDecimal feePercentage = isVipUser ? VIP_PLATFORM_FEE_PERCENTAGE : DEFAULT_PLATFORM_FEE_PERCENTAGE;
        return calculatePercentage(bookingPrice, feePercentage);
    }

    /**
     * Calculate VAT from amount
     * @param amount Amount to calculate VAT from
     * @return VAT amount
     */
    public static BigDecimal calculateVAT(BigDecimal amount) {
        if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
            return BigDecimal.ZERO;
        }
        
        return calculatePercentage(amount, VAT_RATE);
    }

    /**
     * Calculate discount amount
     * @param originalPrice Original price
     * @param discountPercentage Discount percentage
     * @return Discount amount
     */
    public static BigDecimal calculateDiscount(BigDecimal originalPrice, BigDecimal discountPercentage) {
        if (originalPrice == null || originalPrice.compareTo(BigDecimal.ZERO) <= 0) {
            return BigDecimal.ZERO;
        }
        
        if (discountPercentage == null || discountPercentage.compareTo(BigDecimal.ZERO) <= 0) {
            return BigDecimal.ZERO;
        }
        
        // Cap discount at maximum percentage
        BigDecimal cappedDiscount = discountPercentage.min(MAX_DISCOUNT_PERCENTAGE);
        return calculatePercentage(originalPrice, cappedDiscount);
    }

    /**
     * Calculate price after discount
     * @param originalPrice Original price
     * @param discountPercentage Discount percentage
     * @return Final price after discount
     */
    public static BigDecimal applyDiscount(BigDecimal originalPrice, BigDecimal discountPercentage) {
        BigDecimal discountAmount = calculateDiscount(originalPrice, discountPercentage);
        return originalPrice.subtract(discountAmount).max(BigDecimal.ZERO);
    }

    /**
     * Calculate urgent booking surcharge
     * @param basePrice Base booking price
     * @return Surcharge amount
     */
    public static BigDecimal calculateUrgentSurcharge(BigDecimal basePrice) {
        if (basePrice == null || basePrice.compareTo(BigDecimal.ZERO) <= 0) {
            return BigDecimal.ZERO;
        }
        
        return calculatePercentage(basePrice, URGENT_BOOKING_SURCHARGE);
    }

    /**
     * Calculate total booking price with surcharge
     * @param basePrice Base price
     * @param isUrgent Whether booking is urgent
     * @return Total price including surcharge
     */
    public static BigDecimal calculateTotalWithSurcharge(BigDecimal basePrice, boolean isUrgent) {
        if (basePrice == null) {
            return BigDecimal.ZERO;
        }
        
        if (!isUrgent) {
            return basePrice;
        }
        
        BigDecimal surcharge = calculateUrgentSurcharge(basePrice);
        return basePrice.add(surcharge);
    }

    /**
     * Calculate dancer payout (booking price minus platform fee)
     * @param bookingPrice Booking price
     * @param platformFee Platform fee
     * @return Dancer payout amount
     */
    public static BigDecimal calculateDancerPayout(BigDecimal bookingPrice, BigDecimal platformFee) {
        if (bookingPrice == null) {
            return BigDecimal.ZERO;
        }
        
        if (platformFee == null) {
            return bookingPrice;
        }
        
        return bookingPrice.subtract(platformFee).max(BigDecimal.ZERO);
    }

    /**
     * Calculate total price for multiple items
     * @param unitPrice Price per unit
     * @param quantity Quantity
     * @return Total price
     */
    public static BigDecimal calculateTotalPrice(BigDecimal unitPrice, Integer quantity) {
        if (unitPrice == null || quantity == null || quantity <= 0) {
            return BigDecimal.ZERO;
        }
        
        return unitPrice.multiply(new BigDecimal(quantity)).setScale(PRICE_SCALE, PRICE_ROUNDING_MODE);
    }

    /**
     * Calculate average price per hour
     * @param totalPrice Total price
     * @param startTime Start time
     * @param endTime End time
     * @return Price per hour
     */
    public static BigDecimal calculatePricePerHour(BigDecimal totalPrice, Instant startTime, Instant endTime) {
        if (totalPrice == null || startTime == null || endTime == null) {
            return BigDecimal.ZERO;
        }
        
        BigDecimal hours = DateTimeUtils.hoursBetween(startTime, endTime) > 0 
            ? new BigDecimal(DateTimeUtils.hoursBetween(startTime, endTime))
            : BigDecimal.ONE;
        
        return totalPrice.divide(hours, PRICE_SCALE, PRICE_ROUNDING_MODE);
    }

    /**
     * Calculate price based on duration and rate
     * @param hourlyRate Rate per hour
     * @param startTime Start time
     * @param endTime End time
     * @return Calculated price
     */
    public static BigDecimal calculatePriceByDuration(BigDecimal hourlyRate, Instant startTime, Instant endTime) {
        if (hourlyRate == null || startTime == null || endTime == null) {
            return BigDecimal.ZERO;
        }
        
        long minutes = DateTimeUtils.minutesBetween(startTime, endTime);
        BigDecimal hours = new BigDecimal(minutes).divide(new BigDecimal("60"), PRICE_SCALE, PRICE_ROUNDING_MODE);
        
        return hourlyRate.multiply(hours).setScale(PRICE_SCALE, PRICE_ROUNDING_MODE);
    }

    /**
     * Calculate percentage of amount
     * @param amount Base amount
     * @param percentage Percentage
     * @return Calculated percentage amount
     */
    public static BigDecimal calculatePercentage(BigDecimal amount, BigDecimal percentage) {
        if (amount == null || percentage == null) {
            return BigDecimal.ZERO;
        }
        
        return amount.multiply(percentage)
            .divide(new BigDecimal("100"), PRICE_SCALE, PRICE_ROUNDING_MODE);
    }

    /**
     * Round price to standard format
     * @param price Price to round
     * @return Rounded price
     */
    public static BigDecimal roundPrice(BigDecimal price) {
        if (price == null) {
            return BigDecimal.ZERO;
        }
        
        return price.setScale(PRICE_SCALE, PRICE_ROUNDING_MODE);
    }

    /**
     * Round price up to nearest thousand
     * @param price Price to round
     * @return Rounded price
     */
    public static BigDecimal roundToThousand(BigDecimal price) {
        if (price == null) {
            return BigDecimal.ZERO;
        }
        
        BigDecimal thousand = new BigDecimal("1000");
        return price.divide(thousand, 0, RoundingMode.UP).multiply(thousand);
    }

    /**
     * Calculate tip amount
     * @param bookingPrice Booking price
     * @param tipPercentage Tip percentage
     * @return Tip amount
     */
    public static BigDecimal calculateTip(BigDecimal bookingPrice, BigDecimal tipPercentage) {
        return calculatePercentage(bookingPrice, tipPercentage);
    }

    /**
     * Calculate refund amount based on cancellation time
     * @param bookingPrice Original booking price
     * @param startTime Booking start time
     * @param cancellationTime Cancellation time
     * @return Refund amount
     */
    public static BigDecimal calculateRefundAmount(BigDecimal bookingPrice, 
                                                    Instant startTime, 
                                                    Instant cancellationTime) {
        if (bookingPrice == null || startTime == null || cancellationTime == null) {
            return BigDecimal.ZERO;
        }
        
        long hoursUntilStart = DateTimeUtils.hoursBetween(cancellationTime, startTime);
        
        // Full refund if cancelled more than 48 hours before
        if (hoursUntilStart >= 48) {
            return bookingPrice;
        }
        
        // 50% refund if cancelled 24-48 hours before
        if (hoursUntilStart >= 24) {
            return bookingPrice.multiply(new BigDecimal("0.5")).setScale(PRICE_SCALE, PRICE_ROUNDING_MODE);
        }
        
        // 25% refund if cancelled 12-24 hours before
        if (hoursUntilStart >= 12) {
            return bookingPrice.multiply(new BigDecimal("0.25")).setScale(PRICE_SCALE, PRICE_ROUNDING_MODE);
        }
        
        // No refund if cancelled less than 12 hours before
        return BigDecimal.ZERO;
    }

    /**
     * Calculate penalty for late cancellation
     * @param bookingPrice Booking price
     * @param hoursUntilStart Hours until booking start
     * @return Penalty amount
     */
    public static BigDecimal calculateCancellationPenalty(BigDecimal bookingPrice, long hoursUntilStart) {
        if (bookingPrice == null) {
            return BigDecimal.ZERO;
        }
        
        if (hoursUntilStart >= 48) {
            return BigDecimal.ZERO; // No penalty
        }
        
        if (hoursUntilStart >= 24) {
            return calculatePercentage(bookingPrice, new BigDecimal("10")); // 10% penalty
        }
        
        if (hoursUntilStart >= 12) {
            return calculatePercentage(bookingPrice, new BigDecimal("25")); // 25% penalty
        }
        
        return calculatePercentage(bookingPrice, new BigDecimal("50")); // 50% penalty
    }

    /**
     * Calculate commission for referral
     * @param bookingPrice Booking price
     * @param commissionPercentage Commission percentage
     * @return Commission amount
     */
    public static BigDecimal calculateCommission(BigDecimal bookingPrice, BigDecimal commissionPercentage) {
        return calculatePercentage(bookingPrice, commissionPercentage);
    }

    /**
     * Calculate price with tax included
     * @param priceBeforeTax Price before tax
     * @return Price with tax
     */
    public static BigDecimal calculatePriceWithTax(BigDecimal priceBeforeTax) {
        if (priceBeforeTax == null) {
            return BigDecimal.ZERO;
        }
        
        BigDecimal taxAmount = calculateVAT(priceBeforeTax);
        return priceBeforeTax.add(taxAmount);
    }

    /**
     * Calculate price from total (removing tax)
     * @param totalPrice Total price including tax
     * @return Price before tax
     */
    public static BigDecimal calculatePriceBeforeTax(BigDecimal totalPrice) {
        if (totalPrice == null) {
            return BigDecimal.ZERO;
        }
        
        BigDecimal divisor = BigDecimal.ONE.add(VAT_RATE.divide(new BigDecimal("100"), 4, PRICE_ROUNDING_MODE));
        return totalPrice.divide(divisor, PRICE_SCALE, PRICE_ROUNDING_MODE);
    }

    /**
     * Calculate total booking cost including all fees
     * @param basePrice Base price
     * @param extraServicesTotal Extra services total
     * @param isUrgent Whether booking is urgent
     * @param discountPercentage Discount percentage
     * @return Total cost
     */
    public static BigDecimal calculateTotalBookingCost(BigDecimal basePrice,
                                                        BigDecimal extraServicesTotal,
                                                        boolean isUrgent,
                                                        BigDecimal discountPercentage) {
        if (basePrice == null) {
            return BigDecimal.ZERO;
        }
        
        // Start with base price
        BigDecimal total = basePrice;
        
        // Add extra services
        if (extraServicesTotal != null && extraServicesTotal.compareTo(BigDecimal.ZERO) > 0) {
            total = total.add(extraServicesTotal);
        }
        
        // Add urgent surcharge
        if (isUrgent) {
            BigDecimal surcharge = calculateUrgentSurcharge(total);
            total = total.add(surcharge);
        }
        
        // Apply discount
        if (discountPercentage != null && discountPercentage.compareTo(BigDecimal.ZERO) > 0) {
            total = applyDiscount(total, discountPercentage);
        }
        
        // Ensure minimum price
        total = total.max(MIN_BOOKING_PRICE);
        
        return roundPrice(total);
    }

    /**
     * Create price breakdown
     * @param basePrice Base price
     * @param extraServicesTotal Extra services
     * @param urgentSurcharge Urgent surcharge
     * @param discount Discount amount
     * @param platformFee Platform fee
     * @return Price breakdown map
     */
    public static PriceBreakdown createPriceBreakdown(BigDecimal basePrice,
                                                       BigDecimal extraServicesTotal,
                                                       BigDecimal urgentSurcharge,
                                                       BigDecimal discount,
                                                       BigDecimal platformFee) {
        PriceBreakdown breakdown = new PriceBreakdown();
        breakdown.setBasePrice(basePrice != null ? basePrice : BigDecimal.ZERO);
        breakdown.setExtraServicesTotal(extraServicesTotal != null ? extraServicesTotal : BigDecimal.ZERO);
        breakdown.setUrgentSurcharge(urgentSurcharge != null ? urgentSurcharge : BigDecimal.ZERO);
        breakdown.setDiscount(discount != null ? discount : BigDecimal.ZERO);
        breakdown.setPlatformFee(platformFee != null ? platformFee : BigDecimal.ZERO);
        
        BigDecimal subtotal = breakdown.getBasePrice()
            .add(breakdown.getExtraServicesTotal())
            .add(breakdown.getUrgentSurcharge());
        breakdown.setSubtotal(subtotal);
        
        BigDecimal total = subtotal.subtract(breakdown.getDiscount());
        breakdown.setTotal(roundPrice(total));
        
        BigDecimal payoutAmount = breakdown.getTotal().subtract(breakdown.getPlatformFee());
        breakdown.setPayoutAmount(roundPrice(payoutAmount));
        
        return breakdown;
    }

    /**
     * Validate price is within acceptable range
     * @param price Price to validate
     * @return true if price is valid
     */
    public static boolean isValidPrice(BigDecimal price) {
        if (price == null) {
            return false;
        }
        
        return price.compareTo(MIN_BOOKING_PRICE) >= 0;
    }

    /**
     * Compare two prices with tolerance
     * @param price1 First price
     * @param price2 Second price
     * @param tolerance Tolerance amount
     * @return true if prices are within tolerance
     */
    public static boolean pricesEqual(BigDecimal price1, BigDecimal price2, BigDecimal tolerance) {
        if (price1 == null || price2 == null) {
            return false;
        }
        
        BigDecimal difference = price1.subtract(price2).abs();
        return difference.compareTo(tolerance) <= 0;
    }

    /**
     * Calculate average price from list
     * @param prices List of prices
     * @return Average price
     */
    public static BigDecimal calculateAveragePrice(List<BigDecimal> prices) {
        if (prices == null || prices.isEmpty()) {
            return BigDecimal.ZERO;
        }
        
        BigDecimal sum = prices.stream()
            .filter(price -> price != null)
            .reduce(BigDecimal.ZERO, BigDecimal::add);
        
        int count = (int) prices.stream().filter(price -> price != null).count();
        
        if (count == 0) {
            return BigDecimal.ZERO;
        }
        
        return sum.divide(new BigDecimal(count), PRICE_SCALE, PRICE_ROUNDING_MODE);
    }

    /**
     * Inner class for price breakdown
     */
    public static class PriceBreakdown {
        private BigDecimal basePrice;
        private BigDecimal extraServicesTotal;
        private BigDecimal urgentSurcharge;
        private BigDecimal discount;
        private BigDecimal subtotal;
        private BigDecimal total;
        private BigDecimal platformFee;
        private BigDecimal payoutAmount;

        public BigDecimal getBasePrice() { return basePrice; }
        public void setBasePrice(BigDecimal basePrice) { this.basePrice = basePrice; }
        
        public BigDecimal getExtraServicesTotal() { return extraServicesTotal; }
        public void setExtraServicesTotal(BigDecimal extraServicesTotal) { this.extraServicesTotal = extraServicesTotal; }
        
        public BigDecimal getUrgentSurcharge() { return urgentSurcharge; }
        public void setUrgentSurcharge(BigDecimal urgentSurcharge) { this.urgentSurcharge = urgentSurcharge; }
        
        public BigDecimal getDiscount() { return discount; }
        public void setDiscount(BigDecimal discount) { this.discount = discount; }
        
        public BigDecimal getSubtotal() { return subtotal; }
        public void setSubtotal(BigDecimal subtotal) { this.subtotal = subtotal; }
        
        public BigDecimal getTotal() { return total; }
        public void setTotal(BigDecimal total) { this.total = total; }
        
        public BigDecimal getPlatformFee() { return platformFee; }
        public void setPlatformFee(BigDecimal platformFee) { this.platformFee = platformFee; }
        
        public BigDecimal getPayoutAmount() { return payoutAmount; }
        public void setPayoutAmount(BigDecimal payoutAmount) { this.payoutAmount = payoutAmount; }
    }
}

