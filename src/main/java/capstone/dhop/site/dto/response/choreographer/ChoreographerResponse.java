package capstone.dhop.site.dto.response.choreographer;

import lombok.Builder;
import lombok.Getter;

import java.math.BigDecimal;

@Getter
@Builder
public class ChoreographerResponse {

    private Long id;

    private String nickname;

    private String about;

    private BigDecimal price;

    private Integer yearExperience;

    private String bankAccount;

    private String businessLicense;

    private String status;

    public ChoreographerResponse(
            Long id,
            String nickname,
            String about,
            BigDecimal price,
            Integer yearExperience,
            String bankAccount,
            String businessLicense,
            String status) {
        this.id = id;
        this.nickname = nickname;
        this.about = about;
        this.price = price;
        this.yearExperience = yearExperience;
        this.bankAccount = bankAccount;
        this.businessLicense = businessLicense;
        this.status = status;
    }
}
