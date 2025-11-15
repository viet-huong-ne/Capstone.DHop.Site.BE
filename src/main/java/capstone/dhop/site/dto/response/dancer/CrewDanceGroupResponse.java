package capstone.dhop.site.dto.response.dancer;

import lombok.*;

@Builder
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class CrewDanceGroupResponse {
    private Long crewId;
    private String dancerName;
    private String dancerStatus;
    private Boolean sex;
    private String description;
    private Long dancerId;
}
