package capstone.dhop.site.util;

import capstone.dhop.site.model.User;
import java.time.Instant;
import java.util.HashMap;
import java.util.Map;

/**
 * Helper class for notification operations
 * Provides methods for building notification messages and metadata
 * 
 * @author DHop Development Team
 * @version 1.0
 * @since 2024
 */
public final class NotificationHelper {

    // Notification types
    public static final String TYPE_BOOKING = "BOOKING";
    public static final String TYPE_PAYMENT = "PAYMENT";
    public static final String TYPE_SYSTEM = "SYSTEM";
    public static final String TYPE_REMINDER = "REMINDER";
    public static final String TYPE_FEEDBACK = "FEEDBACK";

    // Notification priorities
    public static final String PRIORITY_LOW = "LOW";
    public static final String PRIORITY_MEDIUM = "MEDIUM";
    public static final String PRIORITY_HIGH = "HIGH";
    public static final String PRIORITY_URGENT = "URGENT";

    // Private constructor to prevent instantiation
    private NotificationHelper() {
        throw new AssertionError("Utility class cannot be instantiated");
    }

    /**
     * Build booking created notification message
     * @param bookingId Booking ID
     * @param dancerName Dancer name
     * @param startTime Start time
     * @return Notification message
     */
    public static String buildBookingCreatedMessage(Long bookingId, String dancerName, Instant startTime) {
        return String.format("Booking #%d với %s đã được tạo. Thời gian: %s",
            bookingId, dancerName, DateTimeUtils.format(startTime));
    }

    /**
     * Build booking accepted notification message
     * @param bookingId Booking ID
     * @param dancerName Dancer name
     * @return Notification message
     */
    public static String buildBookingAcceptedMessage(Long bookingId, String dancerName) {
        return String.format("Dancer %s đã chấp nhận booking #%d của bạn", 
            dancerName, bookingId);
    }

    /**
     * Build booking rejected notification message
     * @param bookingId Booking ID
     * @param dancerName Dancer name
     * @return Notification message
     */
    public static String buildBookingRejectedMessage(Long bookingId, String dancerName) {
        return String.format("Dancer %s đã từ chối booking #%d. Số tiền đã được hoàn lại vào ví của bạn", 
            dancerName, bookingId);
    }

    /**
     * Build booking started notification message
     * @param bookingId Booking ID
     * @param dancerName Dancer name
     * @return Notification message
     */
    public static String buildBookingStartedMessage(Long bookingId, String dancerName) {
        return String.format("Dancer %s đã bắt đầu công việc cho booking #%d", 
            dancerName, bookingId);
    }

    /**
     * Build booking completed notification message
     * @param bookingId Booking ID
     * @param dancerName Dancer name
     * @return Notification message
     */
    public static String buildBookingCompletedMessage(Long bookingId, String dancerName) {
        return String.format("Dancer %s đã hoàn thành công việc cho booking #%d. Vui lòng xác nhận", 
            dancerName, bookingId);
    }

    /**
     * Build booking cancelled notification message
     * @param bookingId Booking ID
     * @param cancelledBy Who cancelled
     * @return Notification message
     */
    public static String buildBookingCancelledMessage(Long bookingId, String cancelledBy) {
        return String.format("Booking #%d đã bị hủy bởi %s", bookingId, cancelledBy);
    }

    /**
     * Build payment received notification message
     * @param amount Amount received
     * @param bookingId Related booking ID
     * @return Notification message
     */
    public static String buildPaymentReceivedMessage(String amount, Long bookingId) {
        return String.format("Bạn đã nhận được thanh toán %s từ booking #%d", 
            amount, bookingId);
    }

    /**
     * Build refund processed notification message
     * @param amount Refund amount
     * @param bookingId Related booking ID
     * @return Notification message
     */
    public static String buildRefundProcessedMessage(String amount, Long bookingId) {
        return String.format("Số tiền %s đã được hoàn lại cho booking #%d", 
            amount, bookingId);
    }

    /**
     * Build booking reminder notification message
     * @param bookingId Booking ID
     * @param hoursUntilStart Hours until booking starts
     * @return Notification message
     */
    public static String buildBookingReminderMessage(Long bookingId, long hoursUntilStart) {
        return String.format("Nhắc nhở: Booking #%d sẽ bắt đầu trong %d giờ nữa", 
            bookingId, hoursUntilStart);
    }

    /**
     * Build feedback received notification message
     * @param bookingId Booking ID
     * @param rating Rating received
     * @return Notification message
     */
    public static String buildFeedbackReceivedMessage(Long bookingId, int rating) {
        return String.format("Bạn đã nhận được đánh giá %d sao cho booking #%d", 
            rating, bookingId);
    }

    /**
     * Build crew assigned notification message
     * @param crewName Crew member name
     * @param bookingId Booking ID
     * @return Notification message
     */
    public static String buildCrewAssignedMessage(String crewName, Long bookingId) {
        return String.format("Thành viên %s đã được phân công cho booking #%d", 
            crewName, bookingId);
    }

    /**
     * Build subscription expiring notification message
     * @param daysRemaining Days remaining
     * @return Notification message
     */
    public static String buildSubscriptionExpiringMessage(int daysRemaining) {
        return String.format("Gói đăng ký của bạn sẽ hết hạn trong %d ngày nữa", 
            daysRemaining);
    }

