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
            Lựa chọn giá cuối cùng cho booking.
            
            **Các lựa chọn:**
            
            1. **ACCEPT_PROPOSED** (Chấp nhận giá của provider):
               - Sử dụng `proposedPrice` làm giá cuối cùng
               - Yêu cầu: Booking phải có `proposedPrice` (provider đã đề xuất)
               - Hệ thống sẽ:
                 * So sánh `proposedPrice` với giá ban đầu
                 * Trừ thêm tiền nếu `proposedPrice > price` ban đầu
                 * Hoàn lại tiền nếu `proposedPrice < price` ban đầu
                 * Cập nhật `finalPrice = proposedPrice`
            
            2. **KEEP_ORIGINAL** (Giữ giá cũ):
               - Sử dụng `expectedPrice` (nếu có) hoặc `calculatedPrice` làm giá cuối cùng
               - Hệ thống sẽ:
                 * So sánh giá cũ với giá ban đầu
                 * Trừ thêm/hoàn lại tiền nếu cần
                 * Cập nhật `finalPrice = expectedPrice` hoặc `calculatedPrice`
            
            **Ví dụ:**
            - Giá ban đầu: 5,000,000 VNĐ (đã trừ từ wallet)
            - Provider đề xuất: 5,500,000 VNĐ
            - Chọn `ACCEPT_PROPOSED`: Trừ thêm 500,000 VNĐ, `finalPrice = 5,500,000 VNĐ`
            - Chọn `KEEP_ORIGINAL`: Không thay đổi, `finalPrice = 5,000,000 VNĐ`
            
            **Lưu ý:**
            - Sau khi xác nhận, booking vẫn ở trạng thái PENDING
            - Provider vẫn cần accept và assign crew để booking chuyển sang ACTIVATE
            """,
            example = "ACCEPT_PROPOSED",
            allowableValues = {"ACCEPT_PROPOSED", "KEEP_ORIGINAL"})
    private String priceChoice;
}

