package capstone.dhop.site.mapper;

import capstone.dhop.site.dto.response.dancer.DancerExperienceResponse;
import capstone.dhop.site.dto.response.dancer.DancerProfileResponse;
import capstone.dhop.site.model.DancerExperiences;
import capstone.dhop.site.model.DancerProfile;
import capstone.dhop.site.util.HibernateUtils;
import java.util.Collections;
import org.springframework.stereotype.Component;

@Component
public class DancerProfileMapper {
    public static DancerProfileResponse build(DancerProfile p) {
        if (p == null) {
            return null;
        }

        return DancerProfileResponse.builder()
                .profileId(p.getId())
                .videos(HibernateUtils.safeGetSet(p.getVideos()))
                .images(HibernateUtils.safeGetSet(p.getImages()))
                .achievements(HibernateUtils.safeGetSet(p.getAchievements()))
                .experiences(
                        p.getExperiences() != null
                                ? HibernateUtils.safeGetCollection(p.getExperiences()).stream()
                                        .map(DancerProfileMapper::from)
                                        .toList()
                                : Collections.emptyList())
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
