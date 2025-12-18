package capstone.dhop.site.service.implement;

import capstone.dhop.site.dto.request.fcm.FirebaseNotificationRequest;
import capstone.dhop.site.dto.request.notification.NotificationRequest;
import capstone.dhop.site.exception.ApplicationException;
import capstone.dhop.site.exception.ErrorConstant;
import capstone.dhop.site.model.Booking;
import capstone.dhop.site.model.User;
import capstone.dhop.site.model.enums.NotificationCategory;
import capstone.dhop.site.repository.BookingRepository;
import capstone.dhop.site.repository.UserRepository;
import capstone.dhop.site.service.interfaces.FcmService;
import com.google.firebase.messaging.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Slf4j
@Service
@RequiredArgsConstructor
class FcmServiceImpl implements FcmService {

    private final FirebaseMessaging firebaseMessaging;
    private final UserRepository userRepository;
    private final BookingRepository bookingRepository;

    @Override
    public void sendNotificationToUser(
            String userUUID, capstone.dhop.site.model.nosql.Notification notificationRequest) {
        try {
            User user = userRepository
                    .findByUserUUID(userUUID)
                    .orElseThrow(() -> new ApplicationException(ErrorConstant.USER_NOT_FOUND));
            //            if (tokens.isEmpty()) {
            //                log.warn("No FCM tokens found for user: {}", userUUID);
            //                return;
            //            }
            String tokenStrings = user.getToken();

            if (tokenStrings.isEmpty() || tokenStrings.isBlank()) {
                log.warn("No valid FCM tokens found for user: {}", userUUID);
                return;
            }
            FirebaseNotificationRequest request = response(notificationRequest);
            sendNotificationToToken(tokenStrings, request);
        } catch (Exception e) {
            log.error("Failed to send notification to user: {}", userUUID, e);
        }
    }

    //    @Override
    //    public void sendNotificationToUsers(List<String> userUUIDs, NotificationRequest notificationRequest) {
    //        try {
    //            List<String> allTokens = new ArrayList<>();
    //            for (String userUUID : userUUIDs) {
    //                List<FcmToken> tokens = fcmTokenRepository.findByUserUserUUID(userUUID);
    //                allTokens.addAll(tokens.stream()
    //                        .map(FcmToken::getToken)
    //                        .filter(token -> token != null && !token.trim().isEmpty())
    //                        .toList());
    //            }
    //
    //            if (allTokens.isEmpty()) {
    //                log.warn("No valid FCM tokens found for any of the users");
    //                return;
    //            }
    //
    //            sendNotificationToTokens(allTokens, notificationRequest);
    //        } catch (Exception e) {
    //            log.error("Failed to send notification to multiple users", e);
    //        }
    //    }

    @Override
    public void sendNotificationToToken(String token, FirebaseNotificationRequest notificationRequest) {
        try {
            if (token == null || token.trim().isEmpty()) {
                log.warn("Invalid FCM token provided");
                return;
            }

            Message message = buildMessage(token, notificationRequest);
            String response = firebaseMessaging.send(message);
            log.info("Successfully sent FCM notification. Response: {}", response);
        } catch (FirebaseMessagingException e) {
            log.error("Failed to send FCM notification. Error code: {}", e.getErrorCode(), e);
            handleFirebaseMessagingException(token, e);
        } catch (Exception e) {
            log.error("Unexpected error sending FCM notification", e);
        }
    }

    private static FirebaseNotificationRequest response(capstone.dhop.site.model.nosql.Notification notification) {
        NotificationCategory category = NotificationCategory.fromEvent(notification.getEvent());

        FirebaseNotificationRequest.FirebaseNotificationRequestBuilder builder = FirebaseNotificationRequest.builder()
                .id(notification.getId())
                .userUUID(notification.getUserUUID())
                .title(notification.getTitle())
                .message(notification.getMessage())
                .type(notification.getType())
                .link(notification.getLink())
                .read(notification.isRead())
                .createdAt(notification.getCreatedAt())
                .notificationType(category != null ? category.getCode() : null)
                .notificationTypeDescription(category != null ? category.getDescription() : null);

        // Chỉ set field liên quan đến category
        if (category == NotificationCategory.BOOKING || category == NotificationCategory.COMPLAIN) {
            builder.bookingId(notification.getBookingId());
        }

        if (category == NotificationCategory.CHAT) {
            // Extract conversationId từ link: "/conversations/{id}"
            String link = notification.getLink();
            if (link != null && link.contains("conversation=")) {
                String conversationId = link.substring(link.indexOf("conversation=") + "conversation=".length());
                builder.conversationId(conversationId);
            }
        }

        if (category == NotificationCategory.COMPLAIN) {
            // Ưu tiên dùng complainId từ field, nếu không có thì extract từ link
            if (notification.getComplainId() != null) {
                builder.complainId(notification.getComplainId());
            } else {
                String link = notification.getLink();
                if (link != null && link.contains("/complain/")) {
                    String complainId = link.substring(link.lastIndexOf("/complain/") + 10);
                    builder.complainId(complainId);
                } else if (notification.getBookingId() != null) {
                    // Fallback: dùng bookingId nếu không có complainId
                    builder.complainId(notification.getBookingId());
                }
            }
        }

        if (category == NotificationCategory.SUBSCRIPTION) {
            // Extract subscriptionId từ link
            String link = notification.getLink();
            if (link != null && link.contains("/subscription/")) {
                String subscriptionId = link.substring(link.lastIndexOf("/subscription/") + 14);
                builder.subscriptionId(subscriptionId);
            }
        }

        // Không set các field không liên quan (sẽ là null và không xuất hiện trong JSON response)
        return builder.build();
    }

