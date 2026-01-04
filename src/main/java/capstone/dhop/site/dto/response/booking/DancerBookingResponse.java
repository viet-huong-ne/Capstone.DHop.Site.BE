package capstone.dhop.site.dto.response.booking;

import capstone.dhop.site.dto.response.area.AreaResponse;
import capstone.dhop.site.dto.response.dancer.CrewDanceGroupResponse;
import capstone.dhop.site.dto.response.dancer.DancerResponse;
import capstone.dhop.site.dto.response.extra_service.BookingExtraServiceResponse;
import capstone.dhop.site.dto.response.user.UserResponse;
import capstone.dhop.site.mapper.CrewDanceGroupMapper;
import capstone.dhop.site.mapper.UserMapper;
import capstone.dhop.site.model.Booking;
import capstone.dhop.site.model.BookingExtraService;
import capstone.dhop.site.service.interfaces.CrewAvailabilityService;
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
    private List<Long> danceTypeIds;
    private List<String> danceTypeNames;
    private Integer performanceDurationMinutes;
    private String bookingNature; // Tính chất booking: STANDARD, URGENT
    private String callTime; // Formatted as string

    // NEW: Danh sách act items và tổng thời lượng buổi diễn
    @Builder.Default
    @Schema(description = "Danh sách các tiết mục (acts) trong buổi diễn")
    private List<ActItemResponse> actItems = new ArrayList<>();

    @Schema(
            example = "15",
            description =
                    "Tổng thời lượng toàn bộ buổi diễn (phút), được tính bằng tổng durationMinutes của tất cả actItems")
    private Integer totalActDurationMinutes;

    // ===========================
    // Pricing fields for Dancer Booking
    // ===========================
    @Schema(
            example = "500000",
            description = "Giá thuê 1 người/1 giờ (VNĐ). Lấy từ dancer.price (pricePerPersonPerHour)")
    private BigDecimal pricePerPersonPerHour;

    @Schema(example = "2.5", description = "Thời lượng thuê (giờ), được tính từ startTime và endTime")
    private BigDecimal durationHours;

    @Schema(example = "500000", description = "Phí nền tảng (20% của basePrice)")
    private BigDecimal platformFee;

    @Schema(example = "9500000", description = "Số tiền provider (dancer) nhận được sau khi trừ platform fee")
    private BigDecimal providerAmount;

    @Schema(
            example = "10000000",
            description =
                    "Giá cơ bản trước khi cộng platform fee (pricePerPersonPerHour × numberOfPeople × durationHours)")
    private BigDecimal basePrice;

    // ===========================
    // Payment fields
    // ===========================
    @Schema(example = "5000000", description = "Giá gợi ý của hệ thống (tự động tính)")
    private BigDecimal suggestedPrice;

    @Schema(example = "5500000", description = "Giá customer muốn trả (bắt buộc)")
    private BigDecimal customerPrice;

    @Schema(example = "false", description = "Đã thanh toán hay chưa")
    private Boolean isPaid;

    @Schema(example = "2025-12-15T10:30:00Z", description = "Thời gian thanh toán (nếu đã thanh toán)")
    private String paidAt;

    /**
     * Convert Booking to DancerBookingResponse với option includeDetails và CrewAvailabilityService
     * @param booking Booking entity
     * @param includeDetails true = load đầy đủ performances/profiles (cho detail view), false = không load (cho list view)
     * @param crewAvailabilityService Service để count active bookings (có thể null)
     */
    public static DancerBookingResponse fromBooking(
            Booking booking, boolean includeDetails, CrewAvailabilityService crewAvailabilityService) {
        Set<CrewDanceGroupResponse> crewResponses = new LinkedHashSet<>();
        // ✅ Sử dụng BookingCrewAssignment thay vì direct relationship
        if (booking.getCrewAssignments() != null
                && !booking.getCrewAssignments().isEmpty()) {
            for (capstone.dhop.site.model.BookingCrewAssignment assignment : booking.getCrewAssignments()) {
                capstone.dhop.site.model.CrewDanceGroup crew = assignment.getCrew();
                if (crew != null) {
                    // ✅ Sử dụng CrewDanceGroupMapper để build đầy đủ thông tin
                    CrewDanceGroupResponse crewResponse =
                            CrewDanceGroupMapper.buildResponse(crew, crewAvailabilityService);
                    if (crewResponse != null) {
                        crewResponses.add(crewResponse);
                    }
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
                                ? DateTimeUtils.format(booking.getPerformanceDate())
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
                .performanceDurationMinutes(booking.getPerformanceDurationMinutes())
                .bookingNature(booking.getBookingNature())
                .callTime(booking.getCallTime() != null ? DateTimeUtils.format(booking.getCallTime()) : null);

        // Tính toán các field pricing cho DANCER booking
        if (booking.getDancer() != null && booking.getStartTime() != null && booking.getEndTime() != null) {
            // pricePerPersonPerHour từ dancer.price
            BigDecimal pricePerPersonPerHour =
                    booking.getDancer().getPrice() != null ? booking.getDancer().getPrice() : BigDecimal.ZERO;
            builder.pricePerPersonPerHour(pricePerPersonPerHour);

            // Tính durationHours từ startTime và endTime
            long durationMinutes = java.time.Duration.between(booking.getStartTime(), booking.getEndTime())
                    .toMinutes();
            BigDecimal durationHours = BigDecimal.valueOf(durationMinutes)
                    .divide(BigDecimal.valueOf(60), 2, java.math.RoundingMode.HALF_UP);
            builder.durationHours(durationHours);

            // basePrice, platformFee, providerAmount từ booking entity
            // Lưu ý: basePrice = customerPrice - platformFee (tiền provider nhận)
            //        platformFee = 20% của customerPrice
            //        providerAmount = basePrice (không cần trừ platformFee)
            builder.basePrice(booking.getBasePrice());
            builder.platformFee(booking.getPlatformFee());
            // providerAmount = basePrice (vì basePrice đã = customerPrice - platformFee)
            builder.providerAmount(booking.getBasePrice());

            // Payment fields
            builder.suggestedPrice(booking.getSuggestedPrice());
            builder.customerPrice(booking.getCustomerPrice());
            builder.isPaid(booking.getIsPaid());
            builder.paidAt(booking.getPaidAt() != null ? DateTimeUtils.format(booking.getPaidAt()) : null);
        }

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
     * Convert Booking to DancerBookingResponse với option includeDetails (backward compatibility)
     * Không có CrewAvailabilityService nên activeBookingCount sẽ = 0
     * @param booking Booking entity
     * @param includeDetails true = load đầy đủ performances/profiles (cho detail view), false = không load (cho list view)
     */
    public static DancerBookingResponse fromBooking(Booking booking, boolean includeDetails) {
        return fromBooking(booking, includeDetails, null); // Không có service
    }

    /**
     * Convert Booking to DancerBookingResponse với đầy đủ details (backward compatibility)
     * Sử dụng method này cho detail view
     * Không có CrewAvailabilityService nên activeBookingCount sẽ = 0
     */
    public static DancerBookingResponse fromBooking(Booking booking) {
        return fromBooking(booking, true, null); // Default include details, không có service
    }
}
