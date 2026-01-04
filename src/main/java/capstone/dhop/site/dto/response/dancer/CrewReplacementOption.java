package capstone.dhop.site.dto.response.dancer;

import lombok.*;

@Builder
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class CrewReplacementOption {
    /**
     * Thông tin crew có thể thay thế
     */
    private CrewDanceGroupResponse replacementCrew;

    /**
     * Lý do có thể thay thế (optional, để hiển thị cho user)
     * Ví dụ: "Available", "No schedule conflict", etc.
     */
    private String reason;

    /**
     * Có conflict lịch không
     */
    private Boolean hasScheduleConflict;

    /**
     * Có thể accept booking không
     */
    private Boolean canAcceptBooking;
}