    @Override
    public void sendNotificationToTokens(String tokens, NotificationRequest notificationRequest) {
        if (tokens == null || tokens.isEmpty()) {
            log.warn("No tokens provided for batch notification");
            return;
        }

        try {
            // FCM allows sending to up to 500 tokens at once
            //            int batchSize = 500;
            //            for (int i = 0; i < tokens.size(); i += batchSize) {
            //                int end = Math.min(i + batchSize, tokens.size());
            //                List<String> batch = tokens.subList(i, end);

            Message message = Message.builder()
                    .setNotification(Notification.builder()
                            .setTitle(notificationRequest.getTitle())
                            .setBody(notificationRequest.getMessage())
                            .build())
                    .putData("title", notificationRequest.getTitle())
                    .putData("message", notificationRequest.getMessage())
                    .putData(
                            "type",
                            notificationRequest.getType() != null
                                    ? notificationRequest.getType().toString()
                                    : "")
                    .putData("link", notificationRequest.getLink() != null ? notificationRequest.getLink() : "")
                    .putData(
                            "event",
                            notificationRequest.getEvent() != null
                                    ? notificationRequest.getEvent().toString()
                                    : "")
                    .setToken(tokens)
                    // .addAllTokens(batch)
                    .build();

            String response = firebaseMessaging.send(message);
            // log.info("Batch notification sent. Success: {}, Failure: {}", response.getSuccessCount(),
            // response.getFailureCount());

            // Handle failed tokens
            //                if (response.getFailureCount() > 0) {
            //                    List<SendResponse> responses = response.getResponses();
            //                    for (int j = 0; j < responses.size(); j++) {
            //                        if (!responses.get(j).isSuccessful()) {
            //                            String failedToken = batch.get(j);
            //                            handleFirebaseMessagingException(
            //                                    failedToken, responses.get(j).getException());
            //                        }
            //                    }
            //                }
        } catch (Exception e) {
            log.error("Failed to send batch FCM notification", e);
        }
    }

    private Message buildMessage(String token, FirebaseNotificationRequest notificationRequest) {
        Message.Builder messageBuilder = Message.builder()
                .setToken(token)
                .setNotification(Notification.builder()
                        .setTitle(notificationRequest.getTitle())
                        .setBody(notificationRequest.getMessage())
                        .build())
                .putData("title", notificationRequest.getTitle())
                .putData("message", notificationRequest.getMessage());
        if (notificationRequest.getBookingId() != null
                && notificationRequest.getNotificationType().equals("BOOKING")) {
            try {
                Long id = Long.valueOf(notificationRequest.getBookingId());
                Booking booking = bookingRepository
                        .findById(id)
                        .orElseThrow(() -> new ApplicationException(ErrorConstant.BOOKING_NOT_FOUND));
                if (booking.getChoreography() != null) notificationRequest.setNotificationType("BOOKING_CHOREOGRAPHER");
                else notificationRequest.setNotificationType("BOOKING_DANCER");
            } catch (Exception e) {
                log.warn("Cannot load booking type for bookingId={}", notificationRequest.getBookingId());
            }
        }
        if (notificationRequest.getType() != null) {
            messageBuilder.putData("type", notificationRequest.getType().toString());
        }

        if (notificationRequest.getLink() != null) {
            messageBuilder.putData("link", notificationRequest.getLink());
        }

        //        if (notificationRequest.getNotificationType() != null) {
        //            messageBuilder.putData("event", notificationRequest.getNotificationType().toString());
        //        }
        if (notificationRequest.getNotificationType() != null) {
            messageBuilder.putData(
                    "notificationType",
                    notificationRequest.getNotificationType().toString());
        }
        if (notificationRequest.getBookingId() != null) {
            messageBuilder.putData(
                    "bookingId", notificationRequest.getBookingId().toString());
        }

        if (notificationRequest.getComplainId() != null) {
            messageBuilder.putData(
                    "complainId", notificationRequest.getComplainId().toString());
        }
        if (notificationRequest.getConversationId() != null) {
            messageBuilder.putData(
                    "conversationId", notificationRequest.getConversationId().toString());
        }

        return messageBuilder.build();
    }

    private void handleFirebaseMessagingException(String token, FirebaseMessagingException e) {
        String errorCode = e.getErrorCode().toString();
        log.warn("Firebase messaging error for token. Code: {}, Message: {}", errorCode, e.getMessage());

        // Remove invalid tokens from database
        if (errorCode != null
                && (errorCode.equals("invalid-argument")
                        || errorCode.equals("registration-token-not-registered")
                        || errorCode.equals("invalid-registration-token")
                        || errorCode.equals("messaging/invalid-registration-token")
                        || errorCode.equals("messaging/registration-token-not-registered"))) {

            User userWithToken = userRepository
                    .findByFCMToken(token)
                    .orElseThrow(() -> new ApplicationException(ErrorConstant.USER_NOT_FOUND));
            if (!userWithToken.getToken().isEmpty()) {
                userWithToken.setToken(null);
                userRepository.save(userWithToken);
                log.info("Removed invalid FCM token from database: {}", token);
            }
        }
    }
}
