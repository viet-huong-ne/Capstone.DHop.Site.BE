package capstone.dhop.site.util;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.text.DecimalFormat;
import java.text.NumberFormat;
import java.util.Locale;

/**
 * Utility class for number operations and formatting
 * Provides reusable methods for number manipulation and calculation
 * 
 * @author DHop Development Team
 * @version 1.0
 * @since 2024
 */
public final class NumberUtils {

    private static final DecimalFormat CURRENCY_FORMAT = new DecimalFormat("#,###");
    private static final DecimalFormat DECIMAL_FORMAT = new DecimalFormat("#,###.##");
    private static final NumberFormat VN_CURRENCY_FORMAT = NumberFormat.getCurrencyInstance(new Locale("vi", "VN"));

    // Private constructor to prevent instantiation
    private NumberUtils() {
        throw new AssertionError("Utility class cannot be instantiated");
    }

    /**
     * Format BigDecimal as Vietnamese currency (VND)
     * Example: 1000000 -> "1,000,000 ₫"
     * @param amount Amount to format
     * @return Formatted currency string
     */
    public static String formatCurrency(BigDecimal amount) {
        if (amount == null) return "0 ₫";
        return CURRENCY_FORMAT.format(amount) + " ₫";
    }

    /**
     * Format Long as Vietnamese currency (VND)
     * Example: 1000000 -> "1,000,000 ₫"
     * @param amount Amount to format
     * @return Formatted currency string
     */
    public static String formatCurrency(Long amount) {
        if (amount == null) return "0 ₫";
        return CURRENCY_FORMAT.format(amount) + " ₫";
    }

    /**
     * Format number with thousand separators
     * Example: 1000000 -> "1,000,000"
     * @param number Number to format
     * @return Formatted number string
     */
    public static String formatNumber(Number number) {
        if (number == null) return "0";
        return CURRENCY_FORMAT.format(number);
    }

    /**
     * Format decimal number with up to 2 decimal places
     * Example: 1234.567 -> "1,234.57"
     * @param number Number to format
     * @return Formatted decimal string
     */
    public static String formatDecimal(BigDecimal number) {
        if (number == null) return "0";
        return DECIMAL_FORMAT.format(number);
    }

    /**
     * Round BigDecimal to specified decimal places
     * @param value Value to round
     * @param places Number of decimal places
     * @param mode Rounding mode
     * @return Rounded value
     */
    public static BigDecimal round(BigDecimal value, int places, RoundingMode mode) {
        if (value == null) return BigDecimal.ZERO;
        return value.setScale(places, mode);
    }

    /**
     * Round BigDecimal to 2 decimal places (HALF_UP)
     * @param value Value to round
     * @return Rounded value
     */
    public static BigDecimal roundToTwoDecimals(BigDecimal value) {
        return round(value, 2, RoundingMode.HALF_UP);
    }

    /**
     * Round BigDecimal up to nearest integer
     * @param value Value to round
     * @return Rounded value
     */
    public static BigDecimal roundUp(BigDecimal value) {
        if (value == null) return BigDecimal.ZERO;
        return value.setScale(0, RoundingMode.UP);
    }

    /**
     * Round BigDecimal down to nearest integer
     * @param value Value to round
     * @return Rounded value
     */
    public static BigDecimal roundDown(BigDecimal value) {
        if (value == null) return BigDecimal.ZERO;
        return value.setScale(0, RoundingMode.DOWN);
    }

    /**
     * Calculate percentage of value
     * Example: calculatePercentage(200, 10) = 20
     * @param value Base value
     * @param percentage Percentage (0-100)
     * @return Calculated percentage amount
     */
    public static BigDecimal calculatePercentage(BigDecimal value, BigDecimal percentage) {
        if (value == null || percentage == null) return BigDecimal.ZERO;
        return value.multiply(percentage).divide(new BigDecimal("100"), 2, RoundingMode.HALF_UP);
    }

    /**
     * Calculate percentage that one value is of another
     * Example: percentageOf(25, 200) = 12.5 (25 is 12.5% of 200)
     * @param part Part value
     * @param total Total value
     * @return Percentage
     */
    public static BigDecimal percentageOf(BigDecimal part, BigDecimal total) {
        if (part == null || total == null || total.compareTo(BigDecimal.ZERO) == 0) {
            return BigDecimal.ZERO;
        }
        return part.multiply(new BigDecimal("100"))
                   .divide(total, 2, RoundingMode.HALF_UP);
    }

