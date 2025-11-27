package capstone.dhop.site.dto.request.dancer;

import java.util.List;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Builder
@Data
@NoArgsConstructor
@AllArgsConstructor
public class CrewMemberDeleteRequest {
    private List<Long> crewIds;
}
