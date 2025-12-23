package capstone.dhop.site.dto.response.crew;

import java.util.List;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CrewAvailabilityResponse {
    private Long dancerId;
    private String dancerName;
    private Integer totalCrewMembers; // Tổng số crew members
    private Integer availableCrewMembers; // Số crew members available
    private Boolean canAcceptBooking; // Có thể nhận booking không
    private String message; // Message cho user
    private List<CrewMemberAvailability> crewDetails; // Chi tiết từng crew member

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class CrewMemberAvailability {
        private Long crewId;
        private String crewName;
        private Boolean isAvailable; // Có available không
        private Integer currentActiveBookings; // Số booking đang active (x/3)
        private Boolean hasScheduleConflict; // Có trùng lịch không
        private String unavailableReason; // Lý do không available
    }
}

