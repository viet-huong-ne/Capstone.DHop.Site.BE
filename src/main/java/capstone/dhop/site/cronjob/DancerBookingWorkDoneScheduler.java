package capstone.dhop.site.cronjob;

import static capstone.dhop.site.model.enums.NotificationEventEnum.BOOKING_COMPLETED;

import capstone.dhop.site.event.NotificationEvent;
import capstone.dhop.site.mapper.NotificationMapper;
import capstone.dhop.site.model.Booking;
import capstone.dhop.site.model.Status;
import capstone.dhop.site.model.enums.StatusEnum;
import capstone.dhop.site.repository.BookingRepository;
import capstone.dhop.site.service.interfaces.StatusHelperService;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.List;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
@RequiredArgsConstructor
@Slf4j(topic = "Dancer Booking WorkDone Scheduler")
public class DancerBookingWorkDoneScheduler {

    private final BookingRepository bookingRepository;
    private final StatusHelperService statusHelperService;
    private final ApplicationEventPublisher applicationEventPublisher;

    // Chạy mỗi giờ: auto-complete các booking dancer ở trạng thái WORK_DONE quá 12h (không ở complain)
    @Scheduled(cron = "0 15 * * * ?")
    @Transactional
    public void autoCompleteWorkDone() {
        Instant expiredTime = Instant.now().minus(12, ChronoUnit.HOURS);
        log.info("Checking dancer bookings WORK_DONE before: {}", expiredTime);

        List<Booking> bookings = bookingRepository.findWorkDoneDancerBefore(expiredTime);
        Status completeStatus = statusHelperService.get(StatusEnum.BOOKING_COMPLETE);

        for (Booking booking : bookings) {
            // Bỏ qua nếu đang complain (có complain chưa completed/deny)
            if (booking.getBookingComplain() != null
                    && booking.getBookingComplain().stream()
                            .anyMatch(c -> c.getStatus() != null
                                    && !StatusEnum.COMPLAIN_COMPLETED
                                            .getName()
                                            .equals(c.getStatus().getStatusName())
                                    && !StatusEnum.COMPLAIN_DENY
                                            .getName()
                                            .equals(c.getStatus().getStatusName()))) {
                continue;
            }

            try {
                booking.setPreviousStatus(booking.getStatus());
                booking.setStatus(completeStatus);
                bookingRepository.save(booking);

                // Notification cho customer
                String customerUUID = booking.getCustomer().getUserUUID();
                applicationEventPublisher.publishEvent(new NotificationEvent(
                        this,
                        customerUUID,
                        BOOKING_COMPLETED,
                        NotificationMapper.bookingCompleted(booking.getId(), customerUUID)));

                // Notification cho dancer
                if (booking.getDancer() != null && booking.getDancer().getUser() != null) {
                    String dancerUUID = booking.getDancer().getUser().getUserUUID();
                    applicationEventPublisher.publishEvent(new NotificationEvent(
                            this,
                            dancerUUID,
                            BOOKING_COMPLETED,
                            NotificationMapper.bookingCompleted(booking.getId(), dancerUUID)));
                }

                log.info("Auto-completed booking {} from WORK_DONE after 12h", booking.getId());
            } catch (Exception e) {
                log.error("Error auto-completing booking {}: {}", booking.getId(), e.getMessage(), e);
            }
        }
    }
}

