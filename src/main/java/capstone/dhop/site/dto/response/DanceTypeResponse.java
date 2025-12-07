package capstone.dhop.site.dto.response;

import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
public class DanceTypeResponse {
    private long id;
    private String type;
    private String description;
    private String status;
    private String statusDescription;
}
