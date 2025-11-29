package capstone.dhop.site.dto.request.complain;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import lombok.*;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CompleteComplainRequest {
    @Schema(example = "Đã hoàn tiền 100% cho người gửi khiếu nại", description = "Resolution note")
    private String resolutionNote;

    @Schema(example = "50", description = "Refund percentage (100, 30, 20, etc.)")
    @Min(value = 0, message = "Refund percentage must be >= 0")
    @Max(value = 100, message = "Refund percentage must be <= 100")
    private Integer refundPercentage;
}
