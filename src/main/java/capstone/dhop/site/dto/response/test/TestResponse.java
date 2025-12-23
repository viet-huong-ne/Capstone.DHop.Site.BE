package capstone.dhop.site.dto.response.test;

import capstone.dhop.site.dto.response.booking.BookingResponse;
import capstone.dhop.site.dto.response.booking.TotalPriceResponse;
import capstone.dhop.site.dto.response.training.TrainingSessionResponse;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TestResponse {
    private String message;
    private BookingResponse booking;
    private TrainingSessionResponse session;
    private Integer count;
    private java.util.List<Long> affectedIds;
    private TotalPriceResponse totalPrice;
}
