package capstone.dhop.site.dto.response.choreographer;

import capstone.dhop.site.model.Choreography;
import java.math.BigDecimal;
import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
public class ChoreographerDetailResponse {

    private Long choreographyId;

    private String about;

    private BigDecimal price;

    private Integer yearExperience;

    private String nickname;

    private String bankAccount;

    private String businessLicense;

    public static ChoreographerDetailResponse mappingToDto(Choreography request) {
        return ChoreographerDetailResponse.builder()
                .choreographyId(request.getId())
                .about(request.getAbout())
                .price(request.getPrice())
                .yearExperience(request.getYearExperience())
                .nickname(request.getNickName())
                .bankAccount(request.getBankAccount())
                .businessLicense(request.getBusinessLicense())
                .build();
    }
}
