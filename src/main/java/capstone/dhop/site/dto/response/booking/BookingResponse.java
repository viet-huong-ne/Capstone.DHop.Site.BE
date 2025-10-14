package capstone.dhop.site.dto.response.booking;

import capstone.dhop.site.dto.response.area.AreaResponse;
import capstone.dhop.site.dto.response.choreographer.ChoreographyResponse;
import capstone.dhop.site.dto.response.dancer.CrewDanceGroupResponse;
import capstone.dhop.site.dto.response.dancer.DancerResponse;
import capstone.dhop.site.dto.response.user.UserResponse;
import capstone.dhop.site.model.Booking;
import capstone.dhop.site.model.CrewDanceGroup;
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

    private AreaResponse area;

    private ChoreographyResponse choreography;

    private UserResponse customer;

    private DancerResponse dancer;

    private String statusName;

    @Builder.Default
    private Set<CrewDanceGroupResponse> crewDanceGroups = new LinkedHashSet<>();

    public static BookingResponse convert(final Booking booking) {
        Set<CrewDanceGroupResponse> crewResponses = new LinkedHashSet<>();
        if (booking.getCrewDanceGroups() != null) {
            for (CrewDanceGroup crew : booking.getCrewDanceGroups()) {
                crewResponses.add(CrewDanceGroupResponse.builder()
                        .dancerName(crew.getDancerName())
                        .dancerStatus(crew.getDancerStatus())
                        .build());
            }
        }
        BookingResponse response = BookingResponse.builder()
                .address(booking.getAddress())
                .bookingDate(booking.getBookingDate())
                .bookingStatus(booking.getBookingStatus())
                .detail(booking.getDetail())
                .startTime(booking.getStartTime())
                .endTime(booking.getEndTime())
                .numberOfTeamMember(booking.getNumberOfTeamMember())
                .numberOfTrainingSessions(booking.getNumberOfTrainingSessions())
                .area(new AreaResponse(
                        booking.getArea().getCity(), booking.getArea().getWard()))
                .choreography(
                        booking.getChoreography() != null
                                ? ChoreographyResponse.convert(booking.getChoreography())
                                : null)
                .dancer(booking.getDancer() != null ? DancerResponse.buildDancerResponse(booking.getDancer()) : null)
                .statusName(booking.getStatus().getDescription())
                .crewDanceGroups(crewResponses)
                .build();

        return response;
    }
}
