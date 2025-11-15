package capstone.dhop.site.dto.response.dancer;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;

@Builder
@Data
@NoArgsConstructor
@AllArgsConstructor
public class DancerScheduleResponse {
    private Long bookingId;
    private Instant bookingDate; // Ngày diễn
    private Instant startTime;    // Thời gian bắt đầu
    private Instant endTime;      // Thời gian kết thúc
    private String address;       // Địa điểm
    private String status;        // Trạng thái booking
    private Integer numberOfTeamMember; // Số lượng thành viên
}

