package capstone.dhop.site.dto.response.booking;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.*;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Response sau khi chấp nhận ứng viên")
public class AcceptApplicationResponse {

    @Schema(description = "Thông báo", example = "Đã chọn ứng viên. Vui lòng thanh toán để xác nhận booking.")
    private String message;

    @Schema(description = "Thông tin booking được tạo")
    private BookingResponse booking;

    @Schema(description = "URL thanh toán (nếu có)")
    private String paymentUrl;
}

