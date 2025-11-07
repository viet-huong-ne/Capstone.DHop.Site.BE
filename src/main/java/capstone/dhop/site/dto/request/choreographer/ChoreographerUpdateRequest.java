package capstone.dhop.site.dto.request.choreographer;

import java.math.BigDecimal;
import java.util.List;
import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
public class ChoreographerUpdateRequest {

    private String nickname;

    private BigDecimal price;

    private Integer yearExperience;

    private String bankAccount;

    private List<Long> danceType;

    private List<Long> area;

    private String avatar;
}
