package capstone.dhop.site.dto.request.booking;

import static capstone.dhop.site.exception.ErrorConstant.ID_NOT_NULL;

import capstone.dhop.site.exception.ErrorKey;
import jakarta.validation.constraints.NotNull;
import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
public class UpdateBookingFeedbackRequest {
    @NotNull
    @ErrorKey(@ErrorKey.Mapping(constraint = NotNull.class, error = ID_NOT_NULL))
    private Long id;

    private String comment;

    private Integer rating;

    private Long bookingId;

    private Long fromUserId;

    private Long toUserId;
}
