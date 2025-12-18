package capstone.dhop.site.dto.response.booking;

import capstone.dhop.site.dto.response.area.AreaResponse;
import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalTime;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class JobPostResponse {
    private Long id;
    private String title;
    private String description;
    private String providerType;
    private BigDecimal expectedPrice;

    private LocalDate eventDate;
    private LocalTime startTime;
    private LocalTime endTime;

    private Integer numberOfSessions;
    private Integer sessionDurationMinutes;

    private AreaResponse area;
    private String locationText;

    private String status;
    private Instant expiresAt;

    private Long postedByUserId;
    private String postedByName;
}

