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
import io.swagger.v3.oas.annotations.media.Schema;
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

    @Schema(description = "Ngày đặt đơn (thời gian tạo booking)", example = "2025-01-15T10:30:00Z")
    private String bookingDate;

    @Schema(
            description =
                    """
            Ngày diễn ra sự kiện/show (định dạng: yyyy-MM-dd).

            **Lưu ý:**
            - Lấy từ `bookingDate` trong request (DANCER booking)
            - Hoặc từ `eventDate` nếu booking được tạo từ job post
            - Field này khác với `bookingDate` (ngày đặt đơn)
            """,
            example = "2025-12-15")
    private String performanceDate; // Ngày diễn ra sự kiện/show

    @Schema(description = "Trạng thái booking", example = "BOOKING_PENDING")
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
    // Goal (dùng chung cho cả DANCER và CHOREOGRAPHER)
    // ===========================

    private Long goalId; // ID của mục tiêu booking (FK to booking_goal)
    private String goalName; // Tên mục tiêu (từ booking_goal)
    private String goalDescription; // Mô tả mục tiêu (từ booking_goal)

    // ===========================
    // Fields for Dancer Booking (Nhóm nhảy)
    // ===========================
    private String referenceLink;
    private List<Long> danceTypeIds;
    private List<String> danceTypeNames;
    private String specificSong;
    private Integer performanceDurationMinutes;
    private String bookingNature; // Tính chất booking: STANDARD, URGENT
    private String callTime; // Formatted as string

    @Builder.Default
    private Set<String> desiredSongLinks = new LinkedHashSet<>();

    // NEW: Danh sách act items và tổng thời lượng buổi diễn
    @Builder.Default
    @Schema(description = "Danh sách các tiết mục (acts) trong buổi diễn")
    private List<ActItemResponse> actItems = new ArrayList<>();

    @Schema(
            example = "15",
            description =
                    "Tổng thời lượng toàn bộ buổi diễn (phút), được tính bằng tổng durationMinutes của tất cả actItems")
    private Integer totalActDurationMinutes;

    /**
     * Convert Booking to DancerBookingResponse với option includeDetails
     * @param booking Booking entity
     * @param includeDetails true = load đầy đủ performances/profiles (cho detail view), false = không load (cho list view)
     */
    public static DancerBookingResponse fromBooking(Booking booking, boolean includeDetails) {
        Set<CrewDanceGroupResponse> crewResponses = new LinkedHashSet<>();
        // ✅ Sử dụng BookingCrewAssignment thay vì direct relationship
        if (booking.getCrewAssignments() != null
                && !booking.getCrewAssignments().isEmpty()) {
            for (capstone.dhop.site.model.BookingCrewAssignment assignment : booking.getCrewAssignments()) {
                CrewDanceGroup crew = assignment.getCrew();
                if (crew != null) {
                    crewResponses.add(CrewDanceGroupResponse.builder()
                            .crewId(crew.getId())
                            .dancerName(crew.getDancerName())
                            .dancerStatus(
                                    crew.getStatus() != null ? crew.getStatus().getDescription() : null)
                            .statusEnumName(
                                    crew.getStatus() != null ? crew.getStatus().getStatusName() : null)
                            .sex(crew.isSex())
                            .description(crew.getDescription())
                            .dancerId(
                                    crew.getDancer() != null ? crew.getDancer().getId() : null)
                            .build());
                }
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

        // Chọn method build dancer response dựa trên includeDetails
        DancerResponse dancerResponse = null;
        if (booking.getDancer() != null && booking.getDancer().getUser() != null) {
            dancerResponse = includeDetails
                    ? DancerResponse.buildDancerResponse(booking.getDancer()) // Full details
                    : DancerResponse.buildDancerResponseForListView(booking.getDancer()); // List view
        }

        var builder = DancerBookingResponse.builder()
                .id(booking.getId())
                .address(booking.getAddress())
                .bookingDate(DateTimeUtils.format(booking.getBookingDate()))
                .performanceDate(
                        booking.getPerformanceDate() != null
                                ? booking.getPerformanceDate().toString()
                                : null)
                .bookingStatus(booking.getStatus() != null ? booking.getStatus().getStatusName() : null)
                .statusCode(booking.getStatus() != null ? booking.getStatus().getStatusName() : null)
                .statusName(booking.getStatus() != null ? booking.getStatus().getDescription() : null)
                .detail(booking.getDetail())
                .startTime(DateTimeUtils.format(booking.getStartTime()))
                .endTime(DateTimeUtils.format(booking.getEndTime()))
                .numberOfTeamMember(booking.getNumberOfTeamMember())
                .price(booking.getPrice())
                .dancerName(booking.getDancer() != null ? booking.getDancer().getDanceCrewName() : null)
                .dancer(dancerResponse)
                .area(areaResponse)
                .customer(booking.getCustomer() != null ? UserMapper.buildUserResponse(booking.getCustomer()) : null)
                .bookingExtraServices(extraServices)
                .crewDanceGroups(crewResponses)
                // Goal (dùng chung cho cả DANCER và CHOREOGRAPHER)
                .goalId(booking.getGoal() != null ? booking.getGoal().getId() : null)
                .goalName(booking.getGoal() != null ? booking.getGoal().getName() : null)
                .goalDescription(booking.getGoal() != null ? booking.getGoal().getDescription() : null)
                // Dancer booking fields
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
                                : new LinkedHashSet<>());

        // Map act items nếu có
        if (booking.getActItems() != null && !booking.getActItems().isEmpty()) {
            List<ActItemResponse> actItemResponses = booking.getActItems().stream()
                    .sorted(java.util.Comparator.comparingInt(capstone.dhop.site.model.BookingActItem::getOrderIndex))
                    .map(act -> ActItemResponse.builder()
                            .id(act.getId())
                            .songName(act.getSongName())
                            .danceTypeId(
                                    act.getDanceType() != null
                                            ? act.getDanceType().getId()
                                            : null)
                            .danceTypeName(
                                    act.getDanceType() != null
                                            ? act.getDanceType().getType()
                                            : null)
                            .durationMinutes(act.getDurationMinutes())
                            .description(act.getDescription())
                            .referenceLink(act.getReferenceLink())
                            .orderIndex(act.getOrderIndex())
                            .build())
                    .toList();
            builder.actItems(actItemResponses);

            int totalDuration = booking.getActItems().stream()
                    .filter(a -> a.getDurationMinutes() != null)
                    .mapToInt(capstone.dhop.site.model.BookingActItem::getDurationMinutes)
                    .sum();
            builder.totalActDurationMinutes(totalDuration);
        }

        return builder.build();
    }

    /**
     * Convert Booking to DancerBookingResponse với đầy đủ details (backward compatibility)
     * Sử dụng method này cho detail view
     */
    public static DancerBookingResponse fromBooking(Booking booking) {
        return fromBooking(booking, true); // Default include details
    }
}
