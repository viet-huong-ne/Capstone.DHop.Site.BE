package capstone.dhop.site.dto.response.choreographer;

import capstone.dhop.site.model.Choreography;
import lombok.*;

import java.math.BigDecimal;

@Builder
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class ChoreographyResponse {
    private String about;

    private BigDecimal price;

    private Integer yearExperience;

    private String status;

    private String username;

    public static ChoreographyResponse convert(Choreography choreography) {
        if (choreography == null) {
            return null;
        }
        return ChoreographyResponse.builder()
                .about(choreography.getAbout())
                .price(choreography.getPrice())
                .yearExperience(choreography.getYearExperience())
                .status(choreography.getStatus().getDescription())
                .username(choreography.getUser().getName())
                .build();
    }
}
