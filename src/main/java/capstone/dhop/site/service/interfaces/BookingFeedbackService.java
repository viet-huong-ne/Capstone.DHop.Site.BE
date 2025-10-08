package capstone.dhop.site.service.interfaces;

import capstone.dhop.site.dto.request.booking.BookingFeedbackRequest;
import capstone.dhop.site.dto.request.booking.UpdateBookingFeedbackRequest;
import capstone.dhop.site.dto.response.booking.BookingFeedbackResponse;
import java.util.ArrayList;

public interface BookingFeedbackService {
    ArrayList<BookingFeedbackResponse> getAllBookingFeedback(Long id);

    BookingFeedbackResponse getBookingFeedbackByBookingId(Long id);

    BookingFeedbackResponse addFeedback(BookingFeedbackRequest model);

    BookingFeedbackResponse updateFeedback(UpdateBookingFeedbackRequest model);

    void deleteFeedback(Long id);

    BookingFeedbackResponse getBookingFeedback(Long id);
}
