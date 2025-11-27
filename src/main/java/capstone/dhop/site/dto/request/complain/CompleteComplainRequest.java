package capstone.dhop.site.dto.request.complain;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;
import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
public class CompleteComplainRequest {

    @NotNull(message = "Booking ID is required")
    @Schema(example = "1", description = "ID of the booking")
    private Long bookingId;

    @Schema(example = "Đã hoàn tiền 100% cho khách hàng", description = "Resolution note")
    private String resolutionNote;

    @Schema(example = "100", description = "Refund percentage (100, 30, 20, etc.)")
    private Integer refundPercentage;

    @Schema(example = "500000.00", description = "Refund amount")
    private BigDecimal refundAmount;
}