    /**
     * Build wallet balance low notification message
     * @param currentBalance Current balance
     * @param threshold Minimum threshold
     * @return Notification message
     */
    public static String buildWalletBalanceLowMessage(String currentBalance, String threshold) {
        return String.format("Số dư ví của bạn (%s) thấp hơn ngưỡng tối thiểu (%s)", 
            currentBalance, threshold);
    }

    /**
     * Create notification metadata map
     * @return Empty metadata map
     */
    public static Map<String, Object> createMetadata() {
        return new HashMap<>();
    }

    /**
     * Add booking ID to metadata
     * @param metadata Metadata map
     * @param bookingId Booking ID
     * @return Updated metadata
     */
    public static Map<String, Object> addBookingId(Map<String, Object> metadata, Long bookingId) {
        metadata.put("bookingId", bookingId);
        return metadata;
    }

    /**
     * Add user info to metadata
     * @param metadata Metadata map
     * @param user User
     * @return Updated metadata
     */
    public static Map<String, Object> addUserInfo(Map<String, Object> metadata, User user) {
        if (user != null) {
            metadata.put("userId", user.getId());
            metadata.put("userName", user.getName());
            metadata.put("userAvatar", user.getAvatar());
        }
        return metadata;
    }

    /**
     * Add priority to metadata
     * @param metadata Metadata map
     * @param priority Priority level
     * @return Updated metadata
     */
    public static Map<String, Object> addPriority(Map<String, Object> metadata, String priority) {
        metadata.put("priority", priority);
        return metadata;
    }

    /**
     * Add type to metadata
     * @param metadata Metadata map
     * @param type Notification type
     * @return Updated metadata
     */
    public static Map<String, Object> addType(Map<String, Object> metadata, String type) {
        metadata.put("type", type);
        return metadata;
    }

    /**
     * Add action URL to metadata
     * @param metadata Metadata map
     * @param actionUrl URL to navigate when clicking notification
     * @return Updated metadata
     */
    public static Map<String, Object> addActionUrl(Map<String, Object> metadata, String actionUrl) {
        metadata.put("actionUrl", actionUrl);
        return metadata;
    }

    /**
     * Add timestamp to metadata
     * @param metadata Metadata map
     * @return Updated metadata
     */
    public static Map<String, Object> addTimestamp(Map<String, Object> metadata) {
        metadata.put("timestamp", DateTimeUtils.getCurrentInstant());
        return metadata;
    }

    /**
     * Build complete notification data
     * @param title Notification title
     * @param message Notification message
     * @param type Notification type
     * @param priority Priority level
     * @param metadata Additional metadata
     * @return Complete notification data map
     */
    public static Map<String, Object> buildNotificationData(String title,
                                                             String message,
                                                             String type,
                                                             String priority,
                                                             Map<String, Object> metadata) {
        Map<String, Object> data = new HashMap<>();
        data.put("title", title);
        data.put("message", message);
        data.put("type", type);
        data.put("priority", priority);
        data.put("timestamp", DateTimeUtils.getCurrentInstant());
        
        if (metadata != null && !metadata.isEmpty()) {
            data.put("metadata", metadata);
        }
        
        return data;
    }

    /**
     * Check if notification is high priority
     * @param priority Priority string
     * @return true if high or urgent priority
     */
    public static boolean isHighPriority(String priority) {
        return PRIORITY_HIGH.equals(priority) || PRIORITY_URGENT.equals(priority);
    }

    /**
     * Get priority level value
     * @param priority Priority string
     * @return Numeric priority level (1-4)
     */
    public static int getPriorityLevel(String priority) {
        return switch (StringUtils.defaultIfNull(priority, PRIORITY_MEDIUM)) {
            case PRIORITY_URGENT -> 4;
            case PRIORITY_HIGH -> 3;
            case PRIORITY_MEDIUM -> 2;
            default -> 1;
        };
    }

    /**
     * Format notification title for booking
     * @param bookingId Booking ID
     * @param action Action taken
     * @return Formatted title
     */
    public static String formatBookingTitle(Long bookingId, String action) {
        return String.format("Booking #%d - %s", bookingId, action);
    }

    /**
     * Truncate message for notification preview
     * @param message Full message
     * @param maxLength Maximum length
     * @return Truncated message
     */
    public static String truncateForPreview(String message, int maxLength) {
        return StringUtils.truncate(message, maxLength);
    }

    /**
     * Build notification for expired booking
     * @param bookingId Booking ID
     * @return Notification message
     */
    public static String buildBookingExpiredMessage(Long bookingId) {
        return String.format("Booking #%d đã hết hạn và bị hủy tự động", bookingId);
    }

    /**
     * Build notification for upcoming booking
     * @param bookingId Booking ID
     * @param minutesUntilStart Minutes until start
     * @return Notification message
     */
    public static String buildBookingUpcomingMessage(Long bookingId, long minutesUntilStart) {
        if (minutesUntilStart >= 60) {
            long hours = minutesUntilStart / 60;
            return String.format("Booking #%d sẽ bắt đầu trong %d giờ nữa", bookingId, hours);
        } else {
            return String.format("Booking #%d sẽ bắt đầu trong %d phút nữa", bookingId, minutesUntilStart);
        }
    }

    /**
     * Build notification for new message
     * @param senderName Sender name
     * @param preview Message preview
     * @return Notification message
     */
    public static String buildNewMessageNotification(String senderName, String preview) {
        return String.format("%s: %s", senderName, truncateForPreview(preview, 50));
    }
}

