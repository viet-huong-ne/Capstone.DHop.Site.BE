package capstone.dhop.site.dto.response.choreographer;

import capstone.dhop.site.model.ChoreographerExperiences;
import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
public class ChoreographerExperienceResponse {
    private Long id;
    private String title;
    private String subject;
    private String years;

    public static ChoreographerExperienceResponse from(ChoreographerExperiences entity) {
        return ChoreographerExperienceResponse.builder()
                .id(entity.getId())
                .title(entity.getTitle())
                .subject(entity.getSubject())
                .years(entity.getYears())
                .build();
    }
}
