package capstone.dhop.site.model.nosql;

import java.time.Instant;
import lombok.*;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Document(collection = "otp")
public class OTP {

    @Id
    private String id;

    private String email;

    private String otpCode;

    private Instant expiredAt;

    private boolean used;
}
