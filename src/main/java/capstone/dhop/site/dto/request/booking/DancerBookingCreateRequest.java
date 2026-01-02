package capstone.dhop.site.dto.request.booking;

import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.Valid;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import lombok.Builder;
import lombok.Getter;

/**
 * Request DTO để tạo booking DANCER trực tiếp.
 *
 * <p><b>Dành cho:</b> USER (Customer) - Khách hàng đặt dịch vụ nhóm nhảy trực tiếp (không qua Job Post)
 *
 * <p><b>Mục đích:</b> Customer tạo booking với nhóm nhảy cụ thể, bao gồm:
 * <ul>
 *   <li>Chọn nhóm nhảy muốn thuê</li>
 *   <li>Đặt ngày giờ biểu diễn cụ thể</li>
 *   <li>Chọn mục tiêu booking (goalId)</li>
 *   <li>Chọn thể loại nhảy và bài hát</li>
 *   <li>Thêm dịch vụ bổ sung (nếu có)</li>
 * </ul>
 *
 * <p><b>Luồng:</b>
 * <ol>
 *   <li>Customer tạo booking → Status = PENDING</li>
 *   <li>Nhóm nhảy nhận notification</li>
 *   <li>Nhóm nhảy accept/reject</li>
 *   <li>Customer thanh toán → Status = ACTIVATED</li>
 * </ol>
 */
@Getter
@Builder
@Schema(
        description =
                """
        Request body để tạo booking DANCER trực tiếp.

        **Dành cho:** USER (Customer) - Khách hàng đặt dịch vụ nhóm nhảy trực tiếp

        **Mục đích:** Tạo booking với nhóm nhảy cụ thể, bao gồm ngày giờ biểu diễn, mục tiêu, và dịch vụ bổ sung.
        """)
public class DancerBookingCreateRequest {

    @NotNull(message = "Dancer ID không được để trống")
    @Positive(message = "Dancer ID phải là số dương")
    @Schema(example = "16", description = "ID của dancer/nhóm nhảy")
    private Long dancerId;

    @NotNull(message = "Area ID không được để trống")
    @Positive(message = "Area ID phải là số dương")
    @Schema(example = "37", description = "ID của khu vực (phường)")
    private Long areaId;

    @Size(max = 500, message = "Địa điểm không được vượt quá 500 ký tự")
    @Schema(example = "Sân khấu trung tâm thành phố Hồ Chí Minh", description = "Địa điểm cụ thể nơi show nhảy diễn ra")
    private String location;

    @Size(max = 2000, message = "Mô tả chi tiết không được vượt quá 2000 ký tự")
    @Schema(
            example = "Cần nhóm nhảy cho sự kiện khai trương cửa hàng thời trang, yêu cầu biểu diễn 2 tiếng",
            description = "Mô tả chi tiết về yêu cầu booking")
    private String detail;

    //    @Schema(
    //            example = "[42, 43, 44]",
    //            description =
    //                    "Danh sách ID của các thành viên nhóm nhảy muốn chọn (optional - nếu không gửi, hệ thống sẽ tự
    // động chọn)")
    //    private List<@Positive(message = "Crew ID phải là số dương") Long> crewId;

    @NotNull(message = "Số lượng thành viên không được để trống")
    @Positive(message = "Số lượng thành viên phải lớn hơn 0")
    @Schema(example = "3", description = "Số lượng thành viên cần thuê (phải > 0)")
    private Integer numberOfPeople;

    @NotNull(message = "Ngày diễn không được để trống")
    @Schema(
            description =
                    """
            Ngày diễn ra sự kiện/show (định dạng: yyyy-MM-dd).

            **Lưu ý:**
            - Field này sẽ được lưu vào `performanceDate` trong booking
            - Phải là ngày trong tương lai
            - Kết hợp với `startTime` và `endTime` để tạo thời gian diễn cụ thể
            """,
            example = "2025-12-15")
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

