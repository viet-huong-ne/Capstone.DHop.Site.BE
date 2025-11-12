package capstone.dhop.site.dto.request.training;

import lombok.*;

import java.util.List;
import java.util.Set;

@Builder
@Getter
@NoArgsConstructor
@AllArgsConstructor
public class TrainingSessionUpdateStatusRequest {

    private Long trainingSessionId;

    private String staus;



}
