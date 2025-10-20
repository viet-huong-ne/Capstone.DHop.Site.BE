package capstone.dhop.site.dto.response.booking;

import capstone.dhop.site.dto.response.extra_service.ExtraServiceResponse;
import capstone.dhop.site.dto.response.training.TrainingSessionResponse;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.Set;

@Builder
@NoArgsConstructor
@AllArgsConstructor
@Data
public class TotalPriceResponse {
    private BigDecimal totalPrice;
    private BigDecimal pricePerHour;
    private Set<TrainingSessionResponse> trainingSessions;
    private Set<ExtraServiceResponse> extraServices;
}
