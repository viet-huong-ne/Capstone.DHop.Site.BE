package capstone.dhop.site.dto.response.booking;

import capstone.dhop.site.dto.response.area.AreaResponse;
import capstone.dhop.site.dto.response.dancer.CrewDanceGroupResponse;
import capstone.dhop.site.dto.response.dancer.DancerResponse;
import capstone.dhop.site.dto.response.extra_service.BookingExtraServiceResponse;
import capstone.dhop.site.dto.response.user.UserResponse;
import capstone.dhop.site.mapper.UserMapper;
import capstone.dhop.site.model.Booking;
import capstone.dhop.site.model.BookingExtraService;
import capstone.dhop.site.model.CrewDanceGroup;
import capstone.dhop.site.util.DateTimeUtils;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import lombok.*;

@Getter
@Setter
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class DancerBookingResponse {

    private Long id;

    private String address;

    private String bookingDate;

    private String bookingStatus;

    private String statusCode;

    private String statusName;

    private String detail;

    private String startTime;

    private String endTime;

    private Integer numberOfTeamMember;

    private BigDecimal price;

    private String dancerName; // Tên nhóm nhảy

    private UserResponse userResponse; // Thông tin dancer (có avatar bên trong)

    private AreaResponse area;

    private UserResponse customer;

    private DancerResponse dancer;

    private Integer rating;

    @Builder.Default
    private List<BookingFeedbackResponse> feedbacks = new ArrayList<>();

    @Builder.Default
    private Set<BookingExtraServiceResponse> bookingExtraServices = new LinkedHashSet<>();

    @Builder.Default
    private Set<CrewDanceGroupResponse> crewDanceGroups = new LinkedHashSet<>();

    private Boolean canAcceptNewBooking;

    // Alias to expose booking acceptance flag for FE
    private Boolean canAcceptBooking;

    // ===========================
    // Fields for Dancer Booking (Nhóm nhảy)
    // ===========================

    private Long eventTypeId; // ID của loại hình sự kiện (FK to event_type)
    private String eventTypeName; // Tên loại hình sự kiện (từ event_type)
    private String eventTypeDescription; // Mô tả loại hình sự kiện (từ event_type)
    private String referenceLink;
    private List<Long> danceTypeIds;
    private List<String> danceTypeNames;
    private String specificSong;
    private Integer performanceDurationMinutes;
    private String bookingNature; // Tính chất booking: STANDARD, URGENT
    private String callTime; // Formatted as string

    @Builder.Default
    private Set<String> desiredSongLinks = new LinkedHashSet<>();

    public static DancerBookingResponse fromBooking(Booking booking) {
        Set<CrewDanceGroupResponse> crewResponses = new LinkedHashSet<>();
        if (booking.getCrewDanceGroups() != null) {
            for (CrewDanceGroup crew : booking.getCrewDanceGroups()) {
                crewResponses.add(CrewDanceGroupResponse.builder()
                        .crewId(crew.getId())
                        .dancerName(crew.getDancerName())
                        .dancerStatus(
                                crew.getStatus() != null ? crew.getStatus().getDescription() : null)
                        .statusEnumName(
                                crew.getStatus() != null ? crew.getStatus().getStatusName() : null)
                        .sex(crew.isSex())
                        .description(crew.getDescription())
                        .dancerId(crew.getDancer() != null ? crew.getDancer().getId() : null)
                        .build());
            }
        }

        Set<BookingExtraServiceResponse> extraServices = new LinkedHashSet<>();
        if (booking.getBookingExtraServices() != null) {
            for (BookingExtraService extra : booking.getBookingExtraServices()) {
                extraServices.add(BookingExtraServiceResponse.builder()
                        .name(extra.getExtraService().getName())
                        .price(extra.getExtraService().getPrice())
                        .quantity(extra.getQuantity())
                        .build());
            }
        }

        AreaResponse areaResponse = booking.getArea() != null
                ? AreaResponse.builder()
                        .id(booking.getArea().getId())
                        .city(booking.getArea().getCity())
                        .ward(booking.getArea().getWard())
                        .build()
                : null;

        return DancerBookingResponse.builder()
                .id(booking.getId())
                .address(booking.getAddress())
                .bookingDate(DateTimeUtils.format(booking.getBookingDate()))
                .bookingStatus(booking.getStatus() != null ? booking.getStatus().getStatusName() : null)
                .statusCode(booking.getStatus() != null ? booking.getStatus().getStatusName() : null)
                .statusName(booking.getStatus() != null ? booking.getStatus().getDescription() : null)
                .detail(booking.getDetail())
                .startTime(DateTimeUtils.format(booking.getStartTime()))
                .endTime(DateTimeUtils.format(booking.getEndTime()))
                .numberOfTeamMember(booking.getNumberOfTeamMember())
                .price(booking.getPrice())
                .dancerName(booking.getDancer() != null ? booking.getDancer().getDanceCrewName() : null)
                .dancer(
                        booking.getDancer() != null && booking.getDancer().getUser() != null
                                ? DancerResponse.buildDancerResponse(booking.getDancer())
                                : null)
                .area(areaResponse)
                .customer(booking.getCustomer() != null ? UserMapper.buildUserResponse(booking.getCustomer()) : null)
                .bookingExtraServices(extraServices)
                .crewDanceGroups(crewResponses)
                .dancer(booking.getDancer() != null ? DancerResponse.buildDancerResponse(booking.getDancer()) : null)
                // Dancer booking fields
                .eventTypeId(
                        booking.getEventTypeRef() != null
                                ? booking.getEventTypeRef().getId()
                                : null)
                .eventTypeName(
                        booking.getEventTypeRef() != null
                                ? booking.getEventTypeRef().getName()
                                : null)
                .eventTypeDescription(
                        booking.getEventTypeRef() != null
                                ? booking.getEventTypeRef().getDescription()
                                : null)
                .referenceLink(booking.getReferenceLink())
                .danceTypeIds(
                        booking.getDanceTypes() != null
                                        && !booking.getDanceTypes().isEmpty()
                                ? booking.getDanceTypes().stream()
                                        .map(capstone.dhop.site.model.DanceType::getId)
                                        .toList()
                                : null)
                .danceTypeNames(
                        booking.getDanceTypes() != null
                                        && !booking.getDanceTypes().isEmpty()
                                ? booking.getDanceTypes().stream()
                                        .map(capstone.dhop.site.model.DanceType::getType)
                                        .toList()
                                : null)
                .specificSong(booking.getSpecificSong())
                .performanceDurationMinutes(booking.getPerformanceDurationMinutes())
                .bookingNature(booking.getBookingNature())
                .callTime(booking.getCallTime() != null ? DateTimeUtils.format(booking.getCallTime()) : null)
                // Desired song links
                .desiredSongLinks(
                        booking.getBookingDesiredSongLinks() != null
                                ? booking.getBookingDesiredSongLinks().stream()
                                        .map(capstone.dhop.site.model.BookingDesiredSongLink::getSongLink)
                                        .collect(java.util.stream.Collectors.toCollection(LinkedHashSet::new))
                                : new LinkedHashSet<>())
                .build();
    }
}
