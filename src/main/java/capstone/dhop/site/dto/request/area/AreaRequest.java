package capstone.dhop.site.dto.request.area;

import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
public class AreaRequest {
    private String city;
    private String ward;
}
