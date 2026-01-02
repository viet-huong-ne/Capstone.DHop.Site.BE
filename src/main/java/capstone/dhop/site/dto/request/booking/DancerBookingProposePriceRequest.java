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
            
            **Cách hoạt động:**
            - Đây là giá tổng mà customer sẽ phải trả (đã bao gồm platform fee 20%)
            - Customer sẽ nhận notification và xem giá này
            - Customer có thể:
              * Chấp nhận giá của bạn (ACCEPT_PROPOSED) → `finalPrice = proposedPrice`
              * Giữ giá cũ (KEEP_ORIGINAL) → `finalPrice = expectedPrice` hoặc `calculatedPrice`
            
            **Ví dụ:**
            - Customer muốn trả: 5,000,000 VNĐ (`expectedPrice`)
            - Bạn đề xuất: 5,500,000 VNĐ (`proposedPrice`)
            - Customer chọn ACCEPT_PROPOSED → Hệ thống trừ thêm 500,000 VNĐ từ wallet
            - Customer chọn KEEP_ORIGINAL → Không thay đổi, giữ 5,000,000 VNĐ
            
            **Lưu ý:**
            - Giá này phải > 0
            - Customer sẽ quyết định cuối cùng qua API `POST /booking/confirm-price`
            """,
            example = "5500000")
    private BigDecimal proposedPrice;
}

