package capstone.dhop.site.dto.request.dancer;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Builder
@Data
@NoArgsConstructor
@AllArgsConstructor
public class CrewMemberCreateRequest {

    @Schema(example = "Cần crew name")
    private String dancerName;

    @Schema(example = "Cần giới tính, 1 là Nam, 0 là Nữ")
    private boolean sex;

    @Schema(example = "Cần chi tiết mô tả về thành viên")
    private String description;

}
