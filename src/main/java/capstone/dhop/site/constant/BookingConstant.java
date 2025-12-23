package capstone.dhop.site.constant;

import java.math.BigDecimal;

/**
 * Constants for booking-related operations
 * Contains configuration values, limits, and rules for bookings
 * 
 * @author DHop Development Team
 * @version 1.0
 * @since 2024
 */
public final class BookingConstant {

    // Private constructor to prevent instantiation
    private BookingConstant() {
        throw new AssertionError("Constants class cannot be instantiated");
    }

    /**
     * Booking time constraints
     */
    public static final class TimeConstraints {
        public static final int MIN_BOOKING_DURATION_MINUTES = 30;
        public static final int MAX_BOOKING_DURATION_HOURS = 12;
        public static final int URGENT_BOOKING_MIN_HOURS = 16;
        public static final int STANDARD_BOOKING_MIN_WEEKS = 1;
        public static final int ACTIVATION_WINDOW_HOURS = 48;
        public static final int WORK_COMPLETION_WINDOW_BEFORE_MINUTES = 30;
        public static final int WORK_COMPLETION_WINDOW_AFTER_MINUTES = 30;
        public static final int CANCELLATION_FULL_REFUND_HOURS = 48;
        public static final int CANCELLATION_HALF_REFUND_HOURS = 24;
        public static final int CANCELLATION_QUARTER_REFUND_HOURS = 12;
        
        private TimeConstraints() {}
    }

    /**
     * Booking price constraints
     */
    public static final class PriceConstraints {
        public static final BigDecimal MIN_BOOKING_PRICE = new BigDecimal("100000"); // 100k VND
        public static final BigDecimal MAX_BOOKING_PRICE = new BigDecimal("100000000"); // 100M VND
        public static final BigDecimal MIN_TIP_AMOUNT = new BigDecimal("10000"); // 10k VND
        public static final BigDecimal MAX_TIP_AMOUNT = new BigDecimal("10000000"); // 10M VND
        public static final BigDecimal DEFAULT_PLATFORM_FEE_PERCENTAGE = new BigDecimal("10.00"); // 10%
        public static final BigDecimal VIP_PLATFORM_FEE_PERCENTAGE = new BigDecimal("5.00"); // 5%
        
        private PriceConstraints() {}
    }

    /**
     * Team size constraints
     */
    public static final class TeamSizeConstraints {
        public static final int MIN_TEAM_SIZE = 1;
        public static final int MAX_TEAM_SIZE = 100;
        public static final int DEFAULT_TEAM_SIZE = 5;
        public static final int SOLO_PERFORMANCE_SIZE = 1;
        public static final int DUO_PERFORMANCE_SIZE = 2;
        public static final int GROUP_PERFORMANCE_MIN_SIZE = 3;
        
        private TeamSizeConstraints() {}
    }

    /**
     * Booking nature types
     */
    public static final class BookingNature {
        public static final String URGENT = "URGENT";
        public static final String STANDARD = "STANDARD";
        public static final String SCHEDULED = "SCHEDULED";
        
        private BookingNature() {}
    }

    /**
     * Booking types
     */
    public static final class BookingType {
        public static final String DANCER = "DANCER";
        public static final String CHOREOGRAPHER = "CHOREOGRAPHER";
        public static final String TRAINING = "TRAINING";
        public static final String PERFORMANCE = "PERFORMANCE";
        public static final String WORKSHOP = "WORKSHOP";
        
        private BookingType() {}
    }

    /**
     * Refund percentages based on cancellation time
     */
    public static final class RefundPercentages {
        public static final BigDecimal FULL_REFUND = new BigDecimal("100.00");
        public static final BigDecimal HALF_REFUND = new BigDecimal("50.00");
        public static final BigDecimal QUARTER_REFUND = new BigDecimal("25.00");
        public static final BigDecimal NO_REFUND = BigDecimal.ZERO;
        
        private RefundPercentages() {}
    }

    /**
     * Penalty percentages for late cancellation
     */
    public static final class PenaltyPercentages {
        public static final BigDecimal NO_PENALTY = BigDecimal.ZERO;
        public static final BigDecimal LOW_PENALTY = new BigDecimal("10.00");
        public static final BigDecimal MEDIUM_PENALTY = new BigDecimal("25.00");
        public static final BigDecimal HIGH_PENALTY = new BigDecimal("50.00");
        
        private PenaltyPercentages() {}
    }

    /**
     * Booking limit constraints
     */
    public static final class BookingLimits {
        public static final int FREE_TIER_MAX_BOOKINGS = 3;
        public static final int BASE_TIER_MAX_BOOKINGS = 5;
        public static final int VIP_TIER_MAX_BOOKINGS = 10;
        public static final int PREMIUM_TIER_MAX_BOOKINGS = 20;
        public static final int UNLIMITED_BOOKINGS = Integer.MAX_VALUE;
        
        private BookingLimits() {}
    }

    /**
     * Extra service constraints
     */
    public static final class ExtraServiceConstraints {
        public static final int MIN_QUANTITY = 1;
        public static final int MAX_QUANTITY = 100;
        public static final BigDecimal MIN_SERVICE_PRICE = new BigDecimal("10000"); // 10k VND
        public static final BigDecimal MAX_SERVICE_PRICE = new BigDecimal("10000000"); // 10M VND
        
        private ExtraServiceConstraints() {}
    }

