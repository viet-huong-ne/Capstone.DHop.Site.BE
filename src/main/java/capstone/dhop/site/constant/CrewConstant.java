package capstone.dhop.site.constant;

/**
 * Constants for crew management operations
 * Contains configuration values, limits, and rules for crew members
 * 
 * @author DHop Development Team
 * @version 1.0
 * @since 2024
 */
public final class CrewConstant {

    // Private constructor to prevent instantiation
    private CrewConstant() {
        throw new AssertionError("Constants class cannot be instantiated");
    }

    /**
     * Crew member constraints
     */
    public static final class CrewConstraints {
        public static final int MIN_CREW_NAME_LENGTH = 2;
        public static final int MAX_CREW_NAME_LENGTH = 100;
        public static final int MAX_DESCRIPTION_LENGTH = 500;
        public static final int FREE_TIER_MAX_CREW = 0;
        public static final int BASE_TIER_MAX_CREW = 5;
        public static final int VIP_TIER_MAX_CREW = 15;
        public static final int PREMIUM_TIER_MAX_CREW = 30;
        public static final int MAX_CREW_BOOKINGS = 3;
        
        private CrewConstraints() {}
    }

    /**
     * Crew status types
     */
    public static final class CrewStatus {
        public static final String ACTIVE = "DANCE_CREW_ACTIVE";
        public static final String INACTIVE = "DANCE_CREW_INACTIVE";
        public static final String WORK = "DANCE_CREW_WORK";
        public static final String SUSPENDED = "DANCE_CREW_SUSPENDED";
        
        private CrewStatus() {}
    }

    /**
     * Crew gender types
     */
    public static final class Gender {
        public static final boolean MALE = true;
        public static final boolean FEMALE = false;
        public static final String MALE_DISPLAY = "Nam";
        public static final String FEMALE_DISPLAY = "Nữ";
        
        private Gender() {}
    }

    /**
     * Crew validation messages
     */
    public static final class ValidationMessages {
        public static final String CREW_NOT_FOUND = "Crew member not found";
        public static final String CREW_NAME_REQUIRED = "Crew member name is required";
        public static final String CREW_NAME_TOO_LONG = "Crew member name is too long";
        public static final String CREW_DESCRIPTION_TOO_LONG = "Description is too long";
        public static final String CREW_IN_USE = "Crew member is currently in use";
        public static final String CREW_LIMIT_EXCEEDED = "Crew member limit exceeded";
        public static final String CREW_NOT_AVAILABLE = "Crew member is not available";
        public static final String CREW_BOOKING_CONFLICT = "Crew has booking conflict";
        public static final String DUPLICATE_CREW_SELECTION = "Duplicate crew member selected";
        public static final String INSUFFICIENT_CREW = "Insufficient crew members";
        
        private ValidationMessages() {}
    }

    /**
     * Crew sorting options
     */
    public static final class SortOptions {
        public static final String SORT_BY_NAME_ASC = "nameAsc";
        public static final String SORT_BY_NAME_DESC = "nameDesc";
        public static final String SORT_BY_STATUS = "status";
        public static final String SORT_BY_CREATED_DATE = "createdDate";
        public static final String SORT_BY_AVAILABILITY = "availability";
        public static final String SORT_BY_BOOKING_COUNT = "bookingCount";
        
        private SortOptions() {}
    }

    /**
     * Crew filter options
     */
    public static final class FilterOptions {
        public static final String FILTER_STATUS = "status";
        public static final String FILTER_GENDER = "gender";
        public static final String FILTER_AVAILABLE = "available";
        public static final String FILTER_BOOKING_COUNT = "bookingCount";
        
        private FilterOptions() {}
    }

    /**
     * Crew utilization levels
     */
    public static final class UtilizationLevels {
        public static final double LOW_UTILIZATION = 33.3; // < 33%
        public static final double MEDIUM_UTILIZATION = 66.6; // 33-66%
        public static final double HIGH_UTILIZATION = 100.0; // > 66%
        public static final String LOW = "LOW";
        public static final String MEDIUM = "MEDIUM";
        public static final String HIGH = "HIGH";
        public static final String FULL = "FULL";
        
        private UtilizationLevels() {}
    }

    /**
     * Crew assignment priorities
     */
    public static final class AssignmentPriority {
        public static final int HIGH_PRIORITY = 1;
        public static final int MEDIUM_PRIORITY = 2;
        public static final int LOW_PRIORITY = 3;
        public static final int NORMAL_PRIORITY = 2;
        
