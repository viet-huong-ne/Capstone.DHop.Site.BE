package capstone.dhop.site.dto.response.choreographer;

import capstone.dhop.site.model.ChoreographerProfile;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;
import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
public class ChoreographerProfileResponse {
    private Long profileId;
    private Set<String> videos;
    private Set<String> images;
    private Set<String> achievements;

    private List<ChoreographerExperienceResponse> experiences;

    public static ChoreographerProfileResponse from(ChoreographerProfile profile) {
        return ChoreographerProfileResponse.builder()
                .profileId(profile.getId())
                .videos(profile.getVideos())
                .images(profile.getImages())
                .achievements(profile.getAchievements())
                .experiences(profile.getExperiences().stream()
                        .map(ChoreographerExperienceResponse::from)
                        .collect(Collectors.toList()))
                .build();
    }
}
