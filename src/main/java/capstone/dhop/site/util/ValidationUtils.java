package capstone.dhop.site.util;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.Collection;
import java.util.regex.Pattern;

/**
 * Utility class for common validation operations
 * Provides reusable validation methods for various data types
 * 
 * @author DHop Development Team
 * @version 1.0
 * @since 2024
 */
public final class ValidationUtils {

    // Regex patterns
    private static final Pattern EMAIL_PATTERN = Pattern.compile(
        "^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$"
    );
    
    private static final Pattern PHONE_PATTERN = Pattern.compile(
        "^(\\+84|0)[0-9]{9,10}$"
    );
    
    private static final Pattern BANK_ACCOUNT_PATTERN = Pattern.compile(
        "^[0-9]{6,20}$"
    );
    
    private static final Pattern USERNAME_PATTERN = Pattern.compile(
        "^[a-zA-Z0-9._-]{3,50}$"
    );

    // Private constructor to prevent instantiation
    private ValidationUtils() {
        throw new AssertionError("Utility class cannot be instantiated");
    }

    /**
     * Check if string is null or empty
     * @param str String to check
     * @return true if string is null or empty
     */
    public static boolean isNullOrEmpty(String str) {
        return str == null || str.trim().isEmpty();
    }

    /**
     * Check if string is not null and not empty
     * @param str String to check
     * @return true if string is not null and not empty
     */
    public static boolean isNotEmpty(String str) {
        return !isNullOrEmpty(str);
    }

    /**
     * Check if collection is null or empty
     * @param collection Collection to check
     * @return true if collection is null or empty
     */
    public static boolean isNullOrEmpty(Collection<?> collection) {
        return collection == null || collection.isEmpty();
    }

    /**
     * Check if collection is not null and not empty
     * @param collection Collection to check
     * @return true if collection is not null and not empty
     */
    public static boolean isNotEmpty(Collection<?> collection) {
        return !isNullOrEmpty(collection);
    }

    /**
     * Validate email format
     * @param email Email string to validate
     * @return true if email format is valid
     */
    public static boolean isValidEmail(String email) {
        if (isNullOrEmpty(email)) return false;
        return EMAIL_PATTERN.matcher(email.trim()).matches();
    }

    /**
     * Validate Vietnamese phone number format
     * Accepts formats: +84xxxxxxxxx or 0xxxxxxxxx (9-10 digits after prefix)
     * @param phone Phone number to validate
     * @return true if phone format is valid
     */
    public static boolean isValidPhone(String phone) {
        if (isNullOrEmpty(phone)) return false;
        return PHONE_PATTERN.matcher(phone.trim()).matches();
    }

    /**
     * Validate bank account number format
     * @param accountNumber Bank account number (6-20 digits)
     * @return true if bank account format is valid
     */
    public static boolean isValidBankAccount(String accountNumber) {
        if (isNullOrEmpty(accountNumber)) return false;
        return BANK_ACCOUNT_PATTERN.matcher(accountNumber.trim()).matches();
    }

    /**
     * Validate username format
     * Allows alphanumeric characters, dots, underscores, and hyphens (3-50 chars)
     * @param username Username to validate
     * @return true if username format is valid
     */
    public static boolean isValidUsername(String username) {
        if (isNullOrEmpty(username)) return false;
        return USERNAME_PATTERN.matcher(username.trim()).matches();
    }

    /**
     * Validate string length within range
     * @param str String to check
     * @param minLength Minimum length (inclusive)
     * @param maxLength Maximum length (inclusive)
     * @return true if string length is within range
     */
    public static boolean isLengthInRange(String str, int minLength, int maxLength) {
        if (str == null) return false;
        int length = str.trim().length();
        return length >= minLength && length <= maxLength;
    }

    /**
     * Validate BigDecimal is positive
     * @param value BigDecimal to check
     * @return true if value is greater than zero
     */
    public static boolean isPositive(BigDecimal value) {
        return value != null && value.compareTo(BigDecimal.ZERO) > 0;
    }

    /**
     * Validate BigDecimal is non-negative
     * @param value BigDecimal to check
     * @return true if value is greater than or equal to zero
     */
    public static boolean isNonNegative(BigDecimal value) {
        return value != null && value.compareTo(BigDecimal.ZERO) >= 0;
    }

