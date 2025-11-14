package capstone.dhop.site.dto.request.training;

import lombok.*;

@Builder
@Getter
@NoArgsConstructor
@AllArgsConstructor
public class TrainingSessionUpdateStatusRequest {

    private Long trainingSessionId;

    private String staus;
}
