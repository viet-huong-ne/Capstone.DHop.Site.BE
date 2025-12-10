package capstone.dhop.site.cronjob;

import static capstone.dhop.site.model.enums.NotificationEventEnum.BOOKING_REMINDER;

import capstone.dhop.site.event.NotificationEvent;
import capstone.dhop.site.mapper.NotificationMapper;
import capstone.dhop.site.model.Booking;
import capstone.dhop.site.model.TrainingSession;
import capstone.dhop.site.repository.BookingRepository;
import capstone.dhop.site.util.DateTimeUtils;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.Comparator;
import java.util.Optional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
@RequiredArgsConstructor
@Slf4j(topic = "Choreographer Booking Reminder Scheduler")
public class ChoreographerBookingReminderScheduler {

    private final BookingRepository bookingRepository;
    private final ApplicationEventPublisher applicationEventPublisher;

    // Chạy mỗi giờ để nhắc nhở về session đầu tiên sắp tới
    // Nhắc nhở trước 24h, 12h, 6h, 1h
    @Scheduled(cron = "0 0 * * * ?")
    @Transactional
    public void sendChoreographerBookingReminders() {
        Instant now = Instant.now();
        log.info("Checking choreographer bookings for reminders at: {}", now);

        var activatedBookings = bookingRepository.findAllActivatedChoreographer();
        long[] thresholds = {24L, 12L, 6L, 1L}; // Giờ trước session đầu tiên

        for (Booking booking : activatedBookings) {
            try {
                // Tìm session đầu tiên sắp tới (chưa diễn)
                Optional<TrainingSession> nextSessionOpt = findNextUpcomingSession(booking);
                if (nextSessionOpt.isEmpty()) {
                    continue; // Không có session nào sắp tới
                }

                TrainingSession nextSession = nextSessionOpt.get();
                LocalDateTime sessionTime = nextSession.getScheduledTime();
                Instant sessionInstant = sessionTime.atZone(DateTimeUtils.VN_ZONE).toInstant();
                
                // Tính số giờ còn lại đến session
                double hoursUntilSession = ChronoUnit.MINUTES.between(now, sessionInstant) / 60.0;

                // Kiểm tra các mốc nhắc nhở
                for (long threshold : thresholds) {
                    if (hoursUntilSession >= threshold - 0.5 && hoursUntilSession < threshold + 0.5) {
                        // Gửi notification cho customer
                        String customerUUID = booking.getCustomer().getUserUUID();
                        applicationEventPublisher.publishEvent(new NotificationEvent(
                                this,
                                customerUUID,
                                BOOKING_REMINDER,
                                NotificationMapper.choreographerBookingReminderForCustomer(
                                        booking.getId(), customerUUID, threshold, sessionTime)));

                        // Gửi notification cho choreographer
                        if (booking.getChoreography() != null
                                && booking.getChoreography().getUser() != null) {
                            String choreographerUUID = booking.getChoreography().getUser().getUserUUID();
                            applicationEventPublisher.publishEvent(new NotificationEvent(
                                    this,
                                    choreographerUUID,
                                    BOOKING_REMINDER,
                                    NotificationMapper.choreographerBookingReminderForChoreographer(
                                            booking.getId(), choreographerUUID, threshold, sessionTime)));
                        }

                        log.info(
                                "Sent reminder for choreographer booking {} - {}h before session at {}",
                                booking.getId(),
                                threshold,
                                sessionTime);
                        break; // Chỉ gửi một lần mỗi mốc
                    }
                }
            } catch (Exception e) {
                log.error(
                        "Error sending reminder for choreographer booking {}: {}",
                        booking.getId(),
                        e.getMessage(),
                        e);
            }
        }
    }

    /**
     * Tìm session đầu tiên sắp tới (chưa diễn) của booking
     */
    private Optional<TrainingSession> findNextUpcomingSession(Booking booking) {
        if (booking.getTrainingSessions() == null || booking.getTrainingSessions().isEmpty()) {
            return Optional.empty();
        }

        LocalDateTime now = LocalDateTime.now(DateTimeUtils.VN_ZONE);
        Instant nowInstant = now.atZone(DateTimeUtils.VN_ZONE).toInstant();

        return booking.getTrainingSessions().stream()
                .filter(session -> {
                    // Bỏ qua các session đã bị hủy hoặc đã hoàn thành
                    String statusName = session.getStatus() != null
                            ? session.getStatus().getStatusName()
                            : null;
                    if (statusName != null
                            && (statusName.equals("TRAINING_SESSION_CANCELLED")
                                    || statusName.equals("TRAINING_SESSION_SUCCESSFUL"))) {
                        return false;
                    }

                    // Chỉ lấy session trong tương lai
                    LocalDateTime sessionTime = session.getScheduledTime();
                    Instant sessionInstant = sessionTime.atZone(DateTimeUtils.VN_ZONE).toInstant();
                    return sessionInstant.isAfter(nowInstant);
                })
                .min(Comparator.comparing(TrainingSession::getScheduledTime));
    }
}

