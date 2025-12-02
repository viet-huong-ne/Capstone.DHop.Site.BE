package capstone.dhop.site.dto.request.dancer;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.*;

@Builder
@Data
@NoArgsConstructor
@AllArgsConstructor
@Getter
public class CrewMemberUpdateRequest {

    @Schema(example = "42", description = "ID của crew member cần cập nhật")
    private Long crewId;

    @Schema(example = "Nguyễn Văn A", description = "Tên của thành viên")
    private String dancerName;

    @Schema(example = "true", description = "Giới tính: true = Nam, false = Nữ")
    private Boolean sex;

    @Schema(
            example = "Lead dancer với 5 năm kinh nghiệm, chuyên về hip-hop",
            description = "Mô tả chi tiết về thành viên")
    private String description;

    @Schema(
            example = "DANCE_CREW_ACTIVE",
            description = "Status của thành viên (DANCE_CREW_ACTIVE, DANCE_CREW_INACTIVE, ...)")
    private String status;
}
