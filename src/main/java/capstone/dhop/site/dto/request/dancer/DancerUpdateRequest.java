package capstone.dhop.site.dto.request.dancer;

import io.swagger.v3.oas.annotations.media.Schema;
import java.math.BigDecimal;
import java.util.Set;
import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
@Schema(description = "Request body để cập nhật thông tin cá nhân nhóm nhảy")
public class DancerUpdateRequest {

    @Schema(example = "Nhóm nhảy ABC", description = "Tên nhóm nhảy")
    private String danceGroupName;

    @Schema(example = "https://example.com/avatar.jpg", description = "Link ảnh đại diện của nhóm nhảy")
    private String avatar;

    @Schema(example = "Nguyễn Văn A", description = "Tên người đại diện nhóm nhảy")
    private String name;

    @Schema(example = "5", description = "Số lượng thành viên trong nhóm")
    private Integer teamSize;

    @Schema(example = "0901234567", description = "Số điện thoại liên hệ")
    private String phone;

    @Schema(example = "5000000", description = "Giá dịch vụ (VND)")
    private BigDecimal price;

    @Schema(example = "5", description = "Số năm kinh nghiệm")
    private Integer yearExperience;

    @Schema(example = "1234567890", description = "Số tài khoản ngân hàng")
    private String bankAccount;

    @Schema(example = "[1, 2, 3]", description = "Danh sách ID thể loại nhảy (lấy từ GET /dance-types)")
    private Set<Long> danceType;

    @Schema(example = "[10, 20, 30]", description = "Danh sách ID khu vực phục vụ (lấy từ GET /areas)")
    private Set<Long> area;
}
