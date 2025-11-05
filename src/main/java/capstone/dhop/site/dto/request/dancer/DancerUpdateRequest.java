package capstone.dhop.site.dto.request.dancer;

import lombok.Builder;
import lombok.Getter;

import java.math.BigDecimal;
import java.util.List;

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
