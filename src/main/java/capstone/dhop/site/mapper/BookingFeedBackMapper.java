package capstone.dhop.site.mapper;

import capstone.dhop.site.dto.response.booking.BookingFeedbackResponse;
import capstone.dhop.site.model.BookingFeedback;
import capstone.dhop.site.util.DateTimeUtils;
import org.springframework.stereotype.Component;

@Component
public class BookingFeedBackMapper {

    public static BookingFeedbackResponse build(BookingFeedback feedback) {
        return BookingFeedbackResponse.builder()
                .id(feedback.getId())
                .comment(feedback.getComment())
                .rating(feedback.getRating())
                .fromUser(feedback.getFromUser().getName())
                .status(feedback.getStatus().getStatusName())
                .toUser(feedback.getToUser().getName())
                .createdAt(DateTimeUtils.format(feedback.getCreatedAt()))
                .build();
    }
}
