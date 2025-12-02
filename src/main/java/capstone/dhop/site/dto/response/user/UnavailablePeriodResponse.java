package capstone.dhop.site.dto.response.user;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.time.LocalDate;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UnavailablePeriodResponse {
    private Long id;
    private String type; // "LONG_TERM" hoặc "SHORT_TERM"
    private LocalDate startDate;
    private LocalDate endDate;
    private String reason;
    private String status; // "ACTIVE", "CANCELLED", "COMPLETED"
    private LocalDate reactivationAvailableDate;
    private Boolean canReactivate; // Có thể kích hoạt lại không
    private String message;
}

