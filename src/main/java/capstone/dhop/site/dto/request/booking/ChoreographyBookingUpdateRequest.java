package capstone.dhop.site.dto.request.booking;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;
import lombok.Builder;
import lombok.Getter;

/**
 * Request DTO để update booking CHOREOGRAPHER.
 *
 * <p><b>Dành cho:</b> USER (Customer) - Khách hàng cập nhật booking
 *
 * <p><b>Mục đích:</b> Customer có thể cập nhật thông tin học viên và địa chỉ của booking trước khi thanh toán.
 */
@Getter
@Builder
@Schema(
        description =
                """
        Request body để cập nhật booking CHOREOGRAPHER.

        **Dành cho:** USER (Customer) - Khách hàng cập nhật booking

        **Lưu ý:**
        - Chỉ có thể update khi booking ở trạng thái PENDING và chưa thanh toán
        - Tất cả các field đều optional (chỉ update những field được gửi)
        - Chỉ cho phép update thông tin học viên, địa chỉ, mô tả và giá
        - Khi update giá, hệ thống sẽ tính lại suggestedPrice, platformFee và providerAmount
        - Choreographer sẽ nhận notification "Booking đã được cập nhật"
        """)
public class ChoreographyBookingUpdateRequest {

    @Size(max = 500, message = "Địa điểm không được vượt quá 500 ký tự")
    @Schema(example = "Phòng tập ABC, 123 Đường XYZ", description = "Địa điểm tập luyện")
    private String location;

    @Size(max = 2000, message = "Mô tả chi tiết không được vượt quá 2000 ký tự")
    @Schema(
            example = "Cần choreographer dạy nhảy cho nhóm học viên trình độ trung cấp, tập luyện 2 buổi/tuần",
            description = "Mô tả chi tiết về yêu cầu booking")
    private String detail;

    @Positive(message = "Số lượng học viên phải lớn hơn 0")
    @Schema(example = "5", description = "Số lượng học viên")
    private Integer numberOfStudents;

    @Schema(example = "2", description = "Số lượng học viên Nam")
    private Integer numberOfMaleStudents;

    @Schema(example = "3", description = "Số lượng học viên Nữ")
    private Integer numberOfFemaleStudents;

    @Positive(message = "Độ tuổi trung bình phải lớn hơn 0")
    @Schema(example = "20", description = "Độ tuổi trung bình của các học viên")
    private Integer averageAge;

    @Positive(message = "Student Level ID phải là số dương")
    @Schema(
            example = "3",
            description =
                    """
            ID trình độ học viên (lookup platform-managed). Lấy từ GET /student-levels/active.

            **Lưu ý:** Chỉ cần truyền ID, không cần truyền toàn bộ nội dung của student level.
            """)
    private Long studentLevelId;

    @Schema(example = "BOTH", description = "Giới tính: MALE, FEMALE, BOTH")
    private String studentGender;

    @DecimalMin(value = "0", message = "Giá phải lớn hơn hoặc bằng 0")
    @Schema(
            description =
                    """
            Giá customer muốn trả (VND, optional).

            **Lưu ý:**
            - Nếu không gửi, giữ nguyên giá cũ
            - Nếu gửi, sẽ cập nhật giá mới
            - Hệ thống sẽ tính lại suggestedPrice dựa trên thông tin hiện tại
            - Hệ thống sẽ tính lại platformFee và providerAmount dựa trên customerPrice mới
            """,
            example = "5000000")
    private BigDecimal customerPrice;
}

