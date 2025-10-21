package capstone.dhop.site.dto.response.dancer;

import capstone.dhop.site.dto.response.DanceTypeResponse;
import capstone.dhop.site.dto.response.area.AreaResponse;
import capstone.dhop.site.model.Dancer;
import java.math.BigDecimal;
import java.util.Set;
import java.util.stream.Collectors;
import lombok.Builder;
import lombok.Getter;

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

    public static DancerDetailResponse mappingToDto(Dancer dancer) {
        return DancerDetailResponse.builder()
                .dancerId(dancer.getId())
                .about(dancer.getAbout())
                .danceGroupName(dancer.getDanceCrewName())
                .teamSize(dancer.getTeamSize())
                .bankAccount(dancer.getBankAccount())
                .businessLicense(dancer.getBusinessLicense())
                .price(dancer.getPrice())
                .yearExperience(dancer.getYearExperience())
                .area(dancer.getAreas().stream().map(AreaResponse::from).collect(Collectors.toSet()))
                .danceType(dancer.getDanceTypes().stream()
                        .map(DanceTypeResponse::from)
                        .collect(Collectors.toSet()))
                .build();
    }
}
