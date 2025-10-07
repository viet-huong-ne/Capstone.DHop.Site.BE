package capstone.dhop.site.dto.request;

import lombok.Builder;
import lombok.Getter;

import java.math.BigDecimal;
import java.util.List;

@Getter
@Builder
public class ChoreographerRegisterRequest {

    private String nickname;

    private String phone;

    private List<Long> areaId;

    private String avatar;

    private String about;

    private List<Long> danceType;

    private BigDecimal price;

    private String businessLicense;

    private String bankAccount;

    private Integer yearExperience;
}
