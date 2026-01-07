package capstone.dhop.site.dto.response.booking;

import capstone.dhop.site.dto.response.area.AreaResponse;
import capstone.dhop.site.dto.response.dancer.CrewDanceGroupResponse;
import capstone.dhop.site.dto.response.dancer.DancerResponse;
import capstone.dhop.site.dto.response.extra_service.BookingExtraServiceResponse;
import capstone.dhop.site.dto.response.user.UserResponse;
import capstone.dhop.site.mapper.AreaMapper;
import capstone.dhop.site.mapper.UserMapper;
import capstone.dhop.site.model.Booking;
import capstone.dhop.site.model.BookingExtraService;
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
public class DancerBookingCreateResponse {

    private Long id;

    private String address;

    @Schema(description = "Ngày đặt đơn (thời gian tạo booking)", example = "2025-01-15T10:30:00Z")
    private String bookingDate;

    @Schema(
            description =
                    """
            Ngày diễn ra sự kiện/show (định dạng: yyyy-MM-dd).

            **Lưu ý:**
            - Lấy từ `bookingDate` trong request
            - Field này khác với `bookingDate` (ngày đặt đơn)
            """,
            example = "2025-12-15")
    private String performanceDate; // Ngày diễn ra sự kiện/show

    @Schema(description = "Mô tả chi tiết về yêu cầu booking", example = "Cần nhóm nhảy cho sự kiện khai trương")
    private String detail;

    private String startTime;

    private String endTime;

    private Integer numberOfTeamMember;

    @Builder.Default
    private Set<CrewDanceGroupResponse> crewDanceGroups = new LinkedHashSet<>();

    @Builder.Default
    private Set<BookingExtraServiceResponse> bookingExtraServices = new LinkedHashSet<>();

    private BigDecimal price;

    private DancerResponse dancerResponse;

    private AreaResponse areaResponse;

    private UserResponse userResponse;

    private String statusCode;
    private String statusName;

    // Goal (dùng chung cho cả DANCER và CHOREOGRAPHER)
    private Long goalId; // ID của mục tiêu booking (FK to booking_goal)
    private String goalName; // Tên mục tiêu (từ booking_goal)
    private String goalDescription; // Mô tả mục tiêu (từ booking_goal)

    // Fields for Dancer Booking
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
    // Pricing fields
    // ===========================
    @Schema(example = "5000000", description = "Giá gợi ý của hệ thống (tự động tính)")
    private BigDecimal suggestedPrice;

    @Schema(example = "5500000", description = "Giá customer muốn trả (bắt buộc)")
    private BigDecimal customerPrice;

    @Schema(example = "false", description = "Đã thanh toán hay chưa")
    private Boolean isPaid;

    @Schema(example = "2025-12-15T10:30:00Z", description = "Thời gian thanh toán (nếu đã thanh toán)")
    private String paidAt;

    @Schema(
            example = "500000",
            description = "Phí nền tảng = 20% của customerPrice (tổng tiền customer thanh toán). "
                    + "Công thức: platformFee = customerPrice × 20%.")
    private BigDecimal platformFee;

    @Schema(
            example = "9500000",
            description = "Số tiền provider (dancer) nhận được khi booking hoàn thành. "
                    + "Công thức: providerAmount = customerPrice - platformFee = customerPrice × 80%.")
    private BigDecimal providerAmount;

    public static DancerBookingCreateResponse convert(final Booking booking) {
        // Convert CrewDanceGroups
        Set<CrewDanceGroupResponse> crewResponses = new LinkedHashSet<>();
        //        if (booking.getCrewDanceGroups() != null
        //                && !booking.getCrewDanceGroups().isEmpty()) {
        //            for (CrewDanceGroup crew : booking.getCrewDanceGroups()) {
        //                crewResponses.add(CrewDanceGroupResponse.builder()
        //                        .crewId(crew.getId())
        //                        .dancerName(crew.getDancerName())
        //                        .dancerStatus(
        //                                crew.getStatus() != null ? crew.getStatus().getDescription() : null)
        //                        .statusEnumName(
        //                                crew.getStatus() != null ? crew.getStatus().getStatusName() : null)
        //                        .sex(crew.isSex())
        //                        .description(crew.getDescription())
        //                        .dancerId(crew.getDancer() != null ? crew.getDancer().getId() : null)
        //                        .build());
        //            }
        //        }

        // Convert BookingExtraServices
        Set<BookingExtraServiceResponse> extraServicesResponse = new LinkedHashSet<>();
        if (booking.getBookingExtraServices() != null
                && !booking.getBookingExtraServices().isEmpty()) {
            for (BookingExtraService extra : booking.getBookingExtraServices()) {
                BookingExtraServiceResponse response = BookingExtraServiceResponse.builder()
                        .name(extra.getExtraService().getName())
                        .price(extra.getExtraService().getPrice())
                        .quantity(extra.getQuantity())
                        .build();
                response.calculateTotalPrice();
                extraServicesResponse.add(response);
            }
        }

        var builder = DancerBookingCreateResponse.builder()
                .id(booking.getId())
                .address(booking.getAddress())
                .bookingDate(DateTimeUtils.format(booking.getBookingDate()))
                .performanceDate(
                        booking.getPerformanceDate() != null
                                ? DateTimeUtils.format(booking.getPerformanceDate())
                                : null)
                .detail(booking.getDetail())
                .startTime(DateTimeUtils.format(booking.getStartTime()))
                .endTime(DateTimeUtils.format(booking.getEndTime()))
                .numberOfTeamMember(booking.getNumberOfTeamMember())
                .crewDanceGroups(crewResponses)
                .bookingExtraServices(extraServicesResponse)
                .price(booking.getPrice())
                .dancerResponse(
                        booking.getDancer() != null ? DancerResponse.buildDancerResponse(booking.getDancer()) : null)
                .areaResponse(booking.getArea() != null ? AreaMapper.from(booking.getArea()) : null)
                .userResponse(
                        booking.getCustomer() != null ? UserMapper.buildUserResponse(booking.getCustomer()) : null)
                .statusCode(booking.getStatus() != null ? booking.getStatus().getStatusName() : null)
                .statusName(booking.getStatus() != null ? booking.getStatus().getDescription() : null)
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
                .callTime(booking.getCallTime() != null ? DateTimeUtils.format(booking.getCallTime()) : null)
                // Pricing fields
                .suggestedPrice(booking.getSuggestedPrice())
                .customerPrice(booking.getCustomerPrice())
                .isPaid(booking.getIsPaid() != null ? booking.getIsPaid() : false)
                .paidAt(booking.getPaidAt() != null ? DateTimeUtils.format(booking.getPaidAt()) : null)
                .platformFee(booking.getPlatformFee())
                .providerAmount(booking.getBasePrice());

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

            // Tính tổng thời lượng buổi diễn (phút)
            int totalDuration = booking.getActItems().stream()
                    .filter(a -> a.getDurationMinutes() != null)
                    .mapToInt(capstone.dhop.site.model.BookingActItem::getDurationMinutes)
                    .sum();
            builder.totalActDurationMinutes(totalDuration);
        }

        return builder.build();
    }
}
