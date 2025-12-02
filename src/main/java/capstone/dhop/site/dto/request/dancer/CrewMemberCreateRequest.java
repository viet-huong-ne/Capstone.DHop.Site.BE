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

    @Schema(example = "Nguyễn Văn A", description = "Tên của thành viên")
    private String dancerName;

    @Schema(example = "true", description = "Giới tính: true = Nam, false = Nữ")
    private boolean sex;

    @Schema(
            example = "Lead dancer với 5 năm kinh nghiệm, chuyên về hip-hop",
            description = "Mô tả chi tiết về thành viên")
    private String description;
}
