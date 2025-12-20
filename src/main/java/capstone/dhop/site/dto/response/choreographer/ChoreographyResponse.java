package capstone.dhop.site.dto.response.choreographer;

import capstone.dhop.site.model.Choreography;
import java.math.BigDecimal;
import lombok.*;

@Builder
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class ChoreographyResponse {

    private Long userId;

    private Long choreographyId;

    private String userUUID;

    private String about;

    private BigDecimal price;

    private Integer yearExperience;

    private String status;

    private String username;

    private String avatarUrl;

    public static ChoreographyResponse mappingToDto(Choreography choreography) {
        if (choreography == null) {
            return null;
        }
        return ChoreographyResponse.builder()
                .userId(choreography.getUser().getId())
                .choreographyId(choreography.getId())
                .about(choreography.getAbout())
                .price(choreography.getPrice())
                .yearExperience(choreography.getYearExperience())
                .status(choreography.getStatus().getDescription())
                .username(choreography.getUser().getName())
                .userUUID(choreography.getUser().getUserUUID())
                .avatarUrl(choreography.getUser().getAvatar())
                .build();
    }
}
