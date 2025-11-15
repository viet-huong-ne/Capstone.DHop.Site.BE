package capstone.dhop.site.dto.response.dancer;

import capstone.dhop.site.dto.response.choreographer.ChoreographerExperienceResponse;
import lombok.Builder;
import lombok.Getter;

import java.util.List;
import java.util.Set;

@Getter
@Builder
public class DancerProfileResponse {
    private Long profileId;
    private Set<String> videos;
    private Set<String> images;
    private Set<String> achievements;
    private List<DancerExperienceResponse> experiences;
}
