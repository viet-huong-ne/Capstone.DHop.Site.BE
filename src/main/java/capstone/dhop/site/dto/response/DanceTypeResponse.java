package capstone.dhop.site.dto.response;

import capstone.dhop.site.model.DanceType;
import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
public class DanceTypeResponse {
    private long id;
    private String type;
    private String description;

    public static DanceTypeResponse from(DanceType danceType) {
        return DanceTypeResponse.builder()
                .id(danceType.getId())
                .type(danceType.getType())
                .description(danceType.getDescription())
                .build();
    }
}
