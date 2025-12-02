package capstone.dhop.site.dto.request.dancer;

import io.swagger.v3.oas.annotations.media.Schema;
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
    @Schema(example = "[42, 43, 44]", description = "Danh sách ID của các crew member cần xóa")
    private List<Long> crewIds;
}
