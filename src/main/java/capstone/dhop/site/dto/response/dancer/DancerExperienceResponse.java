package capstone.dhop.site.dto.response.dancer;

import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
public class DancerExperienceResponse {
    private Long id;
    private String title;
    private String subject;
    private String years;
}
