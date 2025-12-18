package capstone.dhop.site.service.implement;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

import capstone.dhop.site.dto.ResponseData;
import capstone.dhop.site.dto.request.notification.NotificationRequest;
import capstone.dhop.site.dto.request.notification.notification.NotificationResponse;
import capstone.dhop.site.exception.ApplicationException;
import capstone.dhop.site.exception.ErrorConstant;
import capstone.dhop.site.model.Booking;
import capstone.dhop.site.model.Choreography;
import capstone.dhop.site.model.User;
import capstone.dhop.site.model.enums.NotificationEventEnum;
import capstone.dhop.site.model.enums.NotificationType;
import capstone.dhop.site.model.nosql.Notification;
import capstone.dhop.site.repository.BookingRepository;
import capstone.dhop.site.repository.nosql.NotificationRepository;
import capstone.dhop.site.service.interfaces.AuthService;
import java.time.Instant;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;

@ExtendWith(MockitoExtension.class)
class NotificationServiceImplTest {

    @Mock
    private AuthService authService;

    @Mock
    private NotificationRepository notificationRepository;

    @Mock
    private BookingRepository bookingRepository;

    @InjectMocks
    private NotificationServiceImpl notificationService;

    private User testUser;
    private NotificationRequest testRequest;
    private Notification testNotification;

    @BeforeEach
    void setUp() {
        testUser = new User();
        testUser.setUserUUID("test-uuid-123");

        testRequest = NotificationRequest.builder()
                .title("Test Title")
                .userUUID("test-uuid-123")
                .message("Test message")
                .type(NotificationType.info)
                .link("/test-link")
                .event(NotificationEventEnum.NEW_BOOKING)
                .bookingId(1L)
                .complainId(null)
                .build();

        testNotification = Notification.builder()
                .id("notification-id-1")
                .userUUID("test-uuid-123")
                .event(NotificationEventEnum.BOOKING_COMPLETED)
                .bookingId("1")
                .complainId(null)
                .title("Test Title")
                .message("Test message")
                .type(NotificationType.info)
                .link("/test-link")
                .read(false)
                .createdAt(Instant.now())
                .build();
    }

    // ==================== CREATE NOTIFICATION TESTS ====================

    @Test
    @DisplayName("Happy Case: Create notification successfully")
    void testCreateNotification_Success() {
        // Given
        when(authService.getCurrentUser()).thenReturn(testUser);
        when(notificationRepository.save(any(Notification.class))).thenReturn(testNotification);

        // When
        NotificationResponse response = notificationService.createNotification(testRequest);

        // Then
        assertNotNull(response);
        verify(authService, times(1)).getCurrentUser();
        verify(notificationRepository, times(1)).save(any(Notification.class));
    }

    @Test
    @DisplayName("Bad Case: Create notification when user not logged in")
    void testCreateNotification_NotLoggedIn() {
        // Given
        when(authService.getCurrentUser()).thenReturn(null);

        // When & Then
        ApplicationException exception =
                assertThrows(ApplicationException.class, () -> notificationService.createNotification(testRequest));

        assertEquals(
                ErrorConstant.NOT_LOGIN.getMessage(),
                exception.getErrorConstant().getMessage());
        verify(authService, times(1)).getCurrentUser();
        verify(notificationRepository, never()).save(any(Notification.class));
    }

    @Test
    @DisplayName("Happy Case: Create notification with null bookingId and complainId")
    void testCreateNotification_WithNullIds() {
        // Given
        NotificationRequest requestWithNullIds = NotificationRequest.builder()
                .title("Test Title")
                .userUUID("test-uuid-123")
                .message("Test message")
                .type(NotificationType.info)
                .link("/test-link")
                .event(NotificationEventEnum.CHAT_MESSAGE)
                .bookingId(null)
                .complainId(null)
                .build();

        when(authService.getCurrentUser()).thenReturn(testUser);
        when(notificationRepository.save(any(Notification.class))).thenReturn(testNotification);

        // When
        NotificationResponse response = notificationService.createNotification(requestWithNullIds);

        // Then
        assertNotNull(response);
        verify(notificationRepository, times(1)).save(any(Notification.class));
    }

    // ==================== SAVE NOTIFICATION TESTS ====================

    @Test
    @DisplayName("Happy Case: Save notification successfully")
    void testSaveNotification_Success() {
        // Given
        when(notificationRepository.save(any(Notification.class))).thenReturn(testNotification);

        // When
        notificationService.saveNotification(testRequest);

        // Then
        verify(notificationRepository, times(1)).save(any(Notification.class));
    }