    /**
     * Validate Integer is positive
     * @param value Integer to check
     * @return true if value is greater than zero
     */
    public static boolean isPositive(Integer value) {
        return value != null && value > 0;
    }

    /**
     * Validate Long is positive
     * @param value Long to check
     * @return true if value is greater than zero
     */
    public static boolean isPositive(Long value) {
        return value != null && value > 0;
    }

    /**
     * Validate number is within range
     * @param value Value to check
     * @param min Minimum value (inclusive)
     * @param max Maximum value (inclusive)
     * @return true if value is within range
     */
    public static boolean isInRange(Integer value, int min, int max) {
        if (value == null) return false;
        return value >= min && value <= max;
    }

    /**
     * Validate number is within range
     * @param value Value to check
     * @param min Minimum value (inclusive)
     * @param max Maximum value (inclusive)
     * @return true if value is within range
     */
    public static boolean isInRange(Long value, long min, long max) {
        if (value == null) return false;
        return value >= min && value <= max;
    }

    /**
     * Validate BigDecimal is within range
     * @param value Value to check
     * @param min Minimum value (inclusive)
     * @param max Maximum value (inclusive)
     * @return true if value is within range
     */
    public static boolean isInRange(BigDecimal value, BigDecimal min, BigDecimal max) {
        if (value == null || min == null || max == null) return false;
        return value.compareTo(min) >= 0 && value.compareTo(max) <= 0;
    }

    /**
     * Validate instant is in the future
     * @param instant Instant to check
     * @return true if instant is after current time
     */
    public static boolean isFutureInstant(Instant instant) {
        return instant != null && instant.isAfter(Instant.now());
    }

    /**
     * Validate instant is in the past
     * @param instant Instant to check
     * @return true if instant is before current time
     */
    public static boolean isPastInstant(Instant instant) {
        return instant != null && instant.isBefore(Instant.now());
    }

    /**
     * Validate date is in the future
     * @param date Date to check
     * @return true if date is after current date
     */
    public static boolean isFutureDate(LocalDate date) {
        return date != null && date.isAfter(LocalDate.now(DateTimeUtils.VN_ZONE));
    }

    /**
     * Validate date is in the past
     * @param date Date to check
     * @return true if date is before current date
     */
    public static boolean isPastDate(LocalDate date) {
        return date != null && date.isBefore(LocalDate.now(DateTimeUtils.VN_ZONE));
    }

    /**
     * Validate start time is before end time
     * @param start Start instant
     * @param end End instant
     * @return true if start is before end
     */
    public static boolean isValidTimeRange(Instant start, Instant end) {
        return start != null && end != null && start.isBefore(end);
    }

    /**
     * Validate start date is before end date
     * @param start Start date
     * @param end End date
     * @return true if start is before end
     */
    public static boolean isValidDateRange(LocalDate start, LocalDate end) {
        return start != null && end != null && start.isBefore(end);
    }

    /**
     * Validate string contains only digits
     * @param str String to check
     * @return true if string contains only digits
     */
    public static boolean isNumeric(String str) {
        if (isNullOrEmpty(str)) return false;
        return str.matches("\\d+");
    }

    /**
     * Validate string contains only alphabetic characters
     * @param str String to check
     * @return true if string contains only alphabetic characters
     */
    public static boolean isAlphabetic(String str) {
        if (isNullOrEmpty(str)) return false;
        return str.matches("[a-zA-Z]+");
    }

    /**
     * Validate string contains only alphanumeric characters
     * @param str String to check
     * @return true if string contains only alphanumeric characters
     */
    public static boolean isAlphanumeric(String str) {
        if (isNullOrEmpty(str)) return false;
        return str.matches("[a-zA-Z0-9]+");
    }

    /**
     * Validate price value (must be positive and have at most 2 decimal places)
     * @param price Price to validate
     * @return true if price is valid
     */
    public static boolean isValidPrice(BigDecimal price) {
        if (price == null || price.compareTo(BigDecimal.ZERO) <= 0) return false;
        return price.scale() <= 2;
    }

