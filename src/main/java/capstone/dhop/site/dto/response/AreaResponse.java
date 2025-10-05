package capstone.dhop.site.dto.response;

import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
public class AreaResponse {

    private String city;

    private String ward;
}
