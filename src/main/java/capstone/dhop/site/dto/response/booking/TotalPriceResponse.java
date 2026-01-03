package capstone.dhop.site.dto.response.booking;

import capstone.dhop.site.dto.response.extra_service.ExtraServiceResponse;
import capstone.dhop.site.dto.response.training.TrainingSessionResponse;
import java.math.BigDecimal;
import java.util.Set;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Builder
@NoArgsConstructor
@AllArgsConstructor
@Data
public class TotalPriceResponse {
    @io.swagger.v3.oas.annotations.media.Schema(
            example = "9000000",
            description =
                    """
            Giá cơ bản (basePrice) - Tổng giá trước platform fee.
            Bao gồm: (giá/người/giờ × số người × số giờ) + dịch vụ thêm + phụ phí urgent (nếu có).
            """)
    private BigDecimal totalPrice;

    @io.swagger.v3.oas.annotations.media.Schema(
            example = "500000",
            description = "Giá 1 người/giờ của dancer/nhóm nhảy (VND)")
    private BigDecimal pricePerHour;

    @io.swagger.v3.oas.annotations.media.Schema(
            example = "2.0",
            description = "Số giờ thuê (tự động tính từ startTime - endTime)")
    private BigDecimal durationHours;

    @io.swagger.v3.oas.annotations.media.Schema(
            example = "9000000",
            description =
                    """
            Giá cơ bản (basePrice) - Giống totalPrice.
            Đây là giá trước khi cộng platform fee.
            """)
    private BigDecimal basePrice;

    @io.swagger.v3.oas.annotations.media.Schema(example = "1000000", description = "Tổng giá các dịch vụ thêm (VND)")
    private BigDecimal extraServicesTotal;

    @io.swagger.v3.oas.annotations.media.Schema(
            example = "1800000",
            description =
                    """
            Phí nền tảng (platform fee) = 20% của suggestedPrice (tổng tiền customer sẽ trả).
            Công thức: platformFee = suggestedPrice × 20%.
            Lưu ý: Platform fee được tính trên suggestedPrice, không phải basePrice.
            """)
    private BigDecimal platformFee;

    @io.swagger.v3.oas.annotations.media.Schema(
            example = "10800000",
            description =
                    """
            Giá gợi ý của hệ thống (suggestedPrice) = totalPrice × 1.2.
            Đây là giá customer nên dùng khi tạo booking (điền vào customerPrice).
            Công thức: suggestedPrice = totalPrice × 1.2 = totalPrice + (totalPrice × 20%).
            Khi customer trả suggestedPrice, platformFee thực tế = 20% của suggestedPrice.
            """)
    private BigDecimal suggestedPrice;

    @io.swagger.v3.oas.annotations.media.Schema(
            example = "9000000",
            description =
                    """
            Số tiền provider (dancer) nhận được = basePrice.
            Công thức: providerAmount = basePrice = suggestedPrice - platformFee.
            Lưu ý: Nếu customer trả suggestedPrice, thì:
            - platformFee = suggestedPrice × 20%
            - providerAmount = suggestedPrice - platformFee = suggestedPrice × 80%
            """)
    private BigDecimal providerAmount;

    @io.swagger.v3.oas.annotations.media.Schema(description = "Danh sách các buổi tập (cho choreography booking)")
    private Set<TrainingSessionResponse> trainingSessions;

    @io.swagger.v3.oas.annotations.media.Schema(description = "Chi tiết các dịch vụ thêm")
    private Set<ExtraServiceResponse> extraServices;
}
