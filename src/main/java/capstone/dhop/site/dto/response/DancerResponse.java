package capstone.dhop.site.dto.response;

import capstone.dhop.site.model.*;
import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.util.HashSet;
import java.util.Set;
@Builder
@Setter
@Getter
@NoArgsConstructor
@AllArgsConstructor
public class DancerResponse {
    private String about;

    private String danceCrewName;

    private BigDecimal price;

    private Integer teamSize;

    private Integer yearExperience;

    private String status;

    private String user;

    private String bankAccount;
    public static DancerResponse convert(Dancer dancer) {
        if (dancer == null) {
            return null;
        }
        return DancerResponse.builder()
                .about(dancer.getAbout())
                .danceCrewName(dancer.getDanceCrewName())
                .yearExperience(dancer.getYearExperience())
                .teamSize(dancer.getTeamSize())
                .status(dancer.getStatus().getDescription())
                .user(dancer.getUser().getName())
                .bankAccount(dancer.getBankAccount())
                .build();
    }
}
