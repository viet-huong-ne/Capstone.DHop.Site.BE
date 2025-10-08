package capstone.dhop.site.dto.response.booking;

import capstone.dhop.site.dto.response.dancer.CrewDanceGroupResponse;
import capstone.dhop.site.model.*;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.LinkedHashSet;
import java.util.Set;
import lombok.*;

@Getter
@Setter
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class BookingResponse {

    private String address;

    private Instant bookingDate;

    private String bookingStatus;

    private String detail;

    private Instant endTime;

    private Integer numberOfTeamMember;

    private Integer numberOfTrainingSessions;

    private BigDecimal price;

    private Instant startTime;

    private Area area;

    private Choreography choreography;

    private User customer;

    private Dancer dancer;

    private Status status;

    private Set<CrewDanceGroupResponse> crewDanceGroups = new LinkedHashSet<>();
}
