package capstone.dhop.site.dto.response.booking;

import java.time.Instant;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class JobApplicationSummaryResponse {
    private Long id;
    private Long jobId;

    private Long providerUserId;
    private String providerName;
    private String providerType; // DANCER / CHOREOGRAPHER
    private Double providerRating;
    private Integer totalCompletedBookings;

    private String coverNote;
    private String status; // APPLIED / ACCEPTED / REJECTED / WITHDRAWN
    private Instant createdAt;
}

