package capstone.dhop.site.dto.request.dancer;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Builder
@Data
@NoArgsConstructor
@AllArgsConstructor
public class CrewMemberDeleteRequest {
    private List<Long> crewIds;
}