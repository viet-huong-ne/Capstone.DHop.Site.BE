package capstone.dhop.site.dto.response;

import capstone.dhop.site.model.*;
import lombok.*;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.LinkedHashSet;
import java.util.Set;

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
