package capstone.dhop.site.mapper;

import capstone.dhop.site.dto.response.choreographer.ChoreographerExperienceResponse;
import capstone.dhop.site.dto.response.dancer.DancerExperienceResponse;
import capstone.dhop.site.dto.response.dancer.DancerProfileResponse;
import capstone.dhop.site.model.DancerExperiences;
import capstone.dhop.site.model.DancerProfile;
import org.springframework.stereotype.Component;

@Component
public class DancerProfileMapper {
    public static DancerProfileResponse build(DancerProfile p) {
        return DancerProfileResponse.builder()
                .profileId(p.getId())
                .videos(p.getVideos())
                .images(p.getImages())
                .achievements(p.getAchievements())
                .experiences(
                        p.getExperiences().stream()
                                .map(DancerProfileMapper::from)
                                .toList()
                )
                .build();
    }

    public static DancerExperienceResponse from(DancerExperiences entity) {
        return DancerExperienceResponse.builder()
                .id(entity.getId())
                .title(entity.getTitle())
                .subject(entity.getSubject())
                .years(entity.getYears())
                .build();
    }
}
