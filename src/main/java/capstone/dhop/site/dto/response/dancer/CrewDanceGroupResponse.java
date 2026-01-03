package capstone.dhop.site.dto.response.dancer;

import lombok.*;

@Builder
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class CrewDanceGroupResponse {
    private Long crewId;
    private String dancerName;
    private Boolean sex;
    private String description;
    private Long dancerId;
    
    // ❌ DEPRECATED: Legacy fields (giữ lại cho backward compatibility)
    private String dancerStatus;
    private String statusEnumName;
    
    // ✅ NEW: Activation Status (Field 1)
    private String activationStatus; // "ACTIVATED" hoặc "DEACTIVATED"
    private String activationStatusDisplay; // "Đã kích hoạt" hoặc "Chưa kích hoạt"
    private Boolean isActivated; // true/false
    
    // ✅ NEW: Work Status (Field 2)
    private String workStatus; // "AVAILABLE", "BUSY", "FULL"
    private String workStatusDisplay; // "Đang rảnh", "Đang bận", "Đầy tải"
    private String workStatusColor; // "green", "yellow", "red"
    private String workStatusIcon; // "🟢", "🟡", "🔴"
    
    // ✅ Thông tin booking để quản lý nhóm nhảy
    private Integer activeBookingCount; // Số booking đang active (0-3)
    private Boolean canAcceptNewBooking; // Có thể nhận thêm booking không (= isActivated && workStatus != FULL)
    @Builder.Default
    private Integer maxActiveBookings = 3; // Giới hạn tối đa booking
}
