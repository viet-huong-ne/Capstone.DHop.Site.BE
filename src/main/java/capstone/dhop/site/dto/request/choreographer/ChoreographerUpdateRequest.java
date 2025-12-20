package capstone.dhop.site.dto.request.choreographer;

import io.swagger.v3.oas.annotations.media.Schema;
import java.math.BigDecimal;
import java.util.Set;
import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
@Schema(description = "Request body để cập nhật thông tin cá nhân biên đạo viên")
public class ChoreographerUpdateRequest {

    @Schema(example = "Biên đạo XYZ", description = "Biệt danh/biệt hiệu của biên đạo viên")
    private String nickname;

    @Schema(example = "3000000", description = "Giá dịch vụ (VND)")
    private BigDecimal price;

    @Schema(example = "Nguyễn Văn B", description = "Tên biên đạo viên")
    private String name;

    @Schema(example = "8", description = "Số năm kinh nghiệm")
    private Integer yearExperience;

    @Schema(example = "9876543210", description = "Số tài khoản ngân hàng")
    private String bankAccount;

    @Schema(example = "0912345678", description = "Số điện thoại liên hệ")
    private String phone;

    @Schema(example = "[1, 2, 3]", description = "Danh sách ID thể loại nhảy (lấy từ GET /dance-types)")
    private Set<Long> danceType;

    @Schema(example = "[10, 20, 30]", description = "Danh sách ID khu vực phục vụ (lấy từ GET /areas)")
    private Set<Long> area;

    @Schema(example = "https://example.com/avatar.jpg", description = "Link ảnh đại diện của biên đạo viên")
    private String avatar;
}