    /**
     * Booking validation messages
     */
    public static final class ValidationMessages {
        public static final String BOOKING_NOT_FOUND = "Booking not found";
        public static final String BOOKING_STATUS_INVALID = "Invalid booking status";
        public static final String BOOKING_TIME_INVALID = "Invalid booking time";
        public static final String BOOKING_DURATION_TOO_SHORT = "Booking duration too short";
        public static final String BOOKING_DURATION_TOO_LONG = "Booking duration too long";
        public static final String BOOKING_PRICE_INVALID = "Invalid booking price";
        public static final String TEAM_SIZE_INVALID = "Invalid team size";
        public static final String BOOKING_CANNOT_BE_CANCELLED = "Booking cannot be cancelled";
        public static final String BOOKING_CANNOT_BE_MODIFIED = "Booking cannot be modified";
        public static final String SCHEDULE_CONFLICT = "Schedule conflict detected";
        public static final String ACTIVATION_EXPIRED = "Activation window expired";
        
        private ValidationMessages() {}
    }

    /**
     * Notification event types for booking
     */
    public static final class NotificationEvents {
        public static final String BOOKING_CREATED = "BOOKING_CREATED";
        public static final String BOOKING_ACCEPTED = "BOOKING_ACCEPTED";
        public static final String BOOKING_REJECTED = "BOOKING_REJECTED";
        public static final String BOOKING_STARTED = "BOOKING_STARTED";
        public static final String BOOKING_COMPLETED = "BOOKING_COMPLETED";
        public static final String BOOKING_CANCELLED = "BOOKING_CANCELLED";
        public static final String BOOKING_FEEDBACK_RECEIVED = "BOOKING_FEEDBACK_RECEIVED";
        
        private NotificationEvents() {}
    }

    /**
     * Booking search and filter constants
     */
    public static final class SearchFilters {
        public static final String FILTER_STATUS = "status";
        public static final String FILTER_DATE = "date";
        public static final String FILTER_PRICE_MIN = "priceMin";
        public static final String FILTER_PRICE_MAX = "priceMax";
        public static final String FILTER_DANCER = "dancer";
        public static final String FILTER_CUSTOMER = "customer";
        public static final String FILTER_NATURE = "nature";
        
        private SearchFilters() {}
    }

    /**
     * Sort options for booking lists
     */
    public static final class SortOptions {
        public static final String SORT_BY_DATE_ASC = "dateAsc";
        public static final String SORT_BY_DATE_DESC = "dateDesc";
        public static final String SORT_BY_PRICE_ASC = "priceAsc";
        public static final String SORT_BY_PRICE_DESC = "priceDesc";
        public static final String SORT_BY_STATUS = "status";
        public static final String SORT_BY_CREATED_DATE = "createdDate";
        
        private SortOptions() {}
    }

    /**
     * Pagination defaults
     */
    public static final class Pagination {
        public static final int DEFAULT_PAGE_SIZE = 10;
        public static final int MAX_PAGE_SIZE = 100;
        public static final int MIN_PAGE_SIZE = 1;
        public static final int DEFAULT_PAGE_NUMBER = 0;
        
        private Pagination() {}
    }

    /**
     * Booking statistics periods
     */
    public static final class StatisticsPeriods {
        public static final String DAILY = "DAILY";
        public static final String WEEKLY = "WEEKLY";
        public static final String MONTHLY = "MONTHLY";
        public static final String QUARTERLY = "QUARTERLY";
        public static final String YEARLY = "YEARLY";
        public static final String ALL_TIME = "ALL_TIME";
        
        private StatisticsPeriods() {}
    }

    /**
     * Feedback rating constraints
     */
    public static final class FeedbackConstraints {
        public static final int MIN_RATING = 1;
        public static final int MAX_RATING = 5;
        public static final int MIN_COMMENT_LENGTH = 1;
        public static final int MAX_COMMENT_LENGTH = 1000;
        public static final int EXCELLENT_RATING = 5;
        public static final int GOOD_RATING = 4;
        public static final int AVERAGE_RATING = 3;
        public static final int POOR_RATING = 2;
        public static final int VERY_POOR_RATING = 1;
        
        private FeedbackConstraints() {}
    }

    /**
     * Booking reminder times (hours before)
     */
    public static final class ReminderTimes {
        public static final int REMINDER_24_HOURS = 24;
        public static final int REMINDER_12_HOURS = 12;
        public static final int REMINDER_6_HOURS = 6;
        public static final int REMINDER_3_HOURS = 3;
        public static final int REMINDER_1_HOUR = 1;
        
        private ReminderTimes() {}
    }

    /**
     * Transaction types for booking
     */
    public static final class TransactionTypes {
        public static final String PAYMENT = "PAYMENT";
        public static final String REFUND = "REFUND";
        public static final String HOLDING = "HOLDING";
        public static final String PAYOUT = "PAYOUT";
        public static final String FEE = "FEE";
        public static final String TIP = "TIP";
        
        private TransactionTypes() {}
    }

    /**
     * Booking export formats
     */
    public static final class ExportFormats {
        public static final String PDF = "PDF";
        public static final String EXCEL = "EXCEL";
        public static final String CSV = "CSV";
        public static final String JSON = "JSON";
        
        private ExportFormats() {}
    }

    /**
     * Cache keys for booking data
     */
    public static final class CacheKeys {
        public static final String BOOKING_PREFIX = "booking:";
        public static final String BOOKING_LIST_PREFIX = "booking:list:";
        public static final String BOOKING_STATS_PREFIX = "booking:stats:";
        public static final String BOOKING_COUNT_PREFIX = "booking:count:";
        public static final int CACHE_TTL_MINUTES = 15;
        
        private CacheKeys() {}
    }
}

