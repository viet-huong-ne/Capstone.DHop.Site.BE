package capstone.dhop.site.util;

import java.time.*;
import java.time.format.DateTimeFormatter;
import java.util.TimeZone;

public final class DateTimeUtils {

    public static final ZoneId VN_ZONE = ZoneId.of("Asia/Ho_Chi_Minh");
    public static final DateTimeFormatter VN_FORMATTER = DateTimeFormatter.ofPattern("dd-MM-yyyy HH:mm");
    public static final DateTimeFormatter VN_DATE_FORMATTER = DateTimeFormatter.ofPattern("dd-MM-yyyy");
    public static final DateTimeFormatter VN_MONTH_FORMATTER = DateTimeFormatter.ofPattern("MM-yyyy");

    /**
     * Set JVM default timezone to Asia/Ho_Chi_Minh.
     * Safe to call at application startup (e.g. in @PostConstruct).
     */
    public static void setDefaultJvmTimeZone() {
        TimeZone.setDefault(TimeZone.getTimeZone(VN_ZONE));
    }

    /**
     * Return current ZonedDateTime in VN zone.
     */
    public static ZonedDateTime nowInVn() {
        return ZonedDateTime.now(VN_ZONE);
    }

    /**
     * Format current time in VN zone using dd-MM-yyyy HH:mm.
     */
    public static String formatNow() {
        return nowInVn().format(VN_FORMATTER);
    }

    /**
     * Format given ZonedDateTime to dd-MM-yyyy HH:mm in VN zone (converts instant).
     */
    public static String format(ZonedDateTime zdt) {
        if (zdt == null) return null;
        return zdt.withZoneSameInstant(VN_ZONE).format(VN_FORMATTER);
    }

    /**
     * Format given OffsetDateTime to dd-MM-yyyy HH:mm in VN zone.
     */
    public static String format(OffsetDateTime odt) {
        if (odt == null) return null;
        return odt.atZoneSameInstant(VN_ZONE).format(VN_FORMATTER);
    }

    /**
     * Format given Instant to dd-MM-yyyy HH:mm in VN zone.
     */
    public static String format(Instant instant) {
        if (instant == null) return null;
        return instant.atZone(VN_ZONE).format(VN_FORMATTER);
    }

    /**
     * Format given LocalDateTime as if it were in VN zone.
     * (If LocalDateTime actually represents a different zone, convert beforehand.)
     */
    public static String format(LocalDateTime ldt) {
        if (ldt == null) return null;
        return ldt.atZone(VN_ZONE).format(VN_FORMATTER);
    }

    /**
     * Format given LocalDate to dd-MM-yyyy.
     * Uses VN timezone context for consistency with other date formatting methods.
     */
    public static String format(LocalDate date) {
        if (date == null) return null;
        return date.format(VN_DATE_FORMATTER);
    }

    /**
     * Format given LocalDate to dd-MM-yyyy HH:mm by treating it as midnight in VN zone.
     */
    public static String formatWithTime(LocalDate date) {
        if (date == null) return null;
        return date.atStartOfDay(VN_ZONE).format(VN_FORMATTER);
    }

    /**
     * Format given LocalDate to MM-yyyy (month format).
     * Uses VN timezone context for consistency.
     */
    public static String formatMonth(LocalDate date) {
        if (date == null) return null;
        return date.format(VN_MONTH_FORMATTER);
    }

    /**
     * Format date range label: "dd-MM-yyyy - dd-MM-yyyy"
     */
    public static String formatDateRange(LocalDate startDate, LocalDate endDate) {
        if (startDate == null || endDate == null) return "";
        return format(startDate) + " - " + format(endDate);
    }

    /**
     * Parse string to LocalDate with dd-MM-yyyy format (VN format for display)
     * @param dateString Date string in dd-MM-yyyy format
     * @return LocalDate object or null if parsing fails
     */
    public static LocalDate parseDate(String dateString) {
        if (dateString == null || dateString.trim().isEmpty()) return null;
        try {
            return LocalDate.parse(dateString, VN_DATE_FORMATTER);
        } catch (Exception e) {
            return null;
        }
    }

