package capstone.dhop.site.dto.response.dancer;

import capstone.dhop.site.model.Dancer;
import java.math.BigDecimal;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DancerResponse {

    private Long userId;

    private Long id;

    private String userUUID;

    private String about;

    private String danceGroupName;

    private Integer teamSize;

    private String bankAccount;

    private String businessLicense;

    private BigDecimal price;

    private String status;

    private Integer yearExperience;

    private String avatar; // Avatar của dancer

    public DancerResponse(
            Long id,
            String about,
            String danceGroupName,
            BigDecimal price,
            Integer teamSize,
            Integer yearExperience,
            String bankAccount,
            String businessLicense,
            String status) {
        this.id = id;
        this.about = about;
        this.danceGroupName = danceGroupName;
        this.price = price;
        this.teamSize = teamSize;
        this.yearExperience = yearExperience;
        this.bankAccount = bankAccount;
        this.businessLicense = businessLicense;
        this.status = status;
    }

    public static DancerResponse buildDancerResponse(Dancer response) {
        return DancerResponse.builder()
                .userId(response.getUser().getId())
                .id(response.getId())
                .about(response.getAbout())
                .danceGroupName(response.getDanceCrewName())
                .teamSize(response.getTeamSize())
                .bankAccount(response.getBankAccount())
                .businessLicense(response.getBusinessLicense())
                .price(response.getPrice())
                .yearExperience(response.getYearExperience())
                .userUUID(response.getUser().getUserUUID())
                .status(response.getStatus().getStatusName())
                .avatar(response.getUser() != null ? response.getUser().getAvatar() : null)
                .build();
    }
}
