package capstone.dhop.site.dto.request.user;

import io.swagger.v3.oas.annotations.media.Schema;
import java.io.Serializable;
import java.util.List;
import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
@Schema(description = "Request body để cập nhật profile công khai (bio, performances, achievements, experiences)")
public class UserUpdateProfile implements Serializable {

    @Schema(
            example = "Nhóm nhảy chuyên nghiệp với 10 năm kinh nghiệm, đã tham gia nhiều sự kiện lớn",
            description = "Tiểu sử/giới thiệu về nhóm nhảy hoặc biên đạo viên")
    private String bio;

    @Schema(description = "Thông tin các buổi biểu diễn (optional)")
    private UserPerformanceUpdate performances;

    @Schema(
            example = "[\"Giải nhất cuộc thi nhảy quốc gia 2023\", \"Top 10 nhóm nhảy xuất sắc nhất năm 2024\"]",
            description = "Danh sách thành tích/giải thưởng (optional)")
    private List<String> achievements;

    @Schema(description = "Danh sách kinh nghiệm làm việc (optional)")
    private List<UserExperienceUpdate> experiences;
}
