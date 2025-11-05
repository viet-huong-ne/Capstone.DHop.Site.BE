package capstone.dhop.site.dto.response.complain;

import java.time.Instant;
import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
public class ComplainResponse {

    private String content;

    private String complainPersonName;

    private String statusName;

    private Instant complain;
}
