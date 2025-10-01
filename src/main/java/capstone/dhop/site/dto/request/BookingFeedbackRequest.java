package capstone.dhop.site.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
public class BookingFeedbackRequest {
    @NotBlank(message = "COMMENT_NOT_BLANK")
    private String comment;

    @NotNull(message = "RATING_VALUE")
    private Integer rating;

    @NotNull(message = "BOOKING_FEEDBACK")
    private Long bookingId;

    @NotNull(message = "BOOKING_FEEDBACK")
    private Long fromUserId;

    @NotNull(message = "BOOKING_FEEDBACK")
    private Long toUserId;
}
