package capstone.dhop.site.dto.response.booking;

import capstone.dhop.site.dto.response.training.TrainingSessionResponse;
import java.util.LinkedHashSet;
import java.util.Set;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class BookingCancelResponse {
    private Long bookingId;
    private String bookingStatusCode;
    private String bookingStatusDescription;

    @Builder.Default
    private Set<TrainingSessionResponse> trainingSessions = new LinkedHashSet<>();

    private String message;
}
