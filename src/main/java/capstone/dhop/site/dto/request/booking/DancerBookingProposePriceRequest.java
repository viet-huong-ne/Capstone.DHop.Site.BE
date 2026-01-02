package capstone.dhop.site.dto.request.booking;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Request DTO để provider đề xuất giá cho booking.
 *
 * <p><b>Dành cho:</b> PROVIDER (Dancer) - Nhóm nhảy đề xuất giá cho booking
 *
 * <p><b>Mục đích:</b> Provider xem booking với calculatedPrice và expectedPrice, sau đó đề xuất giá của mình.
 */
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Request để provider đề xuất giá cho booking")
public class DancerBookingProposePriceRequest {

    @NotNull(message = "Booking ID không được để trống")
    @Schema(example = "123", description = "ID của booking")
    private Long bookingId;

    @NotNull(message = "Giá đề xuất không được để trống")
    @DecimalMin(value = "0", message = "Giá đề xuất phải lớn hơn hoặc bằng 0")
    @Schema(
            description =
                    """
            Giá đề xuất của provider (VND, bắt buộc).
            
            **Lưu ý:**
            - Đây là giá tổng mà customer sẽ phải trả (đã bao gồm platform fee)
            - Customer sẽ xem giá này và có thể chấp nhận hoặc giữ giá cũ
            - Giá này sẽ được dùng làm finalPrice nếu customer chọn ACCEPT_PROPOSED
            """,
            example = "5500000")
    private BigDecimal proposedPrice;
}

