package capstone.dhop.site.dto.response.dancer;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DancerResponse {

    private Long id;

    private String about;

    private String danceGroupName;

    private Integer teamSize;

    private String bankAccount;

    private String businessLicense;

    private BigDecimal price;

    private String status;

    private Integer yearExperience;

    public DancerResponse(
            long id,
            String about,
            String danceGroupName,
            BigDecimal price,
            int teamSize,
            int yearExperience,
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
}
