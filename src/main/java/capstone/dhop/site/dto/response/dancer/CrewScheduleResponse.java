package capstone.dhop.site.dto.response.dancer;

import java.util.List;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Response DTO cho API xem lịch của một crew member
 */
@Builder
@Data
@NoArgsConstructor
@AllArgsConstructor
public class CrewScheduleResponse {
    private Long crewId;
    private String crewName;

    // ✅ Thông tin status
    private String activationStatus; // "DANCE_CREW_ACTIVATED" hoặc "DANCE_CREW_DEACTIVATED"
    private String activationStatusDisplay; // "Đã kích hoạt" hoặc "Chưa kích hoạt"
    private Boolean isActivated;

    private String workStatus; // "DANCE_CREW_AVAILABLE", "DANCE_CREW_BUSY", "DANCE_CREW_FULL"
    private String workStatusDisplay; // "Đang rảnh", "Đang bận", "Đầy tải"

    // ✅ Thông tin booking
    private Integer activeBookingCount; // Số booking đang active (0-3)
    private Integer maxActiveBookings; // Giới hạn tối đa (3)
    private Boolean canAcceptNewBooking; // Có thể nhận thêm booking không

    // ✅ Lịch trình trong khoảng thời gian
    private String startTime; // Thời gian bắt đầu khoảng thời gian query - format: dd-MM-yyyy HH:mm
    private String endTime; // Thời gian kết thúc khoảng thời gian query - format: dd-MM-yyyy HH:mm
    private List<CrewBookingScheduleItem> bookings; // Danh sách booking trong khoảng thời gian

    // ✅ Thông tin availability
    private Boolean hasScheduleConflict; // Có trùng lịch trong khoảng thời gian query không
    private String availabilityMessage; // Message về availability

    /**
     * Chi tiết booking trong lịch của crew
     */
    @Builder
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class CrewBookingScheduleItem {
        private Long bookingId;
        private String bookingDate; // Ngày đặt đơn - format: dd-MM-yyyy HH:mm
        private String startTime; // Thời gian bắt đầu show - format: dd-MM-yyyy HH:mm
        private String endTime; // Thời gian kết thúc show - format: dd-MM-yyyy HH:mm
        private String address; // Địa điểm
        private String statusCode; // Trạng thái booking
        private String statusName; // Tên trạng thái booking
        private String customerName; // Tên khách hàng
        private Integer numberOfTeamMember; // Số lượng thành viên
    }
}
