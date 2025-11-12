package capstone.dhop.site.dto.response.choreographer;

import lombok.Builder;
import lombok.Getter;

import java.util.List;
import java.util.Set;

@Getter
@Builder
public class ChoreographerProfileResponse {
    private Long profileId;
    private Set<String> videos;
    private Set<String> images;
    private Set<String> achievements;
    private List<ChoreographerExperienceResponse> experiences;
}
