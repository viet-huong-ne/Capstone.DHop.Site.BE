package capstone.dhop.site.cronjob;

import capstone.dhop.site.model.TrainingSession;
import capstone.dhop.site.model.enums.StatusEnum;
import capstone.dhop.site.repository.BookingRepository;
import capstone.dhop.site.service.interfaces.PaymentService;
import capstone.dhop.site.service.interfaces.StatusHelperService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;

@Component
@RequiredArgsConstructor
@Slf4j( topic = "Tự động huỷ booking sau 12h khi chưa được xác nhận")
public class BookingScheduler {
    private final BookingRepository bookingRepository;
    private final PaymentService paymentService;
    private final StatusHelperService statusHelperService;
    // Chạy mỗi 10 phút
    @Scheduled(fixedRate = 600000)
    public void autoCancelUnconfirmedBookings() {

        Instant expiredTime = Instant.now().minus(12, ChronoUnit.HOURS);
        bookingRepository.findAllPendingBefore(expiredTime).forEach(booking -> {
                booking.setStatus(statusHelperService.get(StatusEnum.BOOKING_CANCELLED));
                
                // Cập nhật trạng thái tất cả TrainingSession thành CANCELLED để release lịch
                if (booking.getTrainingSessions() != null && !booking.getTrainingSessions().isEmpty()) {
                    var sessionCancelledStatus = statusHelperService.get(StatusEnum.SESSION_CANCELLED);
                    for (TrainingSession session : booking.getTrainingSessions()) {
                        session.setStatus(sessionCancelledStatus);
                    }
                }
                
                bookingRepository.save(booking);
                //paymentService.refund(booking);
                log.info("Booking {} auto-cancelled (12h timeout)", booking.getId());
        });
        log.info("Hello");
    }
}
