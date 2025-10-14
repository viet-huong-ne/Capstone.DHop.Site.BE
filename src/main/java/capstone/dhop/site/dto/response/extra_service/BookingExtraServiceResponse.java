package capstone.dhop.site.dto.response.extra_service;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class BookingExtraServiceResponse {
    private String name;
    private BigDecimal price;
    private Integer quantity;
    private BigDecimal totalPrice;
    public void calculateTotalPrice() {
        if (price != null && quantity != null)
            this.totalPrice = price.multiply(BigDecimal.valueOf(quantity));
        else
            this.totalPrice = BigDecimal.ZERO;
    }
}
