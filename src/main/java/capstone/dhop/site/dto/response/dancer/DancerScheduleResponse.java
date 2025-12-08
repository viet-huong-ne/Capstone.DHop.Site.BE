package capstone.dhop.site.dto.response.dancer;

import capstone.dhop.site.dto.response.extra_service.BookingExtraServiceResponse;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.LinkedHashSet;
import java.util.Set;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Builder
@Data
@NoArgsConstructor
@AllArgsConstructor
public class DancerScheduleResponse {
    private Long bookingId;
    private Instant bookingDate; // Ngày đặt đơn (thời gian tạo booking)
    private Instant startTime; // Thời gian bắt đầu show
    private Instant endTime; // Thời gian kết thúc
    private String address; // Địa điểm
    private String statusCode; // Trạng thái booking (code)
    private String statusName; // Trạng thái booking (formatted)
    private Integer numberOfTeamMember; // Số lượng thành viên
    private BigDecimal price; // Giá booking

    @Builder.Default
    private Set<CrewDanceGroupResponse> crewMembers = new LinkedHashSet<>(); // Danh sách member

    @Builder.Default
    private Set<BookingExtraServiceResponse> extraServices = new LinkedHashSet<>(); // Extra services
}
