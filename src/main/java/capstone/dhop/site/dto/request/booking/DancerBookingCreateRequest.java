package capstone.dhop.site.dto.request.booking;

import capstone.dhop.site.model.CrewDanceGroup;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Builder;
import lombok.Getter;

import java.time.Instant;
import java.time.LocalDateTime;
import java.util.List;

@Getter
@Builder
public class DancerBookingCreateRequest {

    @Schema(example = "Truyền id dancer")
    private Long dancerId;

    @Schema(example = "Truyền id phường vào")
    private Long areaId;

    @Schema(example = "Điạ điểm để mà show nhảy diễn ra")
    private String location;

    @Schema(example = "Điền thông tin thêm của khách hàng vào đây")
    private String detail;

    @Schema(example = "Truyền id của thành viên nhóm nhảy từ cái list vào")
    private List<CrewDanceGroup> crewId;

    @Schema(example = "Truyền số người cần thuê của nhóm nhảy vào")
    private Integer numberOfPeople;

    @Schema(
            description = "Thời gian bắt đầu show (theo chuẩn UTC)",
            example = "2025-11-20T14:00:00Z"
    )
    private Instant startTime;

    @Schema(
            description = "Thời gian kết thúc show (theo chuẩn UTC)",
            example = "2025-11-20T16:00:00Z"
    )
    private Instant endTime;

    @Schema(example = "Truyền các thông tin về gói dịch vụ thêm vào đây")
    private List<BookingExtraServiceRequest> bookingExtraServiceRequests;


}