        private AssignmentPriority() {}
    }

    /**
     * Crew performance ratings
     */
    public static final class PerformanceRating {
        public static final int EXCELLENT = 5;
        public static final int GOOD = 4;
        public static final int AVERAGE = 3;
        public static final int BELOW_AVERAGE = 2;
        public static final int POOR = 1;
        
        private PerformanceRating() {}
    }

    /**
     * Crew notification events
     */
    public static final class NotificationEvents {
        public static final String CREW_ASSIGNED = "CREW_ASSIGNED";
        public static final String CREW_UNASSIGNED = "CREW_UNASSIGNED";
        public static final String CREW_STATUS_CHANGED = "CREW_STATUS_CHANGED";
        public static final String CREW_BOOKING_REMINDER = "CREW_BOOKING_REMINDER";
        public static final String CREW_LIMIT_WARNING = "CREW_LIMIT_WARNING";
        
        private NotificationEvents() {}
    }

    /**
     * Crew statistics types
     */
    public static final class StatisticsTypes {
        public static final String TOTAL_CREW = "totalCrew";
        public static final String ACTIVE_CREW = "activeCrew";
        public static final String WORKING_CREW = "workingCrew";
        public static final String AVAILABLE_CREW = "availableCrew";
        public static final String UTILIZATION_RATE = "utilizationRate";
        public static final String AVERAGE_BOOKINGS = "averageBookings";
        
        private StatisticsTypes() {}
    }

    /**
     * Crew search fields
     */
    public static final class SearchFields {
        public static final String NAME = "name";
        public static final String DESCRIPTION = "description";
        public static final String STATUS = "status";
        public static final String GENDER = "gender";
        
        private SearchFields() {}
    }

    /**
     * Crew export columns
     */
    public static final class ExportColumns {
        public static final String CREW_ID = "ID";
        public static final String CREW_NAME = "Name";
        public static final String GENDER = "Gender";
        public static final String STATUS = "Status";
        public static final String DESCRIPTION = "Description";
        public static final String ACTIVE_BOOKINGS = "Active Bookings";
        public static final String CREATED_DATE = "Created Date";
        
        private ExportColumns() {}
    }

    /**
     * Crew availability time windows
     */
    public static final class AvailabilityWindows {
        public static final int CHECK_WINDOW_DAYS = 7; // Check availability for next 7 days
        public static final int CONFLICT_BUFFER_MINUTES = 30; // Buffer time between bookings
        public static final int MIN_BOOKING_GAP_HOURS = 1; // Minimum gap between bookings
        
        private AvailabilityWindows() {}
    }

    /**
     * Crew bulk operation limits
     */
    public static final class BulkOperationLimits {
        public static final int MAX_BULK_CREATE = 10;
        public static final int MAX_BULK_UPDATE = 50;
        public static final int MAX_BULK_DELETE = 20;
        public static final int MAX_BULK_ASSIGN = 10;
        
        private BulkOperationLimits() {}
    }

    /**
     * Crew display preferences
     */
    public static final class DisplayPreferences {
        public static final String DISPLAY_FORMAT_FULL = "FULL"; // Name + Gender + Status
        public static final String DISPLAY_FORMAT_SHORT = "SHORT"; // Name only
        public static final String DISPLAY_FORMAT_WITH_STATS = "WITH_STATS"; // Name + Booking count
        
        private DisplayPreferences() {}
    }

    /**
     * Crew audit actions
     */
    public static final class AuditActions {
        public static final String CREATED = "CREATED";
        public static final String UPDATED = "UPDATED";
        public static final String DELETED = "DELETED";
        public static final String ASSIGNED = "ASSIGNED";
        public static final String UNASSIGNED = "UNASSIGNED";
        public static final String STATUS_CHANGED = "STATUS_CHANGED";
        
        private AuditActions() {}
    }

    /**
     * Crew cache keys
     */
    public static final class CacheKeys {
        public static final String CREW_PREFIX = "crew:";
        public static final String CREW_LIST_PREFIX = "crew:list:";
        public static final String CREW_AVAILABLE_PREFIX = "crew:available:";
        public static final String CREW_STATS_PREFIX = "crew:stats:";
        public static final int CACHE_TTL_MINUTES = 10;
        
        private CacheKeys() {}
    }
}