    /**
     * Validate percentage value (0-100)
     * @param percentage Percentage to validate
     * @return true if percentage is between 0 and 100
     */
    public static boolean isValidPercentage(BigDecimal percentage) {
        if (percentage == null) return false;
        return percentage.compareTo(BigDecimal.ZERO) >= 0 
            && percentage.compareTo(new BigDecimal("100")) <= 0;
    }

    /**
     * Validate URL format
     * @param url URL string to validate
     * @return true if URL format is valid
     */
    public static boolean isValidUrl(String url) {
        if (isNullOrEmpty(url)) return false;
        try {
            new java.net.URL(url);
            return true;
        } catch (Exception e) {
            return false;
        }
    }

    /**
     * Validate UUID format
     * @param uuid UUID string to validate
     * @return true if UUID format is valid
     */
    public static boolean isValidUUID(String uuid) {
        if (isNullOrEmpty(uuid)) return false;
        try {
            java.util.UUID.fromString(uuid);
            return true;
        } catch (IllegalArgumentException e) {
            return false;
        }
    }

    /**
     * Check if two strings are equal ignoring case
     * @param str1 First string
     * @param str2 Second string
     * @return true if strings are equal ignoring case
     */
    public static boolean equalsIgnoreCase(String str1, String str2) {
        if (str1 == null && str2 == null) return true;
        if (str1 == null || str2 == null) return false;
        return str1.equalsIgnoreCase(str2);
    }

    /**
     * Normalize phone number to standard format (+84xxxxxxxxx)
     * @param phone Phone number to normalize
     * @return Normalized phone number or null if invalid
     */
    public static String normalizePhone(String phone) {
        if (isNullOrEmpty(phone)) return null;
        String cleaned = phone.trim().replaceAll("[^0-9+]", "");
        
        if (cleaned.startsWith("0")) {
            return "+84" + cleaned.substring(1);
        } else if (cleaned.startsWith("84")) {
            return "+" + cleaned;
        } else if (cleaned.startsWith("+84")) {
            return cleaned;
        }
        return null;
    }

    /**
     * Sanitize string by trimming and removing extra whitespaces
     * @param str String to sanitize
     * @return Sanitized string or null if input is null
     */
    public static String sanitize(String str) {
        if (str == null) return null;
        return str.trim().replaceAll("\\s+", " ");
    }

    /**
     * Check if value is null
     * @param value Value to check
     * @return true if value is null
     */
    public static boolean isNull(Object value) {
        return value == null;
    }

    /**
     * Check if value is not null
     * @param value Value to check
     * @return true if value is not null
     */
    public static boolean isNotNull(Object value) {
        return value != null;
    }

    /**
     * Check if all values are not null
     * @param values Values to check
     * @return true if all values are not null
     */
    public static boolean allNotNull(Object... values) {
        if (values == null) return false;
        for (Object value : values) {
            if (value == null) return false;
        }
        return true;
    }

    /**
     * Check if any value is null
     * @param values Values to check
     * @return true if any value is null
     */
    public static boolean anyNull(Object... values) {
        if (values == null) return true;
        for (Object value : values) {
            if (value == null) return true;
        }
        return false;
    }

    /**
     * Validate rating value (1-5)
     * @param rating Rating to validate
     * @return true if rating is between 1 and 5
     */
    public static boolean isValidRating(Integer rating) {
        return rating != null && rating >= 1 && rating <= 5;
    }

    /**
     * Validate year value (reasonable range)
     * @param year Year to validate
     * @return true if year is between 1900 and current year + 10
     */
    public static boolean isValidYear(Integer year) {
        if (year == null) return false;
        int currentYear = java.time.Year.now().getValue();
        return year >= 1900 && year <= currentYear + 10;
    }

    /**
     * Validate team size (1-100)
     * @param teamSize Team size to validate
     * @return true if team size is valid
     */
    public static boolean isValidTeamSize(Integer teamSize) {
        return teamSize != null && teamSize >= 1 && teamSize <= 100;
    }

    /**
     * Validate duration in minutes (positive value)
     * @param minutes Duration in minutes
     * @return true if duration is positive
     */
    public static boolean isValidDuration(Integer minutes) {
        return minutes != null && minutes > 0;
    }
}