    @Test
    @DisplayName("Happy Case: Get notifications with pagination")
    void testGetNotifications_Success() {
        // Given
        int pageNo = 1;
        int pageSize = 10;

        List<Notification> notifications = Arrays.asList(testNotification);
        Page<Notification> notificationPage = new PageImpl<>(notifications);

        when(authService.getCurrentUser()).thenReturn(testUser);
        when(notificationRepository.findAllByUserUUID(anyString(), any(Pageable.class)))
                .thenReturn(notificationPage);

        // When
        Page<NotificationResponse> result = notificationService.getNotifications(pageNo, pageSize);

        // Then
        assertNotNull(result);
        assertEquals(1, result.getTotalElements());
        verify(authService, times(1)).getCurrentUser();
        verify(notificationRepository, times(1)).findAllByUserUUID(anyString(), any(Pageable.class));
    }

    @Test
    @DisplayName("Bad Case: Get notifications when user not logged in")
    void testGetNotifications_NotLoggedIn() {
        // Given
        when(authService.getCurrentUser()).thenReturn(null);

        // When & Then
        ApplicationException exception =
                assertThrows(ApplicationException.class, () -> notificationService.getNotifications(1, 10));

        assertEquals(
                ErrorConstant.NOT_LOGIN.getMessage(),
                exception.getErrorConstant().getMessage());
        verify(authService, times(1)).getCurrentUser();
        verify(notificationRepository, never()).findAllByUserUUID(anyString(), any(Pageable.class));
    }

    @Test
    @DisplayName("Bad Case: Get notifications with invalid page number")
    void testGetNotifications_InvalidPageNumber() {
        // Given
        when(authService.getCurrentUser()).thenReturn(testUser);

        // When & Then
        assertThrows(IllegalArgumentException.class, () -> notificationService.getNotifications(0, 10));
        verify(authService, times(1)).getCurrentUser();
    }

    @Test
    @DisplayName("Bad Case: Get notifications with invalid page size (too small)")
    void testGetNotifications_InvalidPageSizeTooSmall() {
        // Given
        when(authService.getCurrentUser()).thenReturn(testUser);

        // When & Then
        assertThrows(IllegalArgumentException.class, () -> notificationService.getNotifications(1, 0));
    }

    @Test
    @DisplayName("Bad Case: Get notifications with invalid page size (too large)")
    void testGetNotifications_InvalidPageSizeTooLarge() {
        // Given
        when(authService.getCurrentUser()).thenReturn(testUser);

        // When & Then
        assertThrows(IllegalArgumentException.class, () -> notificationService.getNotifications(1, 101));
    }

    @Test
    @DisplayName("Happy Case: Get notifications with booking type BOOKING_CHOREOGRAPHER")
    void testGetNotifications_WithBookingChoreographer() {
        // Given
        int pageNo = 1;
        int pageSize = 10;

        Booking booking = new Booking();
        Choreography choreographer = new Choreography();
        booking.setChoreography(choreographer);

        List<Notification> notifications = Arrays.asList(testNotification);
        Page<Notification> notificationPage = new PageImpl<>(notifications);

        when(authService.getCurrentUser()).thenReturn(testUser);
        when(notificationRepository.findAllByUserUUID(anyString(), any(Pageable.class)))
                .thenReturn(notificationPage);
        when(bookingRepository.findById(1L)).thenReturn(Optional.of(booking));

        // When
        Page<NotificationResponse> result = notificationService.getNotifications(pageNo, pageSize);

        // Then
        assertNotNull(result);
        assertEquals(1, result.getTotalElements());
        verify(bookingRepository, times(1)).findById(1L);
    }

    @Test
    @DisplayName("Happy Case: Get notifications with booking type BOOKING_DANCER")
    void testGetNotifications_WithBookingDancer() {
        // Given
        int pageNo = 1;
        int pageSize = 10;

        Booking booking = new Booking();
        booking.setChoreography(null); // No choreographer means dancer booking

        List<Notification> notifications = Arrays.asList(testNotification);
        Page<Notification> notificationPage = new PageImpl<>(notifications);

        when(authService.getCurrentUser()).thenReturn(testUser);
        when(notificationRepository.findAllByUserUUID(anyString(), any(Pageable.class)))
                .thenReturn(notificationPage);
        when(bookingRepository.findById(1L)).thenReturn(Optional.of(booking));

        // When
        Page<NotificationResponse> result = notificationService.getNotifications(pageNo, pageSize);

        // Then
        assertNotNull(result);
        assertEquals(1, result.getTotalElements());
        verify(bookingRepository, times(1)).findById(1L);
    }

    // ==================== MARK NOTIFICATION AS READ TESTS ====================