    @Valid
    @Schema(
            example = "[{\"extraServiceId\": 1, \"quantity\": 2}, {\"extraServiceId\": 3, \"quantity\": 1}]",
            description = "Danh sách các dịch vụ thêm (optional)")
    private List<BookingExtraServiceRequest> bookingExtraServiceRequests;

    @Positive(message = "Event Type ID phải là số dương")
    @Schema(
            example = "1",
            description =
                    """
            ID mục tiêu booking (bắt buộc, lấy từ GET /booking-goals/active?providerType=DANCER).

            **Lưu ý:** Chỉ cần truyền ID, không cần truyền toàn bộ nội dung của goal.
            """)
    private Long goalId;

    @Schema(
            example = "[1, 2, 3]",
            description = "Danh sách ID thể loại nhảy (lookup platform-managed). Lấy từ GET /dance-types")
    private List<@Positive(message = "Dance Type ID phải là số dương") Long> danceTypeIds;

    @Positive(message = "Thời lượng diễn phải là số dương (phút)")
    @Schema(example = "30", description = "Thời lượng diễn tính bằng phút (ví dụ: 30)")
    private Integer performanceDurationMinutes;

    @Pattern(regexp = "^(STANDARD|URGENT)$", message = "Tính chất booking chỉ được là STANDARD hoặc URGENT")
    @Schema(example = "STANDARD", description = "Tính chất booking: STANDARD (đặt trước >24h), URGENT")
    private String bookingNature;

    @Schema(
            description = "Giờ có mặt (Call Time) trước giờ diễn (định dạng: yyyy-MM-ddTHH:mm:ss)",
            example = "2025-12-15T13:00:00")
    @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss")
    private java.time.LocalDateTime callTime;

    // ===========================
    // Price negotiation field
    // ===========================
    @DecimalMin(value = "0", message = "Giá mong muốn phải lớn hơn hoặc bằng 0")
    @Schema(
            description =
                    """
            Giá mong muốn của khách hàng (VND, optional).
            
            **Cách hoạt động:**
            1. Nếu bạn KHÔNG gửi field này:
               - Hệ thống sẽ tự động tính giá sàn (`calculatedPrice`) dựa trên:
                 * Giá của dancer (pricePerPersonPerHour)
                 * Số lượng người (numberOfPeople)
                 * Thời lượng (durationHours)
                 * Dịch vụ thêm (extra services)
                 * Phụ phí URGENT (nếu có)
               - Tiền sẽ được trừ từ wallet với giá sàn này
            
            2. Nếu bạn GỬI field này:
               - Đây là giá bạn muốn trả (có thể khác với giá sàn)
               - Tiền sẽ được trừ từ wallet với giá này
               - Provider sẽ xem cả `calculatedPrice` (giá sàn) và `expectedPrice` (giá bạn muốn)
               - Provider có thể đề xuất giá khác qua API `POST /booking/dancers/propose-price`
            
            **Ví dụ:**
            - Giá sàn tự động: 4,800,000 VNĐ
            - Bạn muốn trả: 5,000,000 VNĐ → Gửi `expectedPrice: 5000000`
            - Provider có thể đề xuất: 5,500,000 VNĐ
            - Bạn có thể chấp nhận hoặc giữ giá 5,000,000 VNĐ
            """,
            example = "5000000")
    private BigDecimal expectedPrice;

    // ===========================
    // NEW: Kịch bản các tiết mục (acts) cho buổi diễn
    // ===========================
    @Valid
    @NotNull(message = "Danh sách actItems không được để trống")
    @Size(min = 1, message = "Phải có ít nhất 1 act trong buổi diễn")
    @Schema(
            description =
                    """
            Danh sách các tiết mục (acts) trong buổi diễn.

            - Thay thế cho các field rời rạc: danceTypeIds
            - Mỗi item mô tả 1 bài hát/tiết mục với: songName, danceTypeId, durationMinutes, description, referenceLink, orderIndex
            """)
    private List<ActItemRequest> actItems;
}
