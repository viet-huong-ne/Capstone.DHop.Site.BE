package capstone.dhop.site.dto.response.dancer;

import capstone.dhop.site.model.Dancer;
import java.math.BigDecimal;
import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
public class DancerDetailResponse {
    private Long id;

    private String about;

    private String danceGroupName;

    private Integer teamSize;

    private String bankAccount;

    private String businessLicense;

    private BigDecimal price;

    private Integer yearExperience;

    public static DancerDetailResponse mappingToDto(Dancer response) {
        return DancerDetailResponse.builder()
                .id(response.getId())
                .about(response.getAbout())
                .danceGroupName(response.getDanceCrewName())
                .teamSize(response.getTeamSize())
                .bankAccount(response.getBankAccount())
                .businessLicense(response.getBusinessLicense())
                .price(response.getPrice())
                .yearExperience(response.getYearExperience())
                .build();
    }
}
