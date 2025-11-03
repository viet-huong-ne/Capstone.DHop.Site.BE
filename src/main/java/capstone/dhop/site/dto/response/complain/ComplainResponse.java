package capstone.dhop.site.dto.response.complain;

import lombok.Builder;
import lombok.Getter;

import java.time.Instant;

@Getter
@Builder
public class ComplainResponse {

    private String content;

    private String complainPersonName;

    private String statusName;

    private Instant complain;
}
