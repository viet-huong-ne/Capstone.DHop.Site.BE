package capstone.dhop.site.dto.request.booking;

import static capstone.dhop.site.exception.ErrorConstant.TRAINING_SESSION_NOT_NULL;

import capstone.dhop.site.dto.request.training.TrainingSessionRequest;
import capstone.dhop.site.exception.ErrorKey;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotEmpty;
import java.util.List;
import lombok.Builder;
import lombok.Getter;
import org.jetbrains.annotations.NotNull;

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
@Schema(description = """
        Request body để tạo booking CHOREOGRAPHER trực tiếp.
        
        **Dành cho:** USER (Customer) - Khách hàng đặt dịch vụ biên đạo trực tiếp
        
        **Mục đích:** Tạo booking với biên đạo viên cụ thể, bao gồm lịch tập, mục tiêu, và dịch vụ bổ sung.
        """)
public class ChoreographyBookingRequest {
    @Schema(example = "5", description = "ID của biên đạo")
    private Long choreographerId;

    @Schema(example = "37", description = "ID của khu vực (phường)")
    private Long areaId;

    @Schema(
            example = "Phòng tập ABC, 123 Đường XYZ",
            description = "Địa điểm tập luyện (optional - nếu không gửi sẽ dùng địa chỉ mặc định)")
    private String location;

    @Schema(
            example = "Cần học nhảy hip-hop cơ bản cho sự kiện sắp tới",
            description = "Mô tả chi tiết về yêu cầu booking")
    private String detail;

    @ErrorKey({
        @ErrorKey.Mapping(constraint = NotNull.class, error = TRAINING_SESSION_NOT_NULL),
        @ErrorKey.Mapping(constraint = NotEmpty.class, error = TRAINING_SESSION_NOT_NULL)
    })
    @NotEmpty
    @Schema(
            example =
                    "[{\"durationMinutes\": 120, \"scheduledTime\": \"2025-12-15T09:00:00\"}, {\"durationMinutes\": 120, \"scheduledTime\": \"2025-12-17T09:00:00\"}]",
            description = "Danh sách các buổi tập (bắt buộc)")
    private List<TrainingSessionRequest> trainingSessionRequests;

    @Schema(
            example = "[{\"extraServiceId\": 1, \"quantity\": 1}]",
            description = "Danh sách các dịch vụ thêm (optional)")
    private List<BookingExtraServiceRequest> bookingExtraServiceRequests;

    @Schema(
            example = "EVENT_CHOREOGRAPHY",
            description =
                    "Mục tiêu: EVENT_CHOREOGRAPHY, BASIC_ADVANCED_LEARNING, COMPETITION_TRAINING, MV_CHOREOGRAPHY (deprecated - dùng goalId)")
    private String choreographyGoal; // Deprecated - dùng goalId

    @Schema(
            example = "1",
            description =
                    "ID của mục tiêu booking (FK to booking_goal). Lấy danh sách từ GET /booking-goals/active?providerType=CHOREOGRAPHER")
    private Long goalId;

    @Schema(example = "120", description = "Thời lượng mỗi buổi tập: 60, 90, hoặc 120 phút")
    private Integer sessionDurationMinutes;

    @Schema(example = "5", description = "Số lượng học viên")
    private Integer numberOfStudents;

    @Schema(example = "20", description = "Độ tuổi trung bình của các học viên")
    private Integer averageAge;

    @Schema(
            example = "3",
            description = """
            ID trình độ học viên (lookup platform-managed). Lấy từ GET /student-levels/active.
            
            **Ưu tiên:** Nếu có studentLevelId thì currentLevel sẽ tự động lấy từ studentLevel, không cần gửi currentLevel.
            """)
    private Long studentLevelId;

    @Schema(
            example = "BEGINNER",
            description = """
            Trình độ text (chỉ dùng khi KHÔNG có studentLevelId).
            
            **Lưu ý:** Chỉ cần điền nếu KHÔNG có studentLevelId. Nếu đã có studentLevelId thì bỏ qua field này.
            
            **Các giá trị phổ biến:** BEGINNER (chưa biết gì), BASIC (cơ bản), ADVANCED (nâng cao)
            """)
    private String currentLevel;

    @Schema(example = "BOTH", description = "Giới tính: MALE, FEMALE, BOTH")
    private String studentGender;

    @Schema(
            example = "[\"https://www.youtube.com/watch?v=song1\", \"https://www.youtube.com/watch?v=song2\"]",
            description = "Danh sách các link bài hát mong muốn (optional)")
    private List<String> desiredSongLinks;

    @Schema(example = "STANDARD", description = "Loại lịch học: STANDARD, URGENT")
    private String bookingNature;

    @Schema(example = "2", description = "Số lượng học viên Nam")
    @Builder.Default
    private Integer numberOfMaleStudents = 0;

    @Schema(example = "3", description = "Số lượng học viên Nữ")
    @Builder.Default
    private Integer numberOfFemaleStudents = 0;

    @Schema(
            example = "CUSTOMER_INPUT",
            description =
                    "Loại địa điểm: CUSTOMER_INPUT (khách hàng tự cung cấp), CHOREOGRAPHER_RENT (nhờ biên đạo thuê)")
    private String locationOption;
}
