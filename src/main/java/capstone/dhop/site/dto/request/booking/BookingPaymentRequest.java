package capstone.dhop.site.dto.request.booking;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.NoArgsConstructor;

/**
 * Request DTO để thanh toán booking.
 *
 * <p><b>Dành cho:</b> USER (Customer) - Khách hàng thanh toán booking
 *
 * <p><b>Lưu ý:</b> BookingId được truyền qua path parameter, không cần trong request body.
 * Request body có thể để trống hoặc không gửi.
 */
@NoArgsConstructor
@Schema(description = "Request để thanh toán booking (bookingId được truyền qua path parameter, body có thể để trống)")
public class BookingPaymentRequest {
    // BookingId được truyền qua path parameter @PathVariable, không cần trong body
}
