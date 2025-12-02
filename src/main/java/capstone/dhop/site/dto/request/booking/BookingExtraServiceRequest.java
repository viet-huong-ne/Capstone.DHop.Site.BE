package capstone.dhop.site.dto.request.booking;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.*;

@Builder
@Getter
@NoArgsConstructor
@AllArgsConstructor
public class BookingExtraServiceRequest {
    @Schema(example = "1", description = "ID của dịch vụ thêm")
    private Long extraServiceId;
    
    @Schema(example = "2", description = "Số lượng dịch vụ (mặc định: 1)")
    private Integer quantity = 1;
}
