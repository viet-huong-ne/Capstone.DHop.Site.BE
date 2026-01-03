package capstone.dhop.site.dto.request.booking;

import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DancerBookingPriceRequest {

    @NotNull(message = "Dancer ID is required")
    @Schema(example = "1", description = "ID of the dancer")
    private Long dancerId;

    @NotNull(message = "Booking date is required")
    @Schema(description = "Ngày diễn (định dạng: yyyy-MM-dd)", example = "2025-11-20")
    @JsonFormat(pattern = "yyyy-MM-dd")
    private LocalDate bookingDate;

    @NotNull(message = "Start time is required")
    @Schema(description = "Giờ bắt đầu show (định dạng: HH:mm)", example = "14:00")
    @JsonFormat(pattern = "HH:mm")
    private LocalTime startTime;

    @NotNull(message = "End time is required")
    @Schema(description = "Giờ kết thúc show (định dạng: HH:mm)", example = "16:00")
    @JsonFormat(pattern = "HH:mm")
    private LocalTime endTime;

    @NotNull(message = "Số lượng thành viên không được để trống")
    @Positive(message = "Số lượng thành viên phải lớn hơn 0")
    @Schema(
            example = "10",
            description = "Số lượng thành viên cần thuê (dùng để tính tiền: giá/người/giờ × số người × số giờ)")
    private Integer numberOfPeople;

    @Schema(
            example = "[{\"extraServiceId\": 1, \"quantity\": 2}, {\"extraServiceId\": 3, \"quantity\": 1}]",
            description = "Danh sách các dịch vụ thêm (optional)")
    private List<BookingExtraServiceRequest> bookingExtraServiceRequests;

    @Schema(example = "STANDARD", description = "Tính chất booking: STANDARD (đặt trước >24h), URGENT")
    private String bookingNature;
}
