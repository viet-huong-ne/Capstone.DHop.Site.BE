package capstone.dhop.site.dto.request.dancer;

import java.math.BigDecimal;
import java.util.Set;
import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
public class DancerUpdateRequest {
    private String danceGroupName;

    private String avatar;

    private String name;

    private Integer teamSize;

    private String phone;

    private BigDecimal price;

    private Integer yearExperience;

    private String bankAccount;

    private Set<Long> danceType;

    private Set<Long> area;
}
