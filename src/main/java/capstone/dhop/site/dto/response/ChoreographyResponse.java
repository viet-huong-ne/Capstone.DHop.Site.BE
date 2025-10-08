package capstone.dhop.site.dto.response;

import capstone.dhop.site.model.Choreography;
import capstone.dhop.site.model.Status;
import capstone.dhop.site.model.User;
import jakarta.persistence.Column;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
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


