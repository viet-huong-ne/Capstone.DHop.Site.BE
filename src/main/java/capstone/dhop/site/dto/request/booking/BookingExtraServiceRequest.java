package capstone.dhop.site.dto.request.booking;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.*;

@Builder
@Getter
@NoArgsConstructor
@AllArgsConstructor
public class BookingExtraServiceRequest {
    
    @NotNull(message = "Extra Service ID không được để trống")
    @Positive(message = "Extra Service ID phải là số dương")
    @Schema(example = "1", description = "ID của dịch vụ thêm")
    private Long extraServiceId;

    @NotNull(message = "Số lượng dịch vụ không được để trống")
    @Positive(message = "Số lượng dịch vụ phải lớn hơn 0")
    @Schema(example = "2", description = "Số lượng dịch vụ (phải > 0)")
    private Integer quantity = 1;
}