    /**
     * Add two BigDecimal values safely (handles nulls)
     * @param a First value
     * @param b Second value
     * @return Sum of values
     */
    public static BigDecimal add(BigDecimal a, BigDecimal b) {
        BigDecimal valueA = a != null ? a : BigDecimal.ZERO;
        BigDecimal valueB = b != null ? b : BigDecimal.ZERO;
        return valueA.add(valueB);
    }

    /**
     * Subtract two BigDecimal values safely (handles nulls)
     * @param a First value
     * @param b Second value
     * @return Difference of values
     */
    public static BigDecimal subtract(BigDecimal a, BigDecimal b) {
        BigDecimal valueA = a != null ? a : BigDecimal.ZERO;
        BigDecimal valueB = b != null ? b : BigDecimal.ZERO;
        return valueA.subtract(valueB);
    }

    /**
     * Multiply two BigDecimal values safely (handles nulls)
     * @param a First value
     * @param b Second value
     * @return Product of values
     */
    public static BigDecimal multiply(BigDecimal a, BigDecimal b) {
        if (a == null || b == null) return BigDecimal.ZERO;
        return a.multiply(b);
    }

    /**
     * Divide two BigDecimal values safely (handles nulls and division by zero)
     * @param a Dividend
     * @param b Divisor
     * @param scale Number of decimal places
     * @param mode Rounding mode
     * @return Quotient
     */
    public static BigDecimal divide(BigDecimal a, BigDecimal b, int scale, RoundingMode mode) {
        if (a == null || b == null || b.compareTo(BigDecimal.ZERO) == 0) {
            return BigDecimal.ZERO;
        }
        return a.divide(b, scale, mode);
    }

    /**
     * Divide two BigDecimal values with default scale (2) and rounding (HALF_UP)
     * @param a Dividend
     * @param b Divisor
     * @return Quotient
     */
    public static BigDecimal divide(BigDecimal a, BigDecimal b) {
        return divide(a, b, 2, RoundingMode.HALF_UP);
    }

    /**
     * Get minimum of two BigDecimal values
     * @param a First value
     * @param b Second value
     * @return Minimum value
     */
    public static BigDecimal min(BigDecimal a, BigDecimal b) {
        if (a == null) return b;
        if (b == null) return a;
        return a.compareTo(b) <= 0 ? a : b;
    }

    /**
     * Get maximum of two BigDecimal values
     * @param a First value
     * @param b Second value
     * @return Maximum value
     */
    public static BigDecimal max(BigDecimal a, BigDecimal b) {
        if (a == null) return b;
        if (b == null) return a;
        return a.compareTo(b) >= 0 ? a : b;
    }

    /**
     * Check if value is zero
     * @param value Value to check
     * @return true if value is zero or null
     */
    public static boolean isZero(BigDecimal value) {
        return value == null || value.compareTo(BigDecimal.ZERO) == 0;
    }

    /**
     * Check if value is positive (greater than zero)
     * @param value Value to check
     * @return true if value is positive
     */
    public static boolean isPositive(BigDecimal value) {
        return value != null && value.compareTo(BigDecimal.ZERO) > 0;
    }

    /**
     * Check if value is negative (less than zero)
     * @param value Value to check
     * @return true if value is negative
     */
    public static boolean isNegative(BigDecimal value) {
        return value != null && value.compareTo(BigDecimal.ZERO) < 0;
    }

    /**
     * Check if value is non-negative (greater than or equal to zero)
     * @param value Value to check
     * @return true if value is non-negative
     */
    public static boolean isNonNegative(BigDecimal value) {
        return value != null && value.compareTo(BigDecimal.ZERO) >= 0;
    }

    /**
     * Get absolute value
     * @param value Value to get absolute value of
     * @return Absolute value
     */
    public static BigDecimal abs(BigDecimal value) {
        if (value == null) return BigDecimal.ZERO;
        return value.abs();
    }

    /**
     * Negate value
     * @param value Value to negate
     * @return Negated value
     */
    public static BigDecimal negate(BigDecimal value) {
        if (value == null) return BigDecimal.ZERO;
        return value.negate();
    }

