package capstone.dhop.site.dto.request.booking;

import capstone.dhop.site.model.CrewDanceGroup;
import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
public class DancerBookingCreateRequest {

    @Schema(example = "Truyền id dancer")
    private Long dancerId;

    @Schema(example = "Truyền id phường vào")
    private Long areaId;

    @Schema(example = "Địa điểm để mà show nhảy diễn ra")
    private String location;

    @Schema(example = "Điền thông tin thêm của khách hàng vào đây")
    private String detail;

    @Schema(example = "Truyền id của thành viên nhóm nhảy từ cái list vào")
    private List<CrewDanceGroup> crewId;

    @Schema(example = "Truyền số người cần thuê của nhóm nhảy vào")
    private Integer numberOfPeople;

    @NotNull(message = "Ngày diễn không được để trống")
    @Schema(description = "Ngày diễn (định dạng: yyyy-MM-dd)", example = "2025-11-20")
    @JsonFormat(pattern = "yyyy-MM-dd")
    private LocalDate bookingDate;

    @NotNull(message = "Giờ bắt đầu không được để trống")
    @Schema(description = "Giờ bắt đầu show (định dạng: HH:mm)", example = "14:00")
    @JsonFormat(pattern = "HH:mm")
    private LocalTime startTime;

    @NotNull(message = "Giờ kết thúc không được để trống")
    @Schema(description = "Giờ kết thúc show (định dạng: HH:mm)", example = "16:00")
    @JsonFormat(pattern = "HH:mm")
    private LocalTime endTime;

    @Schema(example = "Truyền các thông tin về gói dịch vụ thêm vào đây")
    private List<BookingExtraServiceRequest> bookingExtraServiceRequests;
}
