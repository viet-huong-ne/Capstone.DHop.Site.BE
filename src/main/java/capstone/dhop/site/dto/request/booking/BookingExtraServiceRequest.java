package capstone.dhop.site.dto.request.booking;

import lombok.*;

@Builder
@Getter
@NoArgsConstructor
@AllArgsConstructor
public class BookingExtraServiceRequest {
    private Long extraServiceId;
    private Integer quantity = 1;
}
