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

@Getter
@Builder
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
}
