package capstone.dhop.site.dto.response.dancer;

import capstone.dhop.site.dto.response.DanceTypeResponse;
import capstone.dhop.site.dto.response.area.AreaResponse;
import capstone.dhop.site.mapper.AreaMapper;
import capstone.dhop.site.model.Dancer;
import lombok.Builder;
import lombok.Getter;

import java.math.BigDecimal;
import java.util.Set;
import java.util.stream.Collectors;

@Getter
@Builder
public class DancerDetailResponse {
    private Long dancerId;

    private String about;

    private String danceGroupName;

    private Integer teamSize;

    private String bankAccount;

    private String businessLicense;

    private BigDecimal price;

    private Integer yearExperience;

    private Set<AreaResponse> area;

    private Set<DanceTypeResponse> danceType;
}