    /**
     * Parse string to BigDecimal safely
     * @param str String to parse
     * @return BigDecimal value or zero if parsing fails
     */
    public static BigDecimal parseBigDecimal(String str) {
        if (StringUtils.isEmpty(str)) return BigDecimal.ZERO;
        try {
            return new BigDecimal(str.trim());
        } catch (NumberFormatException e) {
            return BigDecimal.ZERO;
        }
    }

    /**
     * Parse string to Integer safely
     * @param str String to parse
     * @return Integer value or null if parsing fails
     */
    public static Integer parseInteger(String str) {
        if (StringUtils.isEmpty(str)) return null;
        try {
            return Integer.parseInt(str.trim());
        } catch (NumberFormatException e) {
            return null;
        }
    }

    /**
     * Parse string to Long safely
     * @param str String to parse
     * @return Long value or null if parsing fails
     */
    public static Long parseLong(String str) {
        if (StringUtils.isEmpty(str)) return null;
        try {
            return Long.parseLong(str.trim());
        } catch (NumberFormatException e) {
            return null;
        }
    }

    /**
     * Parse string to Double safely
     * @param str String to parse
     * @return Double value or null if parsing fails
     */
    public static Double parseDouble(String str) {
        if (StringUtils.isEmpty(str)) return null;
        try {
            return Double.parseDouble(str.trim());
        } catch (NumberFormatException e) {
            return null;
        }
    }

    /**
     * Convert Integer to BigDecimal
     * @param value Integer value
     * @return BigDecimal value
     */
    public static BigDecimal toBigDecimal(Integer value) {
        return value != null ? new BigDecimal(value) : BigDecimal.ZERO;
    }

    /**
     * Convert Long to BigDecimal
     * @param value Long value
     * @return BigDecimal value
     */
    public static BigDecimal toBigDecimal(Long value) {
        return value != null ? new BigDecimal(value) : BigDecimal.ZERO;
    }

    /**
     * Convert Double to BigDecimal
     * @param value Double value
     * @return BigDecimal value
     */
    public static BigDecimal toBigDecimal(Double value) {
        return value != null ? BigDecimal.valueOf(value) : BigDecimal.ZERO;
    }

    /**
     * Calculate average of BigDecimal values
     * @param values Values to average
     * @return Average value
     */
    public static BigDecimal average(BigDecimal... values) {
        if (values == null || values.length == 0) return BigDecimal.ZERO;
        
        BigDecimal sum = BigDecimal.ZERO;
        int count = 0;
        
        for (BigDecimal value : values) {
            if (value != null) {
                sum = sum.add(value);
                count++;
            }
        }
        
        if (count == 0) return BigDecimal.ZERO;
        return sum.divide(new BigDecimal(count), 2, RoundingMode.HALF_UP);
    }

    /**
     * Calculate sum of BigDecimal values
     * @param values Values to sum
     * @return Sum of values
     */
    public static BigDecimal sum(BigDecimal... values) {
        if (values == null || values.length == 0) return BigDecimal.ZERO;
        
        BigDecimal sum = BigDecimal.ZERO;
        for (BigDecimal value : values) {
            if (value != null) {
                sum = sum.add(value);
            }
        }
        return sum;
    }

    /**
     * Clamp value between min and max
     * @param value Value to clamp
     * @param min Minimum value
     * @param max Maximum value
     * @return Clamped value
     */
    public static BigDecimal clamp(BigDecimal value, BigDecimal min, BigDecimal max) {
        if (value == null) return min;
        if (value.compareTo(min) < 0) return min;
        if (value.compareTo(max) > 0) return max;
        return value;
    }

    /**
     * Check if value is between min and max (inclusive)
     * @param value Value to check
     * @param min Minimum value
     * @param max Maximum value
     * @return true if value is in range
     */
    public static boolean isBetween(BigDecimal value, BigDecimal min, BigDecimal max) {
        if (value == null || min == null || max == null) return false;
        return value.compareTo(min) >= 0 && value.compareTo(max) <= 0;
    }

