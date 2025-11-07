package capstone.dhop.site.dto.request.dancer;

import java.math.BigDecimal;
import java.util.List;
import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
public class DancerUpdateRequest {
    private String danceCrewName;

    private Integer teamSize;

    private BigDecimal price;

    private Integer yearExperience;

    private String bankAccount;

    private List<Long> danceType;

    private List<Long> area;
}
