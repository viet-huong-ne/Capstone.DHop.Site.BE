package capstone.dhop.site.service.interfaces;

import capstone.dhop.site.dto.request.*;
import capstone.dhop.site.dto.response.BookingFeedbackResponse;
import capstone.dhop.site.dto.response.SubscriptionResponse;
import capstone.dhop.site.dto.response.UserSubscriptionResponse;
import capstone.dhop.site.model.BookingFeedback;

import java.util.ArrayList;

public interface BookingFeedbackService {
    ArrayList<BookingFeedbackResponse> getAllBookingFeedback(Long id);

    BookingFeedbackResponse getBookingFeedbackByBookingId(Long id);

    BookingFeedbackResponse addFeedback(BookingFeedbackRequest model);

    BookingFeedbackResponse updateFeedback(UpdateBookingFeedbackRequest model);

    void deleteFeedback(Long id);

    BookingFeedbackResponse getBookingFeedback(Long id);
}
