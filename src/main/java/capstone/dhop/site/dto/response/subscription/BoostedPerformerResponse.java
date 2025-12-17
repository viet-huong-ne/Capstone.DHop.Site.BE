package capstone.dhop.site.dto.response.subscription;

import capstone.dhop.site.model.enums.RoleEnum;
import java.math.BigDecimal;
import java.util.List;
import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
public class BoostedPerformerResponse {

    private Long userId;
    private String userUuid;
    private Long performerId; // dancerId hoặc choreographerId
    private Long danceId; // dancerId
    private Long choreographerId; // choreographerId
    private RoleEnum role;
    private String displayName;
    private String avatarUrl;
    private Integer teamSize;
    private Double averageRating;
    private List<String> performanceImages;
    private BigDecimal servicePrice;
    private String description;
    private Integer yearExperience;
}
