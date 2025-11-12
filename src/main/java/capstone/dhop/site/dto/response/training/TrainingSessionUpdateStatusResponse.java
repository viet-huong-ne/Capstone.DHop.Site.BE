package capstone.dhop.site.dto.response.training;

import lombok.*;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TrainingSessionUpdateStatusResponse {
    private Long trainingSessionId;

    private String staus;

}
