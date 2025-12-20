package capstone.dhop.site.dto.response.booking;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * DTO chứa thông tin chi tiết về conflict schedule.
 * Dùng để trả về cho FE khi có conflict, giúp FE hiển thị thông báo rõ ràng cho người dùng.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Thông tin chi tiết về conflict schedule")
public class ScheduleConflictDetail {

    @Schema(description = "ID của booking bị conflict", example = "123")
    private Long bookingId;

    @Schema(description = "Trạng thái của booking bị conflict", example = "BOOKING_ACTIVATE")
    private String bookingStatus;

    @Schema(
            description = "Thời gian bắt đầu của booking/session bị conflict (format: ISO-8601)",
            example = "2025-12-15T14:00:00+07:00")
    private String conflictStartTime;

    @Schema(
            description = "Thời gian kết thúc của booking/session bị conflict (format: ISO-8601)",
            example = "2025-12-15T16:00:00+07:00")
    private String conflictEndTime;

    @Schema(description = "Thông tin session bị conflict (nếu là CHOREOGRAPHER booking)", example = "Buổi tập số 1")
    private String sessionInfo;

    @Schema(
            description = "Thông báo conflict dễ hiểu cho người dùng",
            example = "Bạn đã có booking #123 vào 15/12/2025 14:00-16:00")
    private String conflictMessage;
}
