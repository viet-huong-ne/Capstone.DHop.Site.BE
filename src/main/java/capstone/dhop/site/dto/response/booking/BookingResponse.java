package capstone.dhop.site.dto.response.booking;

import capstone.dhop.site.dto.response.area.AreaResponse;
import capstone.dhop.site.dto.response.choreographer.ChoreographyResponse;
import capstone.dhop.site.dto.response.dancer.CrewDanceGroupResponse;
import capstone.dhop.site.dto.response.dancer.DancerResponse;
import capstone.dhop.site.dto.response.extra_service.BookingExtraServiceResponse;
import capstone.dhop.site.dto.response.training.TrainingSessionResponse;
import capstone.dhop.site.dto.response.user.UserResponse;
import capstone.dhop.site.mapper.CrewDanceGroupMapper;
import capstone.dhop.site.mapper.UserMapper;
import capstone.dhop.site.model.*;
import capstone.dhop.site.service.interfaces.CrewAvailabilityService;
import capstone.dhop.site.util.DateTimeUtils;
import io.swagger.v3.oas.annotations.media.Schema;

import java.math.BigDecimal;
import java.util.*;

import lombok.*;

@Getter
@Setter
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class BookingResponse {

    private Long id;

    private Long jobPostId; // ID của JobPost nếu booking được tạo từ JobPost flow

    private String address;

    @Schema(description = "Ngày đặt đơn (thời gian tạo booking)", example = "2025-01-15T10:30:00Z")
    private String bookingDate;

    @Schema(
            description =
                    """
                            Ngày diễn ra sự kiện/show (định dạng: yyyy-MM-dd).

                            **Lưu ý:**
                            - Đối với DANCER booking: Lấy từ `eventDate` của job post hoặc `bookingDate` trong request
                            - Đối với CHOREOGRAPHER booking: Lấy từ ngày của training session đầu tiên (sớm nhất)
                            - Field này khác với `bookingDate` (ngày đặt đơn)
                            """,
            example = "2025-12-15")
    private String performanceDate; // Ngày diễn ra sự kiện/show

    @Schema(description = "Trạng thái booking", example = "BOOKING_PENDING")
    private String bookingStatus;

    private String detail;

    private String endTime;

    private Integer numberOfTeamMember;

    private Integer numberOfTrainingSessions;

    @Schema(
            example = "900000",
            description =
                    """
                            💰 Tổng tiền customer phải trả (100%) = Gross Price

                            Công thức:
                            - Booking trực tiếp: price = customerPrice (customer tự chọn giá)
                            - Job Post → Booking: price = effectivePrice
                              • effectivePrice = proposedPrice (nếu useProposedPrice = true)
                              • effectivePrice = expectedPrice (nếu useProposedPrice = false/null)

                            Split 20/80:
                            - Platform fee (20%): platformFee = price × 20%
                            - Provider nhận (80%): basePrice = price × 80%

                            📝 Ví dụ: price = 900,000 VNĐ
                            → platformFee = 180,000 VNĐ (20%)
                            → providerAmount = 720,000 VNĐ (80%)
                            """)
    private BigDecimal price;

    private String startTime;

    private AreaResponse area;

    private ChoreographyResponse choreography;

    private UserResponse customer;

    private DancerResponse dancer;

    private String statusCode;
    private String statusName;

    private List<String> desiredSongLink;

    // Avatar fields for easy access
    private String customerAvatar; // Avatar của khách hàng
    private String dancerAvatar; // Avatar của nhóm nhảy
    private String choreographerAvatar; // Avatar của biên đạo

    @Builder.Default
    private Set<BookingFeedbackResponse> bookingFeedbacks = new LinkedHashSet<>();

    @Builder.Default
    private Set<BookingExtraServiceResponse> bookingExtraServices = new LinkedHashSet<>();

    @Builder.Default
    private Set<TrainingSessionResponse> trainingSessions = new LinkedHashSet<>();

    @Builder.Default
    private Set<CrewDanceGroupResponse> crewDanceGroups = new LinkedHashSet<>();

    private Boolean canAcceptNewBooking;

    // Alias to expose booking acceptance flag for FE
    private Boolean canAcceptBooking;

    // Fields for Dancer Booking (Nhóm nhảy)

    private List<Long> danceTypeIds;
    private List<String> danceTypeNames;
    private Integer performanceDurationMinutes;
    private String bookingNature;
    private String callTime; // Formatted as string
    // Goal (dùng chung cho cả DANCER và CHOREOGRAPHER)
    private Long goalId; // ID của mục tiêu booking (FK to booking_goal)
    private String goalName; // Tên mục tiêu (từ booking_goal)
    private String goalDescription; // Mô tả mục tiêu (từ booking_goal)
    // Fields for Choreographer Booking (Biên đạo)
    private Integer numberOfStudents;
    private Integer numberOfDays; // Số ngày muốn tập
    private Integer numberOfMaleStudents; // Số lượng học viên Nam
    private Integer numberOfFemaleStudents; // Số lượng học viên Nữ
    private Integer averageAge;
    private String currentLevel;
    private Long studentLevelId; // ID của trình độ học viên (FK to student_level)
    private String studentLevelName; // Tên trình độ học viên (từ student_level)
    private String studentLevelDescription; // Mô tả trình độ học viên (từ student_level)
    private String studentGender;

    // ===========================
    // NEW: Fields cho kịch bản act (DANCER booking)
    // ===========================
    @Builder.Default
    @Schema(description = "Danh sách các tiết mục (acts) trong buổi diễn (chỉ áp dụng cho DANCER booking)")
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
            description =
                    "Giá thuê 1 người/1 giờ (VNĐ). Lấy từ dancer.price (pricePerPersonPerHour). Chỉ áp dụng cho DANCER booking")
    private BigDecimal pricePerPersonPerHour;

    @Schema(
            example = "2.5",
            description = "Thời lượng thuê (giờ), được tính từ startTime và endTime. Chỉ áp dụng cho DANCER booking")
    private BigDecimal durationHours;

    @Schema(
            example = "180000",
            description =
                    """
                            🏦 Phí nền tảng (Platform Fee) = 20% của price

                            Công thức:
                            platformFee = price × 20% = customerPrice × 20%

                            📊 Breakdown:
                            - price = 900,000 VNĐ (100%)
                            - platformFee = 180,000 VNĐ (20%) ← Hệ thống thu
                            - providerAmount = 720,000 VNĐ (80%) ← Provider nhận

                            ✅ Áp dụng cho:
                            - Booking trực tiếp (DANCER/CHOREOGRAPHER)
                            - Job Post → Booking (cả 2 loại)

                            💡 FE hiển thị:
                            "Phí nền tảng (20%): {platformFee} VNĐ"
                            """)
    private BigDecimal platformFee;

    @Schema(
            example = "720000",
            description =
                    """
                            💵 Số tiền provider nhận được = 80% của price (Net Amount)

                            Công thức:
                            providerAmount = price - platformFee = price × 80%

                            📊 Breakdown:
                            - price = 900,000 VNĐ (100%)
                            - platformFee = 180,000 VNĐ (20%)
                            - providerAmount = 720,000 VNĐ (80%) ← Provider nhận khi hoàn thành

                            🔑 Alias: providerAmount = basePrice (cùng giá trị)

                            💰 Khi nào provider nhận tiền?
                            1. Customer xác nhận hoàn thành booking
                            2. Hệ thống payout providerAmount vào ví provider
                            3. Status: HOLDING → COMPLETED

                            💡 FE hiển thị cho provider:
                            "Bạn sẽ nhận: {providerAmount} VNĐ (sau trừ phí 20%)"
                            """)
    private BigDecimal providerAmount;

    // ===========================
    // Payment fields
    // ===========================
    @Schema(
            example = "900000",
            description =
                    """
                            💡 Giá gợi ý của hệ thống (tự động tính)

                            Cách tính:
                            - Booking trực tiếp: Tổng (giá base + dịch vụ thêm + urgent 50%)
                            - Job Post → Booking: suggestedPrice = effectivePrice

                            📌 Lưu ý:
                            - Đây là giá hệ thống khuyến nghị
                            - Customer có thể chọn giá khác (customerPrice)
                            - Nếu không chọn → price = suggestedPrice

                            ⚠️ Job Post: suggestedPrice = customerPrice = price (đã thỏa thuận)
                            """)
    private BigDecimal suggestedPrice;

    @Schema(
            example = "900000",
            description =
                    """
                            🎯 Giá customer quyết định trả (có thể khác suggestedPrice)

                            Flow:
                            1. Booking trực tiếp:
                               - Customer nhập customerPrice hoặc để trống
                               - Nếu null → customerPrice = suggestedPrice
                               - price = customerPrice (giá áp dụng)

                            2. Job Post → Booking:
                               - customerPrice = effectivePrice (đã thỏa thuận)
                               - effectivePrice = proposedPrice hoặc expectedPrice
                               - Không cho phép customer tự nhập giá mới

                            📝 Công thức:
                            price = customerPrice
                            platformFee = customerPrice × 20%
                            providerAmount = customerPrice × 80%
                            """)
    private BigDecimal customerPrice;

    @Schema(
            example = "true",
            description =
                    """
                            💳 Trạng thái thanh toán

                            Giá trị:
                            - true: Đã thanh toán (tiền đã được trừ khỏi ví)
                            - false: Chưa thanh toán (booking đang chờ thanh toán)

                            📌 Lưu ý quan trọng:
                            1. Booking trực tiếp:
                               - Tạo booking → isPaid = false
                               - Gọi API /pay → isPaid = true

                            2. Job Post → Booking:
                               - Accept application → isPaid = TRUE NGAY
                               - Tiền đã được hold tự động
                               - Customer KHÔNG cần gọi API /pay

                            🎯 FE check isPaid để:
                            - Hiển thị status "Đã thanh toán" / "Chưa thanh toán"
                            - Ẩn/hiện button "Thanh toán"
                            - Show/hide paidAt timestamp
                            """)
    private Boolean isPaid;

    @Schema(
            example = "2025-01-10T10:30:00Z",
            description =
                    """
                            🕐 Thời gian thanh toán (ISO-8601 format)

                            Giá trị:
                            - null: Chưa thanh toán (isPaid = false)
                            - timestamp: Thời điểm thanh toán thành công

                            📅 Timestamp khác nhau giữa 2 flow:
                            1. Booking trực tiếp:
                               - paidAt = thời điểm gọi API POST /pay

                            2. Job Post → Booking:
                               - paidAt = thời điểm accept application
                               - Trùng với thời điểm tạo booking

                            💡 FE hiển thị:
                            format(paidAt, "dd/MM/yyyy HH:mm")
                            → "10/01/2025 10:30"
                            """)
    private String paidAt;

    /**
     * Convert Booking to BookingResponse với option includeDetails và CrewAvailabilityService
     *
     * @param booking                 Booking entity
     * @param includeDetails          true = load đầy đủ performances/profiles (cho detail view), false = không load (cho list view)
     * @param crewAvailabilityService Service để count active bookings (có thể null)
     */
    public static BookingResponse convert(
            final Booking booking, boolean includeDetails, CrewAvailabilityService crewAvailabilityService) {
        Set<CrewDanceGroupResponse> crewResponses = new LinkedHashSet<>();
        if (booking.getCrewAssignments() != null) {
            for (BookingCrewAssignment assignment : booking.getCrewAssignments()) {
                CrewDanceGroup crew = assignment.getCrew();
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
        Set<BookingExtraServiceResponse> extraServicesResponse = new LinkedHashSet<>();
        if (booking.getBookingExtraServices() != null
                && !booking.getBookingExtraServices().isEmpty()) {
            for (BookingExtraService extra : booking.getBookingExtraServices()) {
                extraServicesResponse.add(BookingExtraServiceResponse.builder()
                        .name(extra.getExtraService().getName())
                        .price(extra.getExtraService().getPrice())
                        .quantity(extra.getQuantity())
                        .build());
            }
        }
        Set<BookingFeedbackResponse> feedbackResponses = new LinkedHashSet<>();
        if (booking.getBookingFeedbacks() != null) {
            for (BookingFeedback feedback : booking.getBookingFeedbacks()) {
                feedbackResponses.add(BookingFeedbackResponse.builder()
                        .id(feedback.getId())
                        .comment(feedback.getComment())
                        .rating(feedback.getRating())
                        .fromUser(feedback.getFromUser().getName())
                        .toUser(feedback.getToUser().getName())
                        .status(feedback.getStatus().getStatusName())
                        .createdAt(DateTimeUtils.format(feedback.getCreatedAt()))
                        .build());
            }
        }
        Set<TrainingSessionResponse> trainingSessionResponses = new LinkedHashSet<>();
        if (booking.getTrainingSessions() != null
                && !booking.getTrainingSessions().isEmpty()) {
            for (TrainingSession training : booking.getTrainingSessions()) {
                trainingSessionResponses.add(TrainingSessionResponse.builder()
                        .id(training.getId())
                        .scheduledTime(DateTimeUtils.format(training.getScheduledTime()))
                        .durationMinutes(training.getDurationMinutes())
                        .endTime(DateTimeUtils.format(
                                training.getScheduledTime().plusMinutes(training.getDurationMinutes())))
                        .sessionNo(training.getSessionNo())
                        .statusCode(training.getStatus().getStatusName())
                        .statusName(training.getStatus().getDescription())
                        .build());
            }
        }

        // Chọn method build dancer response dựa trên includeDetails
        DancerResponse dancerResponse = null;
        if (booking.getDancer() != null) {
            dancerResponse = includeDetails
                    ? DancerResponse.buildDancerResponse(booking.getDancer()) // Full details
                    : DancerResponse.buildDancerResponseForListView(booking.getDancer()); // List view
        }

        var builder = BookingResponse.builder()
                .id(booking.getId())
                .jobPostId(booking.getJobPost() != null ? booking.getJobPost().getId() : null)
                .address(booking.getAddress())
                .bookingDate(DateTimeUtils.format(booking.getBookingDate()))
                .performanceDate(
                        booking.getPerformanceDate() != null
                                ? DateTimeUtils.format(booking.getPerformanceDate())
                                : null)
                .bookingStatus(booking.getStatus().getStatusName())
                .price(booking.getPrice())
                .detail(booking.getDetail())
                .startTime(DateTimeUtils.format(booking.getStartTime()))
                .endTime(DateTimeUtils.format(booking.getEndTime()))
                .numberOfTeamMember(booking.getNumberOfTeamMember())
                .customer(UserMapper.buildUserResponse(booking.getCustomer()))
                .numberOfTrainingSessions(booking.getNumberOfTrainingSessions())
                .area(new AreaResponse(
                        booking.getArea().getId(),
                        booking.getArea().getCity(),
                        booking.getArea().getWard()))
                .choreography(
                        booking.getChoreography() != null
                                ? ChoreographyResponse.mappingToDto(booking.getChoreography())
                                : null)
                .dancer(dancerResponse)
                .bookingExtraServices(extraServicesResponse)
                .trainingSessions(trainingSessionResponses)
                .crewDanceGroups(crewResponses)
                .statusCode(booking.getStatus() != null ? booking.getStatus().getStatusName() : null)
                .statusName(booking.getStatus() != null ? booking.getStatus().getDescription() : null)
                .customerAvatar(
                        booking.getCustomer() != null && booking.getCustomer().getAvatar() != null
                                ? booking.getCustomer().getAvatar()
                                : null)
                .dancerAvatar(
                        booking.getDancer() != null
                                && booking.getDancer().getUser() != null
                                && booking.getDancer().getUser().getAvatar() != null
                                ? booking.getDancer().getUser().getAvatar()
                                : null)
                .choreographerAvatar(
                        booking.getChoreography() != null
                                && booking.getChoreography().getUser() != null
                                && booking.getChoreography().getUser().getAvatar() != null
                                ? booking.getChoreography().getUser().getAvatar()
                                : null)
                .bookingFeedbacks(feedbackResponses)
                // Goal (dùng chung cho cả DANCER và CHOREOGRAPHER)
                .goalId(booking.getGoal() != null ? booking.getGoal().getId() : null)
                .goalName(booking.getGoal() != null ? booking.getGoal().getName() : null)
                .goalDescription(booking.getGoal() != null ? booking.getGoal().getDescription() : null)
                // Dancer booking fields
                .danceTypeIds(
                        booking.getDanceTypes() != null
                                && !booking.getDanceTypes().isEmpty()
                                ? booking.getDanceTypes().stream()
                                .map(DanceType::getId)
                                .toList()
                                : null)
                .danceTypeNames(
                        booking.getDanceTypes() != null
                                && !booking.getDanceTypes().isEmpty()
                                ? booking.getDanceTypes().stream()
                                .map(DanceType::getType)
                                .toList()
                                : null)
                .performanceDurationMinutes(booking.getPerformanceDurationMinutes())
                .bookingNature(booking.getBookingNature())
                .callTime(booking.getCallTime() != null ? DateTimeUtils.format(booking.getCallTime()) : null)
                // Choreographer booking fields
                // goal đã được map ở trên (dùng chung cho cả DANCER và CHOREOGRAPHER)
                .goalDescription(booking.getGoal() != null ? booking.getGoal().getDescription() : null)
                .numberOfStudents(booking.getNumberOfStudents())
                .numberOfDays(booking.getNumberOfDays())
                .numberOfMaleStudents(booking.getNumberOfMaleStudents())
                .numberOfFemaleStudents(booking.getNumberOfFemaleStudents())
                .averageAge(booking.getAverageAge())
                .currentLevel(booking.getCurrentLevel())
                .studentLevelId(
                        booking.getStudentLevel() != null
                                ? booking.getStudentLevel().getId()
                                : null)
                .studentLevelName(
                        booking.getStudentLevel() != null
                                ? booking.getStudentLevel().getName()
                                : null)
                .studentLevelDescription(
                        booking.getStudentLevel() != null
                                ? booking.getStudentLevel().getDescription()
                                : null)
                .studentGender(booking.getStudentGender());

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
        }

        // Set platformFee, providerAmount cho tất cả booking (DANCER và CHOREOGRAPHER)
        // Lưu ý: providerAmount = customerPrice - platformFee (tiền provider nhận)
        //        platformFee = 20% của customerPrice
        //        providerAmount = customerPrice × 80%
        builder.platformFee(booking.getPlatformFee());
        // providerAmount = số tiền provider nhận được (từ basePrice trong entity)
        builder.providerAmount(booking.getBasePrice());

        // Payment fields - Set cho tất cả booking (bao gồm cả booking từ jobPost)
        builder.suggestedPrice(booking.getSuggestedPrice());
        builder.customerPrice(booking.getCustomerPrice());
        builder.isPaid(booking.getIsPaid() != null ? booking.getIsPaid() : false);
        builder.paidAt(booking.getPaidAt() != null ? DateTimeUtils.format(booking.getPaidAt()) : null);

        // Map act items nếu có (DANCER booking - bao gồm cả booking từ jobPost)
        if (booking.getActItems() != null && !booking.getActItems().isEmpty()) {
            List<ActItemResponse> actItemResponses = booking.getActItems().stream()
                    .sorted(java.util.Comparator.comparingInt(BookingActItem::getOrderIndex))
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
                    .mapToInt(BookingActItem::getDurationMinutes)
                    .sum();
            builder.totalActDurationMinutes(totalDuration);
        } else {
            // Nếu booking không có actItems, set empty list để đảm bảo response có field này
            builder.actItems(new ArrayList<>());
            builder.totalActDurationMinutes(0);
        }
        if (booking.getReferenceLink() != null) {
            String[] split = booking.getReferenceLink().split(",");
            List<String> songLinks = new ArrayList<>();
            songLinks.addAll(Arrays.asList(split));
            builder.desiredSongLink(songLinks);
        }
        return builder.build();
    }

    /**
     * Convert Booking to BookingResponse với option includeDetails (backward compatibility)
     * Không có CrewAvailabilityService nên activeBookingCount sẽ = 0
     *
     * @param booking        Booking entity
     * @param includeDetails true = load đầy đủ performances/profiles (cho detail view), false = không load (cho list view)
     */
    public static BookingResponse convert(final Booking booking, boolean includeDetails) {
        return convert(booking, includeDetails, null); // Không có service
    }

    /**
     * Convert Booking to BookingResponse với đầy đủ details (backward compatibility)
     * Sử dụng method này cho detail view
     * Không có CrewAvailabilityService nên activeBookingCount sẽ = 0
     */
    public static BookingResponse convert(final Booking booking) {
        return convert(booking, true, null); // Default include details, không có service
    }
}
