package capstone.dhop.site.dto.response;

import lombok.*;

import java.time.Instant;

@Getter
@Setter
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class BookingFeedbackResponse {
    private Long id;

    private String comment;

    private Integer rating;

    private String fromUser;

    private String status;

    private String toUser;

    private Instant createdAt;
}
