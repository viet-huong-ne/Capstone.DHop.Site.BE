package capstone.dhop.site.dto.request.booking;

import static capstone.dhop.site.exception.ErrorConstant.TRAINING_SESSION_NOT_NULL;

import capstone.dhop.site.dto.request.training.TrainingSessionRequest;
import capstone.dhop.site.exception.ErrorKey;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;
import java.util.List;
import lombok.Builder;
import lombok.Getter;

/**
 * Request DTO để tạo booking CHOREOGRAPHER trực tiếp.
 *
 * <p><b>Dành cho:</b> USER (Customer) - Khách hàng đặt dịch vụ biên đạo trực tiếp (không qua Job Post)
 *
 * <p><b>Mục đích:</b> Customer tạo booking với biên đạo viên cụ thể, bao gồm:
 * <ul>
 *   <li>Chọn biên đạo viên muốn thuê</li>
 *   <li>Đặt lịch các buổi tập cụ thể</li>
 *   <li>Chọn mục tiêu booking (goalId)</li>
 *   <li>Thêm dịch vụ bổ sung (nếu có)</li>
 * </ul>
 *
 * <p><b>Luồng:</b>
 * <ol>
 *   <li>Customer tạo booking → Status = PENDING</li>
 *   <li>Biên đạo viên nhận notification</li>
 *   <li>Biên đạo viên accept/reject</li>
 *   <li>Customer thanh toán → Status = ACTIVATED</li>
 * </ol>
 */
@Getter
@Builder
@Schema(
        description =
                """
        Request body để tạo booking CHOREOGRAPHER trực tiếp.

        **Dành cho:** USER (Customer) - Khách hàng đặt dịch vụ biên đạo trực tiếp

        **Mục đích:** Tạo booking với biên đạo viên cụ thể, bao gồm lịch tập, mục tiêu, và dịch vụ bổ sung.
        """)
public class ChoreographyBookingRequest {
    @NotNull(message = "Choreographer ID không được để trống")
    @Positive(message = "Choreographer ID phải là số dương")
    @Schema(example = "5", description = "ID của biên đạo")
    private Long choreographerId;

    @NotNull(message = "Area ID không được để trống")
    @Positive(message = "Area ID phải là số dương")
    @Schema(example = "37", description = "ID của khu vực (phường)")
    private Long areaId;

    @Size(max = 500, message = "Địa điểm không được vượt quá 500 ký tự")
    @Schema(
            example = "Phòng tập ABC, 123 Đường XYZ",
            description = "Địa điểm tập luyện (optional - nếu không gửi sẽ dùng địa chỉ mặc định)")
    private String location;

    @Size(max = 2000, message = "Mô tả chi tiết không được vượt quá 2000 ký tự")
    @Schema(
            example = "Cần học nhảy hip-hop cơ bản cho sự kiện sắp tới",
            description = "Mô tả chi tiết về yêu cầu booking")
    private String detail;

    @ErrorKey({
        @ErrorKey.Mapping(constraint = NotNull.class, error = TRAINING_SESSION_NOT_NULL),
        @ErrorKey.Mapping(constraint = NotEmpty.class, error = TRAINING_SESSION_NOT_NULL)
    })
    @NotEmpty
    @Valid
    @Schema(
            example =
                    "[{\"durationMinutes\": 120, \"scheduledTime\": \"2025-12-15 09:00:00\"}, {\"durationMinutes\": 120, \"scheduledTime\": \"2025-12-17 09:00:00\"}]",
            description = "Danh sách các buổi tập (bắt buộc)")
    private List<TrainingSessionRequest> trainingSessionRequests;

    @Valid
    @Schema(
            example = "[{\"extraServiceId\": 1, \"quantity\": 1}]",
            description = "Danh sách các dịch vụ thêm (optional)")
    private List<BookingExtraServiceRequest> bookingExtraServiceRequests;