    /**
     * Format number as ordinal (1st, 2nd, 3rd, etc.)
     * @param number Number to format
     * @return Ordinal string
     */
    public static String toOrdinal(int number) {
        if (number <= 0) return String.valueOf(number);
        
        int mod100 = number % 100;
        int mod10 = number % 10;
        
        if (mod100 >= 11 && mod100 <= 13) {
            return number + "th";
        }
        
        return switch (mod10) {
            case 1 -> number + "st";
            case 2 -> number + "nd";
            case 3 -> number + "rd";
            default -> number + "th";
        };
    }

    /**
     * Calculate compound interest
     * @param principal Principal amount
     * @param rate Interest rate (as percentage, e.g., 5 for 5%)
     * @param periods Number of compounding periods
     * @return Final amount
     */
    public static BigDecimal calculateCompoundInterest(BigDecimal principal, BigDecimal rate, int periods) {
        if (principal == null || rate == null || periods <= 0) return principal;
        
        BigDecimal rateDecimal = rate.divide(new BigDecimal("100"), 10, RoundingMode.HALF_UP);
        BigDecimal onePlusRate = BigDecimal.ONE.add(rateDecimal);
        
        BigDecimal result = principal;
        for (int i = 0; i < periods; i++) {
            result = result.multiply(onePlusRate);
        }
        
        return result.setScale(2, RoundingMode.HALF_UP);
    }

    /**
     * Format file size in bytes to human-readable string
     * @param bytes File size in bytes
     * @return Formatted size string (e.g., "1.5 MB")
     */
    public static String formatFileSize(long bytes) {
        if (bytes < 1024) return bytes + " B";
        
        int exp = (int) (Math.log(bytes) / Math.log(1024));
        String pre = "KMGTPE".charAt(exp - 1) + "";
        
        return String.format("%.1f %sB", bytes / Math.pow(1024, exp), pre);
    }

    /**
     * Generate random number between min and max (inclusive)
     * @param min Minimum value
     * @param max Maximum value
     * @return Random number
     */
    public static int random(int min, int max) {
        return min + (int)(Math.random() * ((max - min) + 1));
    }

    /**
     * Generate random BigDecimal between min and max
     * @param min Minimum value
     * @param max Maximum value
     * @param scale Decimal places
     * @return Random BigDecimal
     */
    public static BigDecimal random(BigDecimal min, BigDecimal max, int scale) {
        BigDecimal randomBigDecimal = min.add(
            BigDecimal.valueOf(Math.random()).multiply(max.subtract(min))
        );
        return randomBigDecimal.setScale(scale, RoundingMode.HALF_UP);
    }

    /**
     * Check if number is even
     * @param number Number to check
     * @return true if number is even
     */
    public static boolean isEven(int number) {
        return number % 2 == 0;
    }

    /**
     * Check if number is odd
     * @param number Number to check
     * @return true if number is odd
     */
    public static boolean isOdd(int number) {
        return number % 2 != 0;
    }

    /**
     * Calculate factorial of number
     * @param n Number
     * @return Factorial of n
     */
    public static long factorial(int n) {
        if (n < 0) throw new IllegalArgumentException("Number must be non-negative");
        if (n == 0 || n == 1) return 1;
        
        long result = 1;
        for (int i = 2; i <= n; i++) {
            result *= i;
        }
        return result;
    }

    /**
     * Check if number is prime
     * @param number Number to check
     * @return true if number is prime
     */
    public static boolean isPrime(int number) {
        if (number <= 1) return false;
        if (number <= 3) return true;
        if (number % 2 == 0 || number % 3 == 0) return false;
        
        for (int i = 5; i * i <= number; i += 6) {
            if (number % i == 0 || number % (i + 2) == 0) {
                return false;
            }
        }
        return true;
    }

    /**
     * Calculate greatest common divisor (GCD)
     * @param a First number
     * @param b Second number
     * @return GCD of a and b
     */
    public static int gcd(int a, int b) {
        while (b != 0) {
            int temp = b;
            b = a % b;
            a = temp;
        }
        return Math.abs(a);
    }

    /**
     * Calculate least common multiple (LCM)
     * @param a First number
     * @param b Second number
     * @return LCM of a and b
     */
    public static int lcm(int a, int b) {
        if (a == 0 || b == 0) return 0;
        return Math.abs(a * b) / gcd(a, b);
    }
}

