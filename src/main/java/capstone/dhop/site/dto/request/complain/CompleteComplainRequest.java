package capstone.dhop.site.dto.request.complain;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import jakarta.validation.constraints.AssertTrue;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CompleteComplainRequest {

    @NotNull(message = "Complain ID is required")
    @Schema(example = "10", description = "ID of the complain to be completed")
    private Long complainId;

    @Schema(example = "Đã hoàn tiền cho các bên liên quan", description = "Resolution note")
    private String resolutionNote;

    @Schema(example = "10", description = "Phần trăm hoàn tiền cho nền tảng (platform fee)")
    @Min(value = 0, message = "Platform refund percentage must be >= 0")
    @Max(value = 100, message = "Platform refund percentage must be <= 100")
    private Integer platformRefundPercentage; // Phần 1: Tiền của nền tảng

    @Schema(example = "20", description = "Phần trăm hoàn tiền cho nhóm nhảy/biên đạo")
    @Min(value = 0, message = "Provider refund percentage must be >= 0")
    @Max(value = 100, message = "Provider refund percentage must be <= 100")
    private Integer providerRefundPercentage; // Phần 2: Tiền của provider

    @Schema(example = "70", description = "Phần trăm hoàn tiền cho khách hàng")
    @Min(value = 0, message = "Customer refund percentage must be >= 0")
    @Max(value = 100, message = "Customer refund percentage must be <= 100")
    private Integer customerRefundPercentage; // Phần 3: Tiền của khách hàng

    // Validation: Tổng 3 phần phải = 100%
    @AssertTrue(message = "Total refund percentage must equal 100%")
    public boolean isValidRefundDistribution() {
        int platform = platformRefundPercentage != null ? platformRefundPercentage : 0;
        int provider = providerRefundPercentage != null ? providerRefundPercentage : 0;
        int customer = customerRefundPercentage != null ? customerRefundPercentage : 0;
        return (platform + provider + customer) == 100;
    }
}
