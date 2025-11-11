package capstone.dhop.site.dto.request.dancer;

import lombok.Builder;
import lombok.Getter;

import java.math.BigDecimal;
import java.util.Set;

@Getter
@Builder
public class DancerUpdateRequest {
    private String danceCrewName;

    private String avatar;

    private String name;

    private Integer teamSize;

    private BigDecimal price;

    private Integer yearExperience;

    private String bankAccount;

    private Set<Long> danceType;

    private Set<Long> area;

}
