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
    private BigDecimal totalPrice;
    private BigDecimal pricePerHour;
    private BigDecimal durationHours;           // Thời gian tính bằng giờ (cho dancer booking)
    private BigDecimal basePrice;              // Giá cơ bản (pricePerHour * durationHours)
    private BigDecimal extraServicesTotal;      // Tổng giá extra services
    private Set<TrainingSessionResponse> trainingSessions;  // Cho choreography booking
    private Set<ExtraServiceResponse> extraServices;
}
