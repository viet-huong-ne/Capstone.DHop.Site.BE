# NotificationServiceImplTest

## Overview
Unit tests for `NotificationServiceImpl` covering notification creation, retrieval, marking as read, and deletion functionality.

## Test Class Information
- **Package**: `capstone.dhop.site.service.implement`
- **Testing**: `NotificationServiceImpl`
- **Framework**: JUnit 5 with Mockito
- **Extension**: `MockitoExtension`

## Mocked Dependencies
- `AuthService` - Authentication and current user retrieval
- `NotificationRepository` - MongoDB notification repository
- `BookingRepository` - Booking data retrieval

## Test Data Setup
```java
@BeforeEach
void setUp() {
    testUser = new User();
    testUser.setUserUUID("test-uuid-123");

    testRequest = NotificationRequest.builder()
            .title("Test Title")
            .userUUID("test-uuid-123")
            .message("Test message")
            .type(NotificationType.info)
            .event(NotificationEventEnum.NEW_BOOKING)
            .build();
}
```

## Test Cases

### Create Notification Tests

#### ✅ Happy Case: Create notification successfully
**Test**: `testCreateNotification_Success()`
- **Scenario**: User creates a notification successfully
- **Given**: Valid notification request and authenticated user
- **When**: `createNotification()` is called
- **Then**: Notification is saved and response is returned
- **Verifications**: 
  - `authService.getCurrentUser()` called once
  - `notificationRepository.save()` called once

#### ❌ Bad Case: Create notification when user not logged in
**Test**: `testCreateNotification_NotLoggedIn()`
- **Scenario**: Attempting to create notification without authentication
- **Given**: No authenticated user (getCurrentUser returns null)
- **When**: `createNotification()` is called
- **Then**: `ApplicationException` with `NOT_LOGIN` error
- **Verifications**: Repository save never called

#### ✅ Happy Case: Create notification with null IDs
**Test**: `testCreateNotification_WithNullIds()`
- **Scenario**: Create notification without bookingId and complainId
- **Given**: Request with null bookingId and complainId
- **When**: `createNotification()` is called
- **Then**: Notification saved successfully
- **Verifications**: Notification repository save called once

### Save Notification Tests

#### ✅ Happy Case: Save notification successfully
**Test**: `testSaveNotification_Success()`
- **Scenario**: Direct save notification without authentication check
- **Given**: Valid notification request
- **When**: `saveNotification()` is called
- **Then**: Notification is saved to repository
- **Verifications**: Repository save called once

### Get Notifications Tests

#### ✅ Happy Case: Get notifications with pagination
**Test**: `testGetNotifications_Success()`
- **Scenario**: Retrieve paginated notifications for authenticated user
- **Given**: Page number 1, page size 10, authenticated user
- **When**: `getNotifications()` is called
- **Then**: Returns paginated notification responses
- **Verifications**: 
  - Total elements equals 1
  - Repository findAll called once

#### ❌ Bad Case: Get notifications when user not logged in
**Test**: `testGetNotifications_NotLoggedIn()`
- **Scenario**: Attempt to get notifications without authentication
- **Given**: No authenticated user
- **When**: `getNotifications()` is called
- **Then**: `ApplicationException` with `NOT_LOGIN` error
- **Verifications**: Repository never queried

#### ❌ Bad Case: Get notifications with invalid page number
**Test**: `testGetNotifications_InvalidPageNumber()`
- **Scenario**: Request with page number 0 (invalid)
- **Given**: Page number 0
- **When**: `getNotifications()` is called
- **Then**: `IllegalArgumentException` thrown
- **Verifications**: Validation occurs before repository call

#### ❌ Bad Case: Get notifications with invalid page size (too small)
**Test**: `testGetNotifications_InvalidPageSizeTooSmall()`
- **Scenario**: Page size 0 (below minimum)
- **Given**: Page size 0
- **When**: `getNotifications()` is called
- **Then**: `IllegalArgumentException` thrown

#### ❌ Bad Case: Get notifications with invalid page size (too large)
**Test**: `testGetNotifications_InvalidPageSizeTooLarge()`
- **Scenario**: Page size 101 (above maximum)
- **Given**: Page size 101
- **When**: `getNotifications()` is called
- **Then**: `IllegalArgumentException` thrown

#### ✅ Happy Case: Get notifications with booking type BOOKING_CHOREOGRAPHER
**Test**: `testGetNotifications_WithBookingChoreographer()`
- **Scenario**: Notifications related to choreographer bookings
- **Given**: Notification with choreographer booking
- **When**: `getNotifications()` is called
- **Then**: Returns notifications with booking type determined
- **Verifications**: Booking repository queried

#### ✅ Happy Case: Get notifications with booking type BOOKING_DANCER
**Test**: `testGetNotifications_WithBookingDancer()`
- **Scenario**: Notifications related to dancer bookings
- **Given**: Notification with dancer booking (null choreography)
- **When**: `getNotifications()` is called
- **Then**: Returns notifications with correct booking type
- **Verifications**: Booking repository queried

