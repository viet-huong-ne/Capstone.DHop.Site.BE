package capstone.dhop.site.dto.request.booking;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Request DTO để customer xác nhận giá cuối cùng cho booking.
 *
 * <p><b>Dành cho:</b> USER (Customer) - Khách hàng chọn giá cuối cùng
 *
 * <p><b>Mục đích:</b> Customer xem proposedPrice của provider và chọn giữ giá cũ hoặc chấp nhận giá mới.
 */
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Request để customer xác nhận giá cuối cùng cho booking")
public class CustomerBookingConfirmPriceRequest {

    @NotNull(message = "Booking ID không được để trống")
    @Schema(example = "123", description = "ID của booking")
    private Long bookingId;

    @NotNull(message = "Lựa chọn giá không được để trống")
    @Pattern(
            regexp = "^(ACCEPT_PROPOSED|KEEP_ORIGINAL)$",
            message = "Lựa chọn giá chỉ được là ACCEPT_PROPOSED hoặc KEEP_ORIGINAL")
    @Schema(
            description =
                    """
            Lựa chọn giá cuối cùng.
            
            - **ACCEPT_PROPOSED**: Chấp nhận giá của provider (proposedPrice)
            - **KEEP_ORIGINAL**: Giữ giá cũ (expectedPrice hoặc calculatedPrice)
            """,
            example = "ACCEPT_PROPOSED",
            allowableValues = {"ACCEPT_PROPOSED", "KEEP_ORIGINAL"})
    private String priceChoice;
}

