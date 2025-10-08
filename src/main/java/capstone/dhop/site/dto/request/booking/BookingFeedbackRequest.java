package capstone.dhop.site.dto.request.booking;

import static capstone.dhop.site.exception.ErrorConstant.*;

import capstone.dhop.site.exception.ErrorKey;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
public class BookingFeedbackRequest {
    @NotBlank
    @ErrorKey(@ErrorKey.Mapping(constraint = NotBlank.class, error = COMMENT_NOT_BLANK))
    private String comment;

    @NotNull
    @ErrorKey(@ErrorKey.Mapping(constraint = NotNull.class, error = RATING_VALUE))
    private Integer rating;

    @NotNull
    @ErrorKey(@ErrorKey.Mapping(constraint = NotNull.class, error = BOOKING_FEEDBACK))
    private Long bookingId;

    @NotNull
    @ErrorKey(@ErrorKey.Mapping(constraint = NotNull.class, error = BOOKING_FEEDBACK))
    private Long fromUserId;

    @NotNull
    @ErrorKey(@ErrorKey.Mapping(constraint = NotNull.class, error = BOOKING_FEEDBACK))
    private Long toUserId;
}
