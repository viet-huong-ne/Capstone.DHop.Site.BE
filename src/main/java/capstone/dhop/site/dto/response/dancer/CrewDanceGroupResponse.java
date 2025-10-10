package capstone.dhop.site.dto.response.dancer;

import lombok.*;

@Builder
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class CrewDanceGroupResponse {
    private String dancerName;

    private String dancerStatus;
}
