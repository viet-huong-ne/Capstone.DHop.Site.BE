package capstone.dhop.site.dto.request.choreographer;

import lombok.Builder;
import lombok.Getter;

import java.math.BigDecimal;
import java.util.Set;

@Getter
@Builder
public class ChoreographerUpdateRequest {

    private String nickname;

    private BigDecimal price;

    private String name;

    private Integer yearExperience;

    private String bankAccount;

    private String phone;

    private Set<Long> danceType;

    private Set<Long> area;

    private String avatar;
}
