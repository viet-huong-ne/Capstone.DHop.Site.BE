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
    @Schema(
            example = "2",
            description =
                    """
            ID của dancer/nhóm nhảy muốn thuê (bắt buộc).
            Lấy từ danh sách dancers hoặc từ trang chi tiết dancer.
            """)
    private Long dancerId;

    @NotNull(message = "Booking date is required")
    @Schema(
            description =
                    """
            Ngày diễn ra sự kiện/show (định dạng: yyyy-MM-dd).
            Phải là ngày trong tương lai.
            """,
            example = "2025-12-15")
    @JsonFormat(pattern = "yyyy-MM-dd")
    private LocalDate bookingDate;

    @NotNull(message = "Start time is required")
    @Schema(
            description =
                    """
            Giờ bắt đầu show (định dạng: HH:mm).
            Phải sớm hơn endTime.
            """,
            example = "14:00")
    @JsonFormat(pattern = "HH:mm")
    private LocalTime startTime;

    @NotNull(message = "End time is required")
    @Schema(
            description =
                    """
            Giờ kết thúc show (định dạng: HH:mm).
            Phải muộn hơn startTime.
            Hệ thống sẽ tự động tính số giờ thuê từ startTime và endTime.
            """,
            example = "16:00")
    @JsonFormat(pattern = "HH:mm")
    private LocalTime endTime;

    @NotNull(message = "Số lượng thành viên không được để trống")
    @Positive(message = "Số lượng thành viên phải lớn hơn 0")
    @Schema(
            example = "5",
            description =
                    """
            Số lượng thành viên cần thuê (bắt buộc, phải > 0).
            
            **Công thức tính giá:**
            - bookingTotal = (giá/người/giờ × số người × số giờ)
            - Ví dụ: 500,000 VNĐ/người/giờ × 5 người × 2 giờ = 5,000,000 VNĐ
            
            **Lưu ý:** Field này phải giống với field `numberOfPeople` khi tạo booking.
            """)
    private Integer numberOfPeople;

    @Schema(
            example = "[{\"extraServiceId\": 1, \"quantity\": 2}, {\"extraServiceId\": 3, \"quantity\": 1}]",
            description =
                    """
            Danh sách các dịch vụ thêm (optional).
            
            **Lưu ý:** 
            - Nếu có dịch vụ thêm, phải giống với field `bookingExtraServiceRequests` khi tạo booking.
            - Mỗi item gồm: `extraServiceId` (ID dịch vụ) và `quantity` (số lượng).
            """)
    private List<BookingExtraServiceRequest> bookingExtraServiceRequests;

    @Schema(
            example = "STANDARD",
            description =
                    """
            Tính chất booking (optional): "STANDARD" hoặc "URGENT".
            
            **STANDARD:**
            - Đặt trước ít nhất 1 tuần (7 ngày)
            - Không có phụ phí
            
            **URGENT:**
            - Đặt trước 16-48 tiếng
            - Có phụ phí 50% của basePrice
            
            **Lưu ý:** Field này phải giống với field `bookingNature` khi tạo booking.
            """)
    private String bookingNature;
}
