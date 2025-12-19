package capstone.dhop.site.service.implement;

import capstone.dhop.site.dto.ResponseData;
import capstone.dhop.site.dto.request.notification.NotificationRequest;
import capstone.dhop.site.dto.request.notification.notification.NotificationResponse;
import capstone.dhop.site.exception.ApplicationException;
import capstone.dhop.site.exception.ErrorConstant;
import capstone.dhop.site.mapper.NotificationMapper;
import capstone.dhop.site.model.Booking;
import capstone.dhop.site.model.User;
import capstone.dhop.site.model.nosql.Notification;
import capstone.dhop.site.repository.BookingRepository;
import capstone.dhop.site.repository.nosql.NotificationRepository;
import capstone.dhop.site.service.interfaces.AuthService;
import capstone.dhop.site.service.interfaces.NotificationService;
import java.time.Instant;
import java.util.List;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
@Slf4j(topic = "Notification Service")
class NotificationServiceImpl implements NotificationService {

    private final AuthService authService;
    private final NotificationRepository notificationRepository;
    private final BookingRepository bookingRepository;

    @Override
    public NotificationResponse createNotification(NotificationRequest request) {
        User currentUser = authService.getCurrentUser();
        if (currentUser == null) {
            throw new ApplicationException(ErrorConstant.NOT_LOGIN);
        }

        log.info("Create notification for user {}", request.getUserUUID());

        Notification notification = Notification.builder()
                .userUUID(request.getUserUUID())
                .event(request.getEvent()) // Lưu event để phân loại
                .bookingId(request.getBookingId() != null ? String.valueOf(request.getBookingId()) : null)
                .complainId(request.getComplainId() != null ? String.valueOf(request.getComplainId()) : null)
                .title(request.getTitle())
                .message(request.getMessage())
                .type(request.getType())
                .link(request.getLink())
                .read(false)
                .createdAt(Instant.now())
                .build();

        notificationRepository.save(notification);

        return NotificationMapper.response(notification);
    }

    @Override
    public Notification saveNotification(NotificationRequest request) {
        Notification notification = Notification.builder()
                .type(request.getType())
                .event(request.getEvent()) // Lưu event để phân loại
                .message(request.getMessage())
                .userUUID(request.getUserUUID())
                .bookingId(request.getBookingId() != null ? String.valueOf(request.getBookingId()) : null)
                .complainId(request.getComplainId() != null ? String.valueOf(request.getComplainId()) : null)
                .title(request.getTitle())
                .link(request.getLink())
                .read(false)
                .createdAt(Instant.now())
                .build();
        return notificationRepository.save(notification);
    }

    @Override
    public Page<NotificationResponse> getNotifications(int pageNo, int pageSize) {
        User currentUser = authService.getCurrentUser();
        if (currentUser == null) {
            throw new ApplicationException(ErrorConstant.NOT_LOGIN);
        }

        if (pageNo < 1) {
            throw new IllegalArgumentException("Invalid page number or page size");
        }

        if (pageSize < 1 || pageSize > 100) {
            throw new IllegalArgumentException("Page size must be between 1 and 100");
        }

        Pageable pageable = PageRequest.of(pageNo - 1, pageSize, Sort.by(Sort.Direction.DESC, "createdAt"));

        Page<Notification> notifications =
                notificationRepository.findAllByUserUUID(currentUser.getUserUUID(), pageable);
        Page<NotificationResponse> responses = notifications.map(NotificationMapper::response);

        for (NotificationResponse response : responses) {
            if (response.getBookingId() != null
                    && response.getNotificationType().equals("BOOKING")) {
                try {
                    Long id = Long.valueOf(response.getBookingId());
                    Booking booking = bookingRepository
                            .findById(id)
                            .orElseThrow(() -> new ApplicationException(ErrorConstant.BOOKING_NOT_FOUND));
                    if (booking.getChoreography() != null) response.setNotificationType("BOOKING_CHOREOGRAPHER");
                    else response.setNotificationType("BOOKING_DANCER");
                } catch (Exception e) {
                    log.warn("Cannot load booking type for bookingId={}", response.getBookingId());
                }
            }
        }
        return responses;
    }

    @Override
    public void markNotificationAsRead(String notificationId) {
        User currentUser = authService.getCurrentUser();
        if (currentUser == null) {
            throw new ApplicationException(ErrorConstant.NOT_LOGIN);
        }
        Notification notification = notificationRepository
                .findById(notificationId)
                .orElseThrow(() -> new ApplicationException(ErrorConstant.NOTIFICATION_NOT_FOUND));
        notification.setRead(true);
        notificationRepository.save(notification);
    }

    @Override
    public void markAllNotificationAsRead() {
        User currentUser = authService.getCurrentUser();
        if (currentUser == null) {
            throw new ApplicationException(ErrorConstant.NOT_LOGIN);
        }
        List<Notification> notifications = notificationRepository.findAllByUserUUID(currentUser.getUserUUID());
        notifications.forEach(notification -> notification.setRead(true));
        notificationRepository.saveAll(notifications);
    }

    @Override
    public void deleteNotification(String notificationId) {
        User currentUser = authService.getCurrentUser();
        if (currentUser == null) {
            throw new ApplicationException(ErrorConstant.NOT_LOGIN);
        }
        notificationRepository
                .findById(notificationId)
                .filter(notification -> notification.getUserUUID().equals(currentUser.getUserUUID()))
                .ifPresent(notificationRepository::delete);
    }

    @Override
    public void deleteAllNotification() {
        User currentUser = authService.getCurrentUser();
        if (currentUser == null) {
            throw new ApplicationException(ErrorConstant.NOT_LOGIN);
        }
        notificationRepository.deleteAllByUserUUID(currentUser.getUserUUID());
    }

    @Override
    public ResponseData getUnreadNotificationCount() {
        User currentUser = authService.getCurrentUser();
        if (currentUser == null) {
            throw new ApplicationException(ErrorConstant.USER_NOT_FOUND);
        }
        long value = notificationRepository.countByUserUUIDAndReadFalse(currentUser.getUserUUID());
        return ResponseData.builder().code(null).message(null).result(value).build();
    }
}