    @Test
    @DisplayName("Happy Case: Mark notification as read")
    void testMarkNotificationAsRead_Success() {
        // Given
        String notificationId = "notification-id-1";
        when(authService.getCurrentUser()).thenReturn(testUser);
        when(notificationRepository.findById(notificationId)).thenReturn(Optional.of(testNotification));
        when(notificationRepository.save(any(Notification.class))).thenReturn(testNotification);

        // When
        notificationService.markNotificationAsRead(notificationId);

        // Then
        assertTrue(testNotification.isRead());
        verify(authService, times(1)).getCurrentUser();
        verify(notificationRepository, times(1)).findById(notificationId);
        verify(notificationRepository, times(1)).save(testNotification);
    }

    @Test
    @DisplayName("Bad Case: Mark notification as read when user not logged in")
    void testMarkNotificationAsRead_NotLoggedIn() {
        // Given
        when(authService.getCurrentUser()).thenReturn(null);

        // When & Then
        ApplicationException exception =
                assertThrows(ApplicationException.class, () -> notificationService.markNotificationAsRead("some-id"));

        assertEquals(
                ErrorConstant.NOT_LOGIN.getMessage(),
                exception.getErrorConstant().getMessage());
        verify(authService, times(1)).getCurrentUser();
        verify(notificationRepository, never()).findById(anyString());
    }

    @Test
    @DisplayName("Bad Case: Mark notification as read when notification not found")
    void testMarkNotificationAsRead_NotificationNotFound() {
        // Given
        String notificationId = "non-existent-id";
        when(authService.getCurrentUser()).thenReturn(testUser);
        when(notificationRepository.findById(notificationId)).thenReturn(Optional.empty());

        // When & Then
        ApplicationException exception = assertThrows(
                ApplicationException.class, () -> notificationService.markNotificationAsRead(notificationId));

        assertEquals(
                ErrorConstant.NOTIFICATION_NOT_FOUND.getMessage(),
                exception.getErrorConstant().getMessage());
        verify(notificationRepository, times(1)).findById(notificationId);
        verify(notificationRepository, never()).save(any(Notification.class));
    }

    // ==================== MARK ALL NOTIFICATIONS AS READ TESTS ====================

    @Test
    @DisplayName("Happy Case: Mark all notifications as read")
    void testMarkAllNotificationAsRead_Success() {
        // Given
        Notification notification1 = Notification.builder()
                .id("id-1")
                .userUUID("test-uuid-123")
                .read(false)
                .build();
        Notification notification2 = Notification.builder()
                .id("id-2")
                .userUUID("test-uuid-123")
                .read(false)
                .build();
        List<Notification> notifications = Arrays.asList(notification1, notification2);

        when(authService.getCurrentUser()).thenReturn(testUser);
        when(notificationRepository.findAllByUserUUID("test-uuid-123")).thenReturn(notifications);

        // When
        notificationService.markAllNotificationAsRead();

        // Then
        assertTrue(notification1.isRead());
        assertTrue(notification2.isRead());
        verify(authService, times(1)).getCurrentUser();
        verify(notificationRepository, times(1)).findAllByUserUUID("test-uuid-123");
        verify(notificationRepository, times(1)).saveAll(notifications);
    }

    @Test
    @DisplayName("Bad Case: Mark all notifications as read when user not logged in")
    void testMarkAllNotificationAsRead_NotLoggedIn() {
        // Given
        when(authService.getCurrentUser()).thenReturn(null);

        // When & Then
        ApplicationException exception =
                assertThrows(ApplicationException.class, () -> notificationService.markAllNotificationAsRead());

        assertEquals(
                ErrorConstant.NOT_LOGIN.getMessage(),
                exception.getErrorConstant().getMessage());
        verify(authService, times(1)).getCurrentUser();
        verify(notificationRepository, never()).findAllByUserUUID(anyString());
    }

    @Test
    @DisplayName("Happy Case: Mark all notifications as read with empty list")
    void testMarkAllNotificationAsRead_EmptyList() {
        // Given
        when(authService.getCurrentUser()).thenReturn(testUser);
        when(notificationRepository.findAllByUserUUID("test-uuid-123")).thenReturn(List.of());

        // When
        notificationService.markAllNotificationAsRead();

        // Then
        verify(notificationRepository, times(1)).saveAll(List.of());
    }

    // ==================== DELETE NOTIFICATION TESTS ====================

    @Test
    @DisplayName("Happy Case: Delete notification successfully")
    void testDeleteNotification_Success() {
        // Given
        String notificationId = "notification-id-1";
        when(authService.getCurrentUser()).thenReturn(testUser);
        when(notificationRepository.findById(notificationId)).thenReturn(Optional.of(testNotification));

        // When
        notificationService.deleteNotification(notificationId);

        // Then
        verify(authService, times(1)).getCurrentUser();
        verify(notificationRepository, times(1)).findById(notificationId);
        verify(notificationRepository, times(1)).delete(testNotification);
    }

