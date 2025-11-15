package capstone.dhop.site.dto.request.dancer;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.*;

@Builder
@Data
@NoArgsConstructor
@AllArgsConstructor
@Getter
public class CrewMemberUpdateRequest {

    @Schema(example = "Cần crewId")
    private Long crewId;

    @Schema(example = "Cần crew name")
    private String dancerName;

    @Schema(example = "Cần giới tính, 1 là Nam, 0 là Nữ")
    private Boolean sex;

    @Schema(example = "Cần chi tiết mô tả về thành viên")
    private String description;

    @Schema(example = "Cần status của thành viên")
    private String status;
}