### Mark Notification as Read Tests

#### ✅ Happy Case: Mark notification as read
**Test**: `testMarkNotificationAsRead_Success()`
- **Scenario**: User marks a notification as read
- **Given**: Valid notification ID and authenticated user
- **When**: `markNotificationAsRead()` is called
- **Then**: Notification marked as read and saved
- **Verifications**: 
  - Notification `isRead()` returns true
  - Repository save called once

#### ❌ Bad Case: Mark notification as read when user not logged in
**Test**: `testMarkNotificationAsRead_NotLoggedIn()`
- **Scenario**: Attempt without authentication
- **Given**: No authenticated user
- **When**: `markNotificationAsRead()` is called
- **Then**: `ApplicationException` with `NOT_LOGIN` error

#### ❌ Bad Case: Mark notification as read when notification not found
**Test**: `testMarkNotificationAsRead_NotificationNotFound()`
- **Scenario**: Notification ID doesn't exist
- **Given**: Non-existent notification ID
- **When**: `markNotificationAsRead()` is called
- **Then**: `ApplicationException` with `NOTIFICATION_NOT_FOUND` error

### Mark All Notifications as Read Tests

#### ✅ Happy Case: Mark all notifications as read
**Test**: `testMarkAllNotificationAsRead_Success()`
- **Scenario**: User marks all their notifications as read
- **Given**: User has 2 unread notifications
- **When**: `markAllNotificationAsRead()` is called
- **Then**: All notifications marked as read and saved
- **Verifications**: 
  - Both notifications `isRead()` return true
  - Repository saveAll called once

#### ❌ Bad Case: Mark all notifications as read when user not logged in
**Test**: `testMarkAllNotificationAsRead_NotLoggedIn()`
- **Scenario**: Attempt without authentication
- **Given**: No authenticated user
- **When**: `markAllNotificationAsRead()` is called
- **Then**: `ApplicationException` with `NOT_LOGIN` error

#### ✅ Happy Case: Mark all notifications as read with empty list
**Test**: `testMarkAllNotificationAsRead_EmptyList()`
- **Scenario**: User has no notifications
- **Given**: Empty notification list
- **When**: `markAllNotificationAsRead()` is called
- **Then**: SaveAll called with empty list (no error)

### Delete Notification Tests

#### ✅ Happy Case: Delete notification successfully
**Test**: `testDeleteNotification_Success()`
- **Scenario**: User deletes their notification
- **Given**: Valid notification ID owned by user
- **When**: `deleteNotification()` is called
- **Then**: Notification deleted from repository
- **Verifications**: Repository delete called once

#### ❌ Bad Case: Delete notification when user not logged in
**Test**: `testDeleteNotification_NotLoggedIn()`
- **Scenario**: Attempt without authentication
- **Given**: No authenticated user
- **When**: `deleteNotification()` is called
- **Then**: `ApplicationException` with `NOT_LOGIN` error

#### ✅ Happy Case: Delete notification when notification not found (no exception)
**Test**: `testDeleteNotification_NotificationNotFound()`
- **Scenario**: Attempting to delete non-existent notification
- **Given**: Non-existent notification ID
- **When**: `deleteNotification()` is called
- **Then**: No exception thrown, gracefully handles
- **Verifications**: Repository delete never called

#### ❌ Bad Case: Delete notification belonging to different user
**Test**: `testDeleteNotification_DifferentUser()`
- **Scenario**: User attempts to delete another user's notification
- **Given**: Notification owned by different user
- **When**: `deleteNotification()` is called
- **Then**: Delete operation not performed
- **Verifications**: Repository delete never called

### Delete All Notifications Tests

#### ✅ Happy Case: Delete all notifications successfully
**Test**: `testDeleteAllNotification_Success()`
- **Scenario**: User deletes all their notifications
- **Given**: Authenticated user
- **When**: `deleteAllNotification()` is called
- **Then**: All user notifications deleted
- **Verifications**: Repository deleteAllByUserUUID called once

#### ❌ Bad Case: Delete all notifications when user not logged in
**Test**: `testDeleteAllNotification_NotLoggedIn()`
- **Scenario**: Attempt without authentication
- **Given**: No authenticated user
- **When**: `deleteAllNotification()` is called
- **Then**: `ApplicationException` with `NOT_LOGIN` error

## Summary
- **Total Test Cases**: 26
- **Happy Cases**: 14
- **Bad Cases**: 12
- **Coverage Areas**:
  - Create notifications
  - Save notifications
  - Get notifications with pagination
  - Mark notifications as read (single and all)
  - Delete notifications (single and all)
  - Authentication validation
  - Input validation
  - Authorization checks

## Key Testing Patterns
1. **Authentication Validation**: All operations require authenticated user
2. **Pagination Validation**: Page number and size bounds checking
3. **Authorization**: Users can only modify their own notifications
4. **Graceful Handling**: Some operations handle missing data gracefully
5. **Event Integration**: Notifications support various event types (NEW_BOOKING, CHAT_MESSAGE, etc.)