    @NotNull(message = "Goal ID không được để trống")
    @Positive(message = "Goal ID phải là số dương")
    @Schema(
            example = "1",
            description =
                    "ID của mục tiêu booking (FK to booking_goal). Lấy danh sách từ GET /booking-goals/active?providerType=CHOREOGRAPHER")
    private Long goalId;

    @NotNull(message = "Số lượng học viên không được để trống")
    @Min(value = 1, message = "Số lượng học viên phải ít nhất là 1")
    @Max(value = 1000, message = "Số lượng học viên không được vượt quá 1000")
    @Schema(example = "5", description = "Số lượng học viên")
    private Integer numberOfStudents;

    @NotNull(message = "Độ tuổi trung bình không được để trống")
    @Min(value = 1, message = "Độ tuổi trung bình phải ít nhất là 1")
    @Max(value = 100, message = "Độ tuổi trung bình không được vượt quá 100")
    @Schema(example = "20", description = "Độ tuổi trung bình của các học viên")
    private Integer averageAge;

    @NotNull(message = "Student Level ID không được để trống")
    @Positive(message = "Student Level ID phải là số dương")
    @Schema(
            example = "3",
            description =
                    """
            ID trình độ học viên (lookup platform-managed). Lấy từ GET /student-levels/active.

            **Lưu ý:** currentLevel sẽ tự động lấy từ studentLevel.getName() khi có studentLevelId.
            FE không cần và không thể gửi currentLevel trong payload.
            """)
    private Long studentLevelId;

    @NotBlank(message = "Giới tính học viên không được để trống")
    @Pattern(regexp = "^(MALE|FEMALE|BOTH)$", message = "Giới tính phải là MALE, FEMALE hoặc BOTH")
    @Schema(example = "BOTH", description = "Giới tính: MALE, FEMALE, BOTH")
    private String studentGender;

    @Size(max = 10, message = "Số lượng link bài hát không được vượt quá 10")
    @Schema(
            example = "[\"https://www.youtube.com/watch?v=song1\", \"https://www.youtube.com/watch?v=song2\"]",
            description = "Danh sách các link bài hát mong muốn (optional)")
    private List<String> desiredSongLinks;

    @NotBlank(message = "Loại lịch học không được để trống")
    @Pattern(regexp = "^(STANDARD|URGENT)$", message = "Loại lịch học phải là STANDARD hoặc URGENT")
    @Schema(example = "STANDARD", description = "Loại lịch học: STANDARD, URGENT")
    private String bookingNature;

    @NotNull(message = "Số lượng học viên Nam không được để trống")
    @Min(value = 0, message = "Số lượng học viên Nam không được âm")
    @Max(value = 100, message = "Số lượng học viên Nam không được vượt quá 100")
    @Schema(example = "2", description = "Số lượng học viên Nam")
    @Builder.Default
    private Integer numberOfMaleStudents = 0;

    @NotNull(message = "Số lượng học viên Nữ không được để trống")
    @Min(value = 0, message = "Số lượng học viên Nữ không được âm")
    @Max(value = 100, message = "Số lượng học viên Nữ không được vượt quá 100")
    @Schema(example = "3", description = "Số lượng học viên Nữ")
    @Builder.Default
    private Integer numberOfFemaleStudents = 0;
    @Positive(message = "Giá customer muốn trả phải là số dương")
    @Max(value = 50000000, message = "Giá customer muốn trả không được vượt quá 50 triệu")
    @Schema(
            example = "5000000",
            description =
                    """
            Giá customer muốn trả (VND, optional). Có thể dùng giá gợi ý từ API POST /booking/choreographer/total-price.

            **Lưu ý:**
            - Nếu bỏ trống, hệ thống tự dùng `suggestedPrice` làm giá áp dụng.
            - Nếu nhập, hệ thống dùng giá bạn nhập để tính platformFee (20%) và số tiền provider nhận (80%).
            - Tiền CHƯA được trừ khi tạo booking, customer cần thanh toán sau qua API POST /booking/{bookingId}/pay
            """)
    private BigDecimal customerPrice;
}
