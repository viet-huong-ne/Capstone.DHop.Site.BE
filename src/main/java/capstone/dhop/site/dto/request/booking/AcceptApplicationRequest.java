package capstone.dhop.site.dto.request.booking;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.*;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(
        description = "Request body để chấp nhận ứng viên. " +
                "Body này là optional - có thể bỏ qua hoặc gửi null để backward compatible. " +
                "Áp dụng cho cả DANCER và CHOREOGRAPHER job posts.")
public class AcceptApplicationRequest {

    @Schema(
            description = """
                    Lựa chọn giá cho booking:
                    
                    - **true**: Sử dụng giá đề xuất của biên đạo/choreographer (proposedPrice).
                      Nếu biên đạo không đề xuất giá (proposedPrice = null), sẽ fallback về giá gốc (expectedPrice).
                    
                    - **false**: Giữ nguyên giá gốc của job post (expectedPrice), bỏ qua giá đề xuất nếu có.
                    
                    - **null** hoặc không truyền: Mặc định giữ nguyên giá gốc (backward compatible).
                    
                    **Ví dụ:**
                    - Job post: 800k, Biên đạo đề xuất: 900k
                      - useProposedPrice = false → Booking giá 800k
                      - useProposedPrice = true → Booking giá 900k
                    """,
            example = "false",
            nullable = true)
    private Boolean useProposedPrice;
}

