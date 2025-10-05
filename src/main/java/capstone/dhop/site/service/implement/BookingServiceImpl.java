package capstone.dhop.site.service.implement;

import capstone.dhop.site.dto.request.ChoreographyBookingRequest;
import capstone.dhop.site.dto.response.BookingResponse;
import capstone.dhop.site.dto.response.ChoreographyBookingResponse;
import capstone.dhop.site.exception.ApplicationException;
import capstone.dhop.site.exception.ErrorConstant;
import capstone.dhop.site.model.Booking;
import capstone.dhop.site.model.BookingExtraService;
import capstone.dhop.site.model.enums.RoleEnum;
import capstone.dhop.site.model.enums.StatusEnum;
import capstone.dhop.site.repository.BookingRepository;
import capstone.dhop.site.service.interfaces.BookingService;
import capstone.dhop.site.service.interfaces.StatusHelperService;
import capstone.dhop.site.service.interfaces.StatusService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
@Slf4j(topic = "Booking Feedback Service")
public class BookingServiceImpl implements BookingService {
    private final BookingRepository bookingRepository;
    private final StatusHelperService statusHelperService;
    private final StatusService statusService;

    @Override
    public void updateStatus(Long bookingId, String status) {
        Booking booking = bookingRepository.findById(bookingId).orElseThrow(() -> new ApplicationException(ErrorConstant.BOOKING_NOT_FOUND));
        booking.setStatus(statusHelperService.get(StatusEnum.BOOKING_JOINED));
        bookingRepository.save(booking);
    }

    @Override
    public BookingResponse createChoreography(ChoreographyBookingRequest request) {

        Booking booking = new Booking();
        return null;
    }
}
