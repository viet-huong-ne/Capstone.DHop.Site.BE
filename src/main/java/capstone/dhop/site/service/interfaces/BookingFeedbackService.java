package capstone.dhop.site.service.interfaces;

import capstone.dhop.site.dto.request.booking.BookingFeedbackRequest;
import capstone.dhop.site.dto.request.booking.UpdateBookingFeedbackRequest;
import capstone.dhop.site.dto.response.booking.BookingFeedbackResponse;

import java.util.List;

public interface BookingFeedbackService {
    List<BookingFeedbackResponse> getAllBookingFeedback(Long id);


    BookingFeedbackResponse addFeedback(BookingFeedbackRequest model);

    BookingFeedbackResponse updateFeedback(UpdateBookingFeedbackRequest model);

    void deleteFeedback(Long id);
}