    @Test
    @DisplayName("Bad Case: Delete notification when user not logged in")
    void testDeleteNotification_NotLoggedIn() {
        // Given
        when(authService.getCurrentUser()).thenReturn(null);

        // When & Then
        ApplicationException exception =
                assertThrows(ApplicationException.class, () -> notificationService.deleteNotification("some-id"));

        assertEquals(
                ErrorConstant.NOT_LOGIN.getMessage(),
                exception.getErrorConstant().getMessage());
        verify(authService, times(1)).getCurrentUser();
        verify(notificationRepository, never()).findById(anyString());
    }

    @Test
    @DisplayName("Happy Case: Delete notification when notification not found (no exception)")
    void testDeleteNotification_NotificationNotFound() {
        // Given
        String notificationId = "non-existent-id";
        when(authService.getCurrentUser()).thenReturn(testUser);
        when(notificationRepository.findById(notificationId)).thenReturn(Optional.empty());

        // When
        notificationService.deleteNotification(notificationId);

        // Then
        verify(notificationRepository, times(1)).findById(notificationId);
        verify(notificationRepository, never()).delete(any(Notification.class));
    }

    @Test
    @DisplayName("Bad Case: Delete notification belonging to different user")
    void testDeleteNotification_DifferentUser() {
        // Given
        String notificationId = "notification-id-1";
        Notification otherUserNotification = Notification.builder()
                .id(notificationId)
                .userUUID("different-uuid")
                .build();

        when(authService.getCurrentUser()).thenReturn(testUser);
        when(notificationRepository.findById(notificationId)).thenReturn(Optional.of(otherUserNotification));

        // When
        notificationService.deleteNotification(notificationId);

        // Then
        verify(notificationRepository, times(1)).findById(notificationId);
        verify(notificationRepository, never()).delete(any(Notification.class));
    }

    // ==================== DELETE ALL NOTIFICATIONS TESTS ====================

    @Test
    @DisplayName("Happy Case: Delete all notifications successfully")
    void testDeleteAllNotification_Success() {
        // Given
        when(authService.getCurrentUser()).thenReturn(testUser);

        // When
        notificationService.deleteAllNotification();

        // Then
        verify(authService, times(1)).getCurrentUser();
        verify(notificationRepository, times(1)).deleteAllByUserUUID("test-uuid-123");
    }

    @Test
    @DisplayName("Bad Case: Delete all notifications when user not logged in")
    void testDeleteAllNotification_NotLoggedIn() {
        // Given
        when(authService.getCurrentUser()).thenReturn(null);

        // When & Then
        ApplicationException exception =
                assertThrows(ApplicationException.class, () -> notificationService.deleteAllNotification());

        assertEquals(
                ErrorConstant.NOT_LOGIN.getMessage(),
                exception.getErrorConstant().getMessage());
        verify(authService, times(1)).getCurrentUser();
        verify(notificationRepository, never()).deleteAllByUserUUID(anyString());
    }

    // ==================== GET UNREAD NOTIFICATION COUNT TESTS ====================

    @Test
    @DisplayName("Happy Case: Get unread notification count")
    void testGetUnreadNotificationCount_Success() {
        // Given
        when(authService.getCurrentUser()).thenReturn(testUser);
        when(notificationRepository.countByUserUUIDAndReadFalse("test-uuid-123"))
                .thenReturn(5L);

        // When
        ResponseData result = notificationService.getUnreadNotificationCount();

        // Then
        assertNotNull(result);
        assertEquals(5L, result.getResult());
        verify(authService, times(1)).getCurrentUser();
        verify(notificationRepository, times(1)).countByUserUUIDAndReadFalse("test-uuid-123");
    }

    @Test
    @DisplayName("Bad Case: Get unread notification count when user not found")
    void testGetUnreadNotificationCount_UserNotFound() {
        // Given
        when(authService.getCurrentUser()).thenReturn(null);

        // When & Then
        ApplicationException exception =
                assertThrows(ApplicationException.class, () -> notificationService.getUnreadNotificationCount());

        assertEquals(
                ErrorConstant.USER_NOT_FOUND.getMessage(),
                exception.getErrorConstant().getMessage());
        verify(authService, times(1)).getCurrentUser();
        verify(notificationRepository, never()).countByUserUUIDAndReadFalse(anyString());
    }

    @Test
    @DisplayName("Happy Case: Get unread notification count returns zero")
    void testGetUnreadNotificationCount_Zero() {
        // Given
        when(authService.getCurrentUser()).thenReturn(testUser);
        when(notificationRepository.countByUserUUIDAndReadFalse("test-uuid-123"))
                .thenReturn(0L);

        // When
        ResponseData result = notificationService.getUnreadNotificationCount();

        // Then
        assertNotNull(result);
        assertEquals(0L, result.getResult());
    }
}
