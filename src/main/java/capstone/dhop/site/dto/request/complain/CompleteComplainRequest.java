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

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CompleteComplainRequest {

    @NotNull(message = "Complain ID is required")
    @Schema(example = "10", description = "ID of the complain to be completed")
    private Long complainId;

    @Schema(example = "Đã hoàn tiền 100% cho người gửi khiếu nại", description = "Resolution note")
    private String resolutionNote;

    @Schema(example = "50", description = "Refund percentage (100, 30, 20, etc.)")
    @Min(value = 0, message = "Refund percentage must be >= 0")
    @Max(value = 100, message = "Refund percentage must be <= 100")
    private Integer refundPercentage;
}
