package capstone.dhop.site.mapper;

import capstone.dhop.site.dto.response.choreographer.ChoreographerProfileResponse;
import capstone.dhop.site.model.ChoreographerProfile;
import org.springframework.stereotype.Component;

import java.util.stream.Collectors;

@Component
public class ChoreographerProfileMapper {
    public static ChoreographerProfileResponse build(ChoreographerProfile profile) {
        return ChoreographerProfileResponse.builder()
                .profileId(profile.getId())
                .videos(profile.getVideos())
                .images(profile.getImages())
                .achievements(profile.getAchievements())
                .experiences(profile.getExperiences().stream()
                        .map(ChoreographerExperienceMapper::from)
                        .collect(Collectors.toList()))
                .build();
    }


}
