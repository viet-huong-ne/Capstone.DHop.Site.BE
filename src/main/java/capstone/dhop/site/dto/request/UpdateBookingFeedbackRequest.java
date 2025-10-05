package capstone.dhop.site.dto.request;

import jakarta.validation.constraints.NotNull;
import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
public class UpdateBookingFeedbackRequest {
    @NotNull(message = "ID_NOT_NULL")
    private Long id;

    private String comment;

    private Integer rating;

    private Long bookingId;

    private Long fromUserId;

    private Long toUserId;
}
