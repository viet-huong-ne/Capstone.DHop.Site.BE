package capstone.dhop.site.dto.response.booking;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.*;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(
        description = """
                Response sau khi chấp nhận ứng viên từ Job Post.
                
                ⚠️ LƯU Ý QUAN TRỌNG:
                - Tiền đã được HOLD ngay khi accept (không cần thanh toán thêm)
                - booking.isPaid = true (khác với booking trực tiếp)
                - Customer không cần gọi API /pay riêng
                - Provider chỉ cần kích hoạt để bắt đầu công việc
                """)
public class AcceptApplicationResponse {

    @Schema(
            description = """
                    Thông báo kết quả cho người dùng.
                    
                    Example: "Đã chọn ứng viên. Hệ thống đã giữ tiền, chờ provider kích hoạt."
                    
                    FE có thể hiển thị message này hoặc tự tạo message dựa trên booking.isPaid
                    """,
            example = "Đã chọn ứng viên. Hệ thống đã giữ tiền, chờ provider kích hoạt.")
    private String message;

    @Schema(
            description = """
                    Thông tin booking vừa được tạo từ Job Post.
                    
                    📊 PRICING FIELDS QUAN TRỌNG:
                    - booking.price: Tổng tiền customer đã trả (100%)
                    - booking.platformFee: Phí nền tảng (20% của price)
                    - booking.basePrice: Tiền provider sẽ nhận (80% của price)
                    - booking.suggestedPrice: Giá gợi ý = effectivePrice
                    - booking.customerPrice: Giá customer đã chọn = effectivePrice
                    
                    💳 PAYMENT STATUS:
                    - booking.isPaid: LUÔN = true (tiền đã hold ngay)
                    - booking.paidAt: Thời điểm accept application
                    
                    📍 STATUS:
                    - booking.status: LUÔN = "BOOKING_PENDING" (chờ provider activate)
                    
                    🧮 CÔNG THỨC TÍNH GIÁ:
                    effectivePrice = useProposedPrice ? proposedPrice : expectedPrice
                    price = effectivePrice (100%)
                    platformFee = price × 20%
                    basePrice = price - platformFee = price × 80%
                    """)
    private BookingResponse booking;

    @Schema(
            description = """
                    URL thanh toán (DEPRECATED - không dùng cho job post flow).
                    
                    ⚠️ Field này luôn NULL vì tiền đã được hold tự động.
                    Customer KHÔNG CẦN redirect đến payment gateway.
                    
                    Chỉ dùng paymentUrl cho booking trực tiếp (không qua job post).
                    """,
            example = "null",
            deprecated = true)
    private String paymentUrl;
}
