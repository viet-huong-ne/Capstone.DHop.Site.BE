package capstone.dhop.site.util;

import java.time.*;
import java.time.format.DateTimeFormatter;
import java.util.TimeZone;

public final class DateTimeUtils {

    public static final ZoneId VN_ZONE = ZoneId.of("Asia/Ho_Chi_Minh");
    public static final DateTimeFormatter VN_FORMATTER = DateTimeFormatter.ofPattern("dd-MM-yyyy HH:mm");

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
}
