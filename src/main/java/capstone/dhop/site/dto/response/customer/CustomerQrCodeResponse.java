package capstone.dhop.site.dto.response.customer;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Builder
@Data
@NoArgsConstructor
@AllArgsConstructor
public class CustomerQrCodeResponse {
    private Long bookingId;
    private String qrCodeData; // Base64 QR code image hoặc JSON string
    private String message;
}

