package capstone.dhop.site.dto.request.danceType;

import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
public class DanceTypeRequest {
    private String type;

    private String description;
}
