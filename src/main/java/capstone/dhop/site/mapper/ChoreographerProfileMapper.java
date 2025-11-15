package capstone.dhop.site.mapper;

import capstone.dhop.site.dto.response.choreographer.ChoreographerProfileResponse;
import capstone.dhop.site.model.ChoreographerProfile;
import java.util.stream.Collectors;
import org.springframework.stereotype.Component;

@Component
public class ChoreographerProfileMapper {
    public static ChoreographerProfileResponse build(ChoreographerProfile p) {
        return ChoreographerProfileResponse.builder()
                .profileId(p.getId())
                .videos(p.getVideos())
                .images(p.getImages())
                .achievements(p.getAchievements())
                .experiences(
                        p.getExperiences().stream()
                                .map(ChoreographerExperienceMapper::from)
                                .toList()
                )
                .build();
    }

}
