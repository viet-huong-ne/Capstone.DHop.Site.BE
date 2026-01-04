package capstone.dhop.site.mapper;

import capstone.dhop.site.dto.response.choreographer.ChoreographerProfileResponse;
import capstone.dhop.site.model.ChoreographerProfile;
import capstone.dhop.site.util.HibernateUtils;
import java.util.Collections;
import org.springframework.stereotype.Component;

@Component
public class ChoreographerProfileMapper {
    public static ChoreographerProfileResponse build(ChoreographerProfile p) {
        if (p == null) {
            return null;
        }

        return ChoreographerProfileResponse.builder()
                .profileId(p.getId())
                .videos(HibernateUtils.safeGetSet(p.getVideos()))
                .images(HibernateUtils.safeGetSet(p.getImages()))
                .achievements(HibernateUtils.safeGetSet(p.getAchievements()))
                .experiences(
                        p.getExperiences() != null
                                ? HibernateUtils.safeGetCollection(p.getExperiences()).stream()
                                        .map(ChoreographerExperienceMapper::from)
                                        .toList()
                                : Collections.emptyList())
                .build();
    }
}
