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
            Tổng giá cơ bản trước platform fee.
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

    @io.swagger.v3.oas.annotations.media.Schema(example = "1000000", description = "Tổng giá các dịch vụ thêm (VND)")
    private BigDecimal extraServicesTotal;

    @io.swagger.v3.oas.annotations.media.Schema(
            example = "1800000",
            description =
                    """
            Phí nền tảng (platform fee) tính trên giá gợi ý = 20% của suggestedPrice.
            - Công thức gợi ý: platformFee = suggestedPrice × 20%.
            - Nếu customer không nhập giá khi tạo booking, giá áp dụng = suggestedPrice → platformFee này chính là phí sẽ thu.
            - Nếu customer nhập giá khác, phí thực tế sẽ được tính lại = 20% của giá khách nhập.
            """)
    private BigDecimal platformFee;

    @io.swagger.v3.oas.annotations.media.Schema(
            example = "10800000",
            description =
                    """
            Giá gợi ý của hệ thống (suggestedPrice) = totalPrice (tổng bill khách phải trả cho cấu hình hiện tại).
            Nếu customer không nhập giá khi tạo booking, hệ thống sẽ dùng suggestedPrice làm giá áp dụng để chia 20/80 (20% platform fee, 80% provider).
            """)
    private BigDecimal suggestedPrice;

    @io.swagger.v3.oas.annotations.media.Schema(
            example = "9000000",
            description =
                    """
            Số tiền provider (dancer/choreographer) nhận được dựa trên giá gợi ý.
            - Công thức gợi ý: providerAmount = suggestedPrice × 80%.
            - Nếu customer không nhập giá khi tạo booking, providerAmount thực tế = 80% của suggestedPrice.
            - Nếu customer nhập giá khác, providerAmount thực tế = 80% của giá khách nhập.
            """)
    private BigDecimal providerAmount;

    @io.swagger.v3.oas.annotations.media.Schema(description = "Danh sách các buổi tập (cho choreography booking)")
    private Set<TrainingSessionResponse> trainingSessions;

    @io.swagger.v3.oas.annotations.media.Schema(description = "Chi tiết các dịch vụ thêm")
    private Set<ExtraServiceResponse> extraServices;
}