    /**
     * Parse string to LocalDateTime with dd-MM-yyyy HH:mm format (VN format for display)
     * @param dateTimeString DateTime string in dd-MM-yyyy HH:mm format
     * @return LocalDateTime object or null if parsing fails
     */
    public static LocalDateTime parseDateTime(String dateTimeString) {
        if (dateTimeString == null || dateTimeString.trim().isEmpty()) return null;
        try {
            return LocalDateTime.parse(dateTimeString, VN_FORMATTER);
        } catch (Exception e) {
            return null;
        }
    }

    /**
     * Parse string to LocalDate from request format (yyyy-MM-dd or yyyy-MM-dd HH:mm:ss).
     * Chấp nhận cả date only và datetime string (lấy phần date).
     * @param dateString Date string in yyyy-MM-dd or yyyy-MM-dd HH:mm:ss format
     * @return LocalDate object or null if parsing fails
     */
    public static LocalDate parseDateFromRequest(String dateString) {
        if (dateString == null || dateString.trim().isEmpty()) return null;
        String trimmed = dateString.trim();

        // Thử parse với format "yyyy-MM-dd" (date only)
        try {
            return LocalDate.parse(trimmed, DateTimeFormatter.ofPattern("yyyy-MM-dd"));
        } catch (Exception e) {
            // Nếu không được, thử parse với datetime format và lấy phần date
            try {
                LocalDateTime dateTime =
                        LocalDateTime.parse(trimmed, DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
                return dateTime.toLocalDate();
            } catch (Exception e2) {
                try {
                    LocalDateTime dateTime =
                            LocalDateTime.parse(trimmed, DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss.SSS"));
                    return dateTime.toLocalDate();
                } catch (Exception e3) {
                    return null;
                }
            }
        }
    }

    /**
     * Parse string to LocalDateTime from request format.
     * Supports multiple formats:
     * - yyyy-MM-ddTHH:mm (ISO format without seconds)
     * - yyyy-MM-ddTHH:mm:ss (ISO format with seconds)
     * - yyyy-MM-ddTHH:mm:ss.SSS (ISO format with milliseconds)
     * - yyyy-MM-dd HH:mm (space separated without seconds)
     * - yyyy-MM-dd HH:mm:ss (space separated with seconds)
     * - yyyy-MM-dd HH:mm:ss.SSS (space separated with milliseconds)
     * @param dateTimeString DateTime string in various formats
     * @return LocalDateTime object or null if parsing fails
     */
    public static LocalDateTime parseDateTimeFromRequest(String dateTimeString) {
        if (dateTimeString == null || dateTimeString.trim().isEmpty()) return null;
        String trimmed = dateTimeString.trim();

        // Thử parse với ISO format trước (yyyy-MM-ddTHH:mm:ss) - format phổ biến từ FE
        try {
            // ISO format với 'T'
            if (trimmed.contains("T")) {
                // Thử parse format thiếu giây trước: yyyy-MM-ddTHH:mm
                try {
                    return LocalDateTime.parse(trimmed, DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm"));
                } catch (Exception e1) {
                    // Nếu không được, thử format có giây: yyyy-MM-ddTHH:mm:ss hoặc yyyy-MM-ddTHH:mm:ss.SSS
                    if (trimmed.contains(".")) {
                        return LocalDateTime.parse(trimmed, DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ss.SSS"));
                    } else {
                        return LocalDateTime.parse(trimmed, DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ss"));
                    }
                }
            }
        } catch (Exception e) {
            // Continue to try other formats
        }

        // Thử parse với format "yyyy-MM-dd HH:mm:ss" (space separated)
        try {
            return LocalDateTime.parse(trimmed, DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
        } catch (Exception e) {
            // Thử parse với format thiếu giây: yyyy-MM-dd HH:mm
            try {
                return LocalDateTime.parse(trimmed, DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm"));
            } catch (Exception e2) {
                // Thử parse với milliseconds
                try {
                    return LocalDateTime.parse(trimmed, DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss.SSS"));
                } catch (Exception e3) {
                    return null;
                }
            }
        }
    }

    /**
     * Check if given instant is in the past
     * @param instant Instant to check
     * @return true if instant is before now
     */
    public static boolean isInPast(Instant instant) {
        if (instant == null) return false;
        return instant.isBefore(Instant.now());
    }

    /**
     * Check if given instant is in the future
     * @param instant Instant to check
     * @return true if instant is after now
     */
    public static boolean isInFuture(Instant instant) {
        if (instant == null) return false;
        return instant.isAfter(Instant.now());
    }

    /**
     * Check if given LocalDate is today in VN timezone
     * @param date Date to check
     * @return true if date is today
     */
    public static boolean isToday(LocalDate date) {
        if (date == null) return false;
        return date.equals(LocalDate.now(VN_ZONE));
    }

    /**
     * Check if given LocalDate is in the past
     * @param date Date to check
     * @return true if date is before today
     */
    public static boolean isDateInPast(LocalDate date) {
        if (date == null) return false;
        return date.isBefore(LocalDate.now(VN_ZONE));
    }

    /**
     * Check if given LocalDate is in the future
     * @param date Date to check
     * @return true if date is after today
     */
    public static boolean isDateInFuture(LocalDate date) {
        if (date == null) return false;
        return date.isAfter(LocalDate.now(VN_ZONE));
    }

    /**
     * Get start of day instant for given date in VN timezone
     * @param date Local date
     * @return Instant representing start of day
     */
    public static Instant getStartOfDay(LocalDate date) {
        if (date == null) return null;
        return date.atStartOfDay(VN_ZONE).toInstant();
    }

    /**
     * Get end of day instant for given date in VN timezone
     * @param date Local date
     * @return Instant representing end of day (23:59:59.999)
     */
    public static Instant getEndOfDay(LocalDate date) {
        if (date == null) return null;
        return date.atTime(23, 59, 59, 999999999).atZone(VN_ZONE).toInstant();
    }

    /**
     * Calculate days between two instants
     * @param start Start instant
     * @param end End instant
     * @return Number of days between the two instants
     */
    public static long daysBetween(Instant start, Instant end) {
        if (start == null || end == null) return 0;
        LocalDate startDate = start.atZone(VN_ZONE).toLocalDate();
        LocalDate endDate = end.atZone(VN_ZONE).toLocalDate();
        return java.time.temporal.ChronoUnit.DAYS.between(startDate, endDate);
    }

    /**
     * Calculate hours between two instants
     * @param start Start instant
     * @param end End instant
     * @return Number of hours between the two instants
     */
    public static long hoursBetween(Instant start, Instant end) {
        if (start == null || end == null) return 0;
        return java.time.Duration.between(start, end).toHours();
    }

    /**
     * Calculate minutes between two instants
     * @param start Start instant
     * @param end End instant
     * @return Number of minutes between the two instants
     */
    public static long minutesBetween(Instant start, Instant end) {
        if (start == null || end == null) return 0;
        return java.time.Duration.between(start, end).toMinutes();
    }

    /**
     * Add days to instant
     * @param instant Base instant
     * @param days Number of days to add
     * @return New instant with days added
     */
    public static Instant addDays(Instant instant, long days) {
        if (instant == null) return null;
        return instant.plus(java.time.Duration.ofDays(days));
    }

    /**
     * Add hours to instant
     * @param instant Base instant
     * @param hours Number of hours to add
     * @return New instant with hours added
     */
    public static Instant addHours(Instant instant, long hours) {
        if (instant == null) return null;
        return instant.plus(java.time.Duration.ofHours(hours));
    }

    /**
     * Add minutes to instant
     * @param instant Base instant
     * @param minutes Number of minutes to add
     * @return New instant with minutes added
     */
    public static Instant addMinutes(Instant instant, long minutes) {
        if (instant == null) return null;
        return instant.plus(java.time.Duration.ofMinutes(minutes));
    }

    /**
     * Check if two time ranges overlap
     * @param start1 Start of first range
     * @param end1 End of first range
     * @param start2 Start of second range
     * @param end2 End of second range
     * @return true if ranges overlap
     */
    public static boolean isTimeRangeOverlap(Instant start1, Instant end1, Instant start2, Instant end2) {
        if (start1 == null || end1 == null || start2 == null || end2 == null) return false;
        return start1.isBefore(end2) && start2.isBefore(end1);
    }

    /**
     * Get current date in VN timezone
     * @return Current LocalDate in VN timezone
     */
    public static LocalDate getCurrentDate() {
        return LocalDate.now(VN_ZONE);
    }

    /**
     * Get current datetime in VN timezone
     * @return Current LocalDateTime in VN timezone
     */
    public static LocalDateTime getCurrentDateTime() {
        return LocalDateTime.now(VN_ZONE);
    }

    /**
     * Get current instant
     * @return Current Instant
     */
    public static Instant getCurrentInstant() {
        return Instant.now();
    }

    /**
     * Convert LocalDateTime to Instant in VN timezone
     * @param localDateTime Local date time
     * @return Instant representation
     */
    public static Instant toInstant(LocalDateTime localDateTime) {
        if (localDateTime == null) return null;
        return localDateTime.atZone(VN_ZONE).toInstant();
    }

    /**
     * Convert LocalDate to Instant (start of day) in VN timezone
     * @param localDate Local date
     * @return Instant representation of start of day
     */
    public static Instant toInstant(LocalDate localDate) {
        if (localDate == null) return null;
        return localDate.atStartOfDay(VN_ZONE).toInstant();
    }

    /**
     * Convert Instant to LocalDateTime in VN timezone
     * @param instant Instant
     * @return LocalDateTime in VN timezone
     */
    public static LocalDateTime toLocalDateTime(Instant instant) {
        if (instant == null) return null;
        return LocalDateTime.ofInstant(instant, VN_ZONE);
    }

    /**
     * Convert Instant to LocalDate in VN timezone
     * @param instant Instant
     * @return LocalDate in VN timezone
     */
    public static LocalDate toLocalDate(Instant instant) {
        if (instant == null) return null;
        return instant.atZone(VN_ZONE).toLocalDate();
    }

    /**
     * Check if instant is within time range
     * @param instant Instant to check
     * @param start Start of range
     * @param end End of range
     * @return true if instant is within range (inclusive)
     */
    public static boolean isWithinRange(Instant instant, Instant start, Instant end) {
        if (instant == null || start == null || end == null) return false;
        return !instant.isBefore(start) && !instant.isAfter(end);
    }

    /**
     * Get first day of month for given date
     * @param date Date
     * @return First day of the month
     */
    public static LocalDate getFirstDayOfMonth(LocalDate date) {
        if (date == null) return null;
        return date.withDayOfMonth(1);
    }

    /**
     * Get last day of month for given date
     * @param date Date
     * @return Last day of the month
     */
    public static LocalDate getLastDayOfMonth(LocalDate date) {
        if (date == null) return null;
        return date.withDayOfMonth(date.lengthOfMonth());
    }

    /**
     * Format duration in minutes to human-readable string
     * @param minutes Duration in minutes
     * @return Formatted string like "2 giờ 30 phút"
     */
    public static String formatDuration(long minutes) {
        if (minutes < 0) return "0 phút";
        long hours = minutes / 60;
        long remainingMinutes = minutes % 60;

        if (hours > 0 && remainingMinutes > 0) {
            return hours + " giờ " + remainingMinutes + " phút";
        } else if (hours > 0) {
            return hours + " giờ";
        } else {
            return remainingMinutes + " phút";
        }
    }

    /**
     * Format instant to time only (HH:mm)
     * @param instant Instant to format
     * @return Time string in HH:mm format
     */
    public static String formatTimeOnly(Instant instant) {
        if (instant == null) return null;
        DateTimeFormatter timeFormatter = DateTimeFormatter.ofPattern("HH:mm");
        return instant.atZone(VN_ZONE).format(timeFormatter);
    }

    /**
     * Format instant to date only (dd-MM-yyyy)
     * @param instant Instant to format
     * @return Date string in dd-MM-yyyy format
     */
    public static String formatDateOnly(Instant instant) {
        if (instant == null) return null;
        return instant.atZone(VN_ZONE).toLocalDate().format(VN_DATE_FORMATTER);
    }
}
