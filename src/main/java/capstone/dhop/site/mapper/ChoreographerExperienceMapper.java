package capstone.dhop.site.mapper;

import capstone.dhop.site.dto.response.choreographer.ChoreographerExperienceResponse;
import capstone.dhop.site.model.ChoreographerExperiences;
import org.springframework.stereotype.Component;

@Component
public class ChoreographerExperienceMapper {
    public static ChoreographerExperienceResponse from(ChoreographerExperiences entity) {
        return ChoreographerExperienceResponse.builder()
                .id(entity.getId())
                .title(entity.getTitle())
                .subject(entity.getSubject())
                .years(entity.getYears())
                .build();
    }
}
