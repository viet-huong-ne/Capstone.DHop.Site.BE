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
    private String statusEnumName; // Enum name như DANCE_CREW_ACTIVE, DANCE_CREW_INACTIVE, DANCE_CREW_WORK
    private Boolean sex;
    private String description;
    private Long dancerId;
}
