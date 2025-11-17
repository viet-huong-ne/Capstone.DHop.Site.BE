package capstone.dhop.site.cronjob;

import capstone.dhop.site.model.enums.StatusEnum;
import capstone.dhop.site.repository.BookingRepository;
import capstone.dhop.site.service.interfaces.PaymentService;
import capstone.dhop.site.service.interfaces.StatusHelperService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;

@Component
@RequiredArgsConstructor
@Slf4j( topic = "ffdf")
public class BookingScheduler {
    private final BookingRepository bookingRepository;
    private final PaymentService paymentService;
    private final StatusHelperService statusHelperService;
    // Chạy mỗi 10 phút
    @Scheduled(fixedRate = 600000)
    public void autoCancelUnconfirmedBookings() {

        LocalDateTime expiredTime = LocalDateTime.now().minusHours(12);

        bookingRepository.findAllPendingBefore(expiredTime).forEach(booking -> {

                booking.setStatus(statusHelperService.get(StatusEnum.BOOKING_CANCELLED));
                bookingRepository.save(booking);
                //paymentService.refund(booking);
                log.info("Booking {} auto-cancelled (12h timeout)", booking.getId());
        });
    }
}
