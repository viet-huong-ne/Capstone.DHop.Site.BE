package capstone.dhop.site.controller;

import capstone.dhop.site.dto.request.booking.ChoreographyBookingRequest;
import capstone.dhop.site.dto.request.booking.DancerBookingPriceRequest;
import capstone.dhop.site.dto.request.test.CreateChoreographerBookingRequest;
import capstone.dhop.site.dto.request.test.CreateDancerBookingRequest;
import capstone.dhop.site.dto.response.booking.BookingResponse;
import capstone.dhop.site.dto.response.test.TestResponse;
import capstone.dhop.site.dto.response.training.TrainingSessionResponse;
import capstone.dhop.site.exception.ApplicationException;
import capstone.dhop.site.exception.ErrorConstant;
import capstone.dhop.site.model.Booking;
import capstone.dhop.site.model.Choreography;
import capstone.dhop.site.model.Dancer;
import capstone.dhop.site.model.TrainingSession;
import capstone.dhop.site.model.User;
import capstone.dhop.site.model.enums.RoleEnum;
import capstone.dhop.site.model.enums.StatusEnum;
import capstone.dhop.site.repository.AreaRepository;
import capstone.dhop.site.repository.BookingRepository;
import capstone.dhop.site.repository.ChoreographyRepository;
import capstone.dhop.site.repository.DancerRepository;
import capstone.dhop.site.repository.TrainingSessionRepository;
import capstone.dhop.site.repository.UserRepository;
import capstone.dhop.site.service.interfaces.BookingService;
import capstone.dhop.site.service.interfaces.StatusHelperService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.temporal.ChronoUnit;
import java.util.List;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/test")
@Tag(
        name = "Booking Test Controller",
        description = "API phục vụ test các luồng trong Booking Controller.\n"
                + "- Tạo nhanh booking mẫu (CHOREOGRAPHER / DANCER) chỉ với vài field đơn giản.\n"
                + "- Ép trạng thái, chỉnh thời gian để test validation & bad case của Booking Controller.\n"
                + "- Dùng trực tiếp trên Swagger: chọn API → Execute là có dữ liệu test.")
@Slf4j
public class TestController {

    private final BookingRepository bookingRepository;
    private final TrainingSessionRepository trainingSessionRepository;
    private final StatusHelperService statusHelperService;
    private final AreaRepository areaRepository;
    private final BookingService bookingService;
    private final ChoreographyRepository choreographyRepository;
    private final DancerRepository dancerRepository;
    private final UserRepository userRepository;

    private static final DateTimeFormatter VN_FORMATTER = DateTimeFormatter.ofPattern("dd-MM-yyyy HH:mm:ss");
    private static final ZoneId VN_ZONE = ZoneId.of("Asia/Ho_Chi_Minh");

    /**
     * Parse VN time string to LocalDateTime (dùng cho create booking mẫu)
     */
    private LocalDateTime parseVNTime(String dateTime) {
        try {
            return LocalDateTime.parse(dateTime, VN_FORMATTER);
        } catch (DateTimeParseException e) {
            throw new ApplicationException(ErrorConstant.INVALID_DATE);
        }
    }

    /**
     * Convert VN LocalDateTime to UTC Instant
     */
    private Instant toUTCInstant(LocalDateTime vnTime) {
        return vnTime.atZone(VN_ZONE).toInstant();
    }

    // ==================== 1. CREATE SAMPLE DATA + TIME VALIDATION (CHOREOGRAPHER / DANCER) ====================

    // ---------- 1.A. CHOREOGRAPHER – TẠO REQUEST TÍNH GIÁ (TOTAL PRICE) ĐỂ TEST VALIDATION THỜI GIAN ----------

    /**
     * 1.A.1. Test HAPPY CASE - Choreographer STANDARD: buổi tập đầu tiên sau ≥ 1 tuần.
     *
     * <p>**Mục đích:**
     * <ul>
     *   <li>Test validation cho `bookingNature = STANDARD` trong:
     *   `POST /booking/choreographer/total-price` và `POST /booking/choreographer`.</li>
     *   <li>Đảm bảo buổi tập đầu tiên hợp lệ: bắt đầu sau ít nhất 1 tuần (rule STANDARD).</li>
     * </ul>
     *
     * <p>**Luồng test (Swagger 1-click):**
     * <ol>
     *   <li>Gọi API này → Hệ thống tự động:
     *     <ul>
     *       <li>Chọn 1 biên đạo bất kỳ trong hệ thống.</li>
     *       <li>Tạo `ChoreographyBookingRequest` với:
     *         <ul>
     *           <li>1 buổi tập, `scheduledTime = NOW() + 8 ngày` (giờ Việt Nam).</li>
     *           <li>`bookingNature = "STANDARD"`.</li>
     *         </ul>
     *       </li>
     *       <li>Gọi trực tiếp `bookingService.getChoreographerBookingTotalPrice(request)`.</li>
     *     </ul>
     *   </li>
     *   <li>Nếu trả về **200 OK** → Rule STANDARD (>= 1 tuần) đang hoạt động đúng.</li>
     * </ol>
     *
     * <p>**Bad case liên quan (có API riêng):**
     * - `1.A.2` (STANDARD_TOO_SOON) sẽ set buổi tập sau 2 ngày để kích hoạt lỗi `TRAINING_SESSION_TOO_SOON_STANDARD`.
     */
    @PostMapping("/booking/choreographer/price/standard-valid")
    @Operation(
            summary = "Test HAPPY CASE – Choreographer STANDARD (buổi tập đầu tiên sau ≥ 1 tuần)",
            description =
                    """
            Tự động dựng request `ChoreographyBookingRequest` với bookingNature = `STANDARD` và buổi tập đầu tiên sau 8 ngày,
            sau đó gọi trực tiếp `bookingService.getChoreographerBookingTotalPrice`.

            **Kỳ vọng:**
            - ✅ Trả về 200 OK với `TotalPriceResponse`
            - ❌ Không ném lỗi `TRAINING_SESSION_TOO_SOON_STANDARD`
            """)
    @Transactional(readOnly = true)
    public ResponseEntity<TestResponse> testChoreographerStandardValid() {
        User choreographerUser = userRepository.findAll().stream()
                .filter(u -> u.getRoles().stream().anyMatch(r -> r.getName() == RoleEnum.CHOREOGRAPHY))
                .findFirst()
                .orElseThrow(() -> new ApplicationException(ErrorConstant.USER_NOT_FOUND));

        LocalDateTime now = LocalDateTime.now(VN_ZONE);
        LocalDateTime sessionTime = now.plusWeeks(1).plusDays(1); // ≥ 8 ngày

        var sessionReq = capstone.dhop.site.dto.request.training.TrainingSessionRequest.builder()
                .durationMinutes(60)
                .scheduledTime(sessionTime)
                .build();

        var request = ChoreographyBookingRequest.builder()
                .choreographerId(choreographerUser.getId())
                .trainingSessionRequests(List.of(sessionReq))
                .bookingNature("STANDARD")
                .numberOfStudents(5)
                .studentGender("BOTH")
                .build();

        var totalPrice = bookingService.getChoreographerBookingTotalPrice(request);

        return ResponseEntity.ok(TestResponse.builder()
                .message(
                        "HAPPY CASE STANDARD: Buổi tập đầu tiên sau ≥ 1 tuần. Validation thời gian PASSED (không ném lỗi).")
                .totalPrice(totalPrice)
                .build());
    }

    /**
     * 1.A.2. BAD CASE - Choreographer STANDARD: buổi tập đầu tiên < 1 tuần.
     *
     * <p>**Mục đích:**
     * <ul>
     *   <li>Test validation `TRAINING_SESSION_TOO_SOON_STANDARD` cho `bookingNature = STANDARD`.</li>
     * </ul>
     *
     * <p>**Luồng test (Swagger 1-click):**
     * <ol>
     *   <li>Gọi API này → Hệ thống tự động:
     *     <ul>
     *       <li>Chọn 1 biên đạo bất kỳ.</li>
     *       <li>Tạo `ChoreographyBookingRequest` với:
     *         <ul>
     *           <li>1 buổi tập, `scheduledTime = NOW() + 2 ngày`.</li>
     *           <li>`bookingNature = "STANDARD"`.</li>
     *         </ul>
     *       </li>
     *       <li>Gọi `bookingService.getChoreographerBookingTotalPrice(request)`.</li>
     *     </ul>
     *   </li>
     *   <li>Kỳ vọng: API trả **HTTP 400** với errorCode = `TRAINING_SESSION_TOO_SOON_STANDARD`.</li>
     * </ol>
     */
    @PostMapping("/booking/choreographer/price/standard-too-soon")
    @Operation(
            summary = "BAD CASE – Choreographer STANDARD (buổi tập đầu tiên < 1 tuần)",
            description =
                    """
            Dựng request STANDARD với buổi tập đầu tiên chỉ sau 2 ngày rồi gọi `getChoreographerBookingTotalPrice`.

            **Kỳ vọng:**
            - ❌ Ném lỗi `TRAINING_SESSION_TOO_SOON_STANDARD`
            """)
    @Transactional(readOnly = true)
    public ResponseEntity<TestResponse> testChoreographerStandardTooSoon() {
        User choreographerUser = userRepository.findAll().stream()
                .filter(u -> u.getRoles().stream().anyMatch(r -> r.getName() == RoleEnum.CHOREOGRAPHY))
                .findFirst()
                .orElseThrow(() -> new ApplicationException(ErrorConstant.USER_NOT_FOUND));

        LocalDateTime now = LocalDateTime.now(VN_ZONE);
        LocalDateTime sessionTime = now.plusDays(2); // < 1 tuần

        var sessionReq = capstone.dhop.site.dto.request.training.TrainingSessionRequest.builder()
                .durationMinutes(60)
                .scheduledTime(sessionTime)
                .build();

        var request = ChoreographyBookingRequest.builder()
                .choreographerId(choreographerUser.getId())
                .trainingSessionRequests(List.of(sessionReq))
                .bookingNature("STANDARD")
                .numberOfStudents(5)
                .studentGender("BOTH")
                .build();

        bookingService.getChoreographerBookingTotalPrice(request);

        // Nếu tới đây mà không lỗi thì coi như rule không hoạt động đúng
        return ResponseEntity.ok(TestResponse.builder()
                .message(
                        "EXPECTED ERROR nhưng không nhận được. Vui lòng kiểm tra lại logic TRAINING_SESSION_TOO_SOON_STANDARD.")
                .build());
    }

    /**
     * 1.A.3. HAPPY CASE - Choreographer URGENT: buổi tập đầu tiên trong khoảng 16–48h.
     *
     * <p>**Mục đích:** Test rule URGENT (MIN/MAX) cho CHOREOGRAPHER.
     *
     * <p>**Kỳ vọng:** Trả về 200 OK, không ném `TRAINING_SESSION_URGENT_MIN` / `TRAINING_SESSION_URGENT_MAX`.
     */
    @PostMapping("/booking/choreographer/price/urgent-valid")
    @Operation(
            summary = "Test HAPPY CASE – Choreographer URGENT (buổi tập đầu tiên trong khoảng 16–48h)",
            description =
                    """
            Dựng request URGENT với buổi tập đầu tiên sau 24h rồi gọi `getChoreographerBookingTotalPrice`.

            **Kỳ vọng:**
            - ✅ Trả về 200 OK với `TotalPriceResponse`
            - ❌ Không ném lỗi `TRAINING_SESSION_URGENT_MIN` hoặc `TRAINING_SESSION_URGENT_MAX`
            """)
    @Transactional(readOnly = true)
    public ResponseEntity<TestResponse> testChoreographerUrgentValid() {
        User choreographerUser = userRepository.findAll().stream()
                .filter(u -> u.getRoles().stream().anyMatch(r -> r.getName() == RoleEnum.CHOREOGRAPHY))
                .findFirst()
                .orElseThrow(() -> new ApplicationException(ErrorConstant.USER_NOT_FOUND));

        LocalDateTime now = LocalDateTime.now(VN_ZONE);
        LocalDateTime sessionTime = now.plusHours(24); // trong [16,48]

        var sessionReq = capstone.dhop.site.dto.request.training.TrainingSessionRequest.builder()
                .durationMinutes(60)
                .scheduledTime(sessionTime)
                .build();

        var request = ChoreographyBookingRequest.builder()
                .choreographerId(choreographerUser.getId())
                .trainingSessionRequests(List.of(sessionReq))
                .bookingNature("URGENT")
                .numberOfStudents(3)
                .studentGender("BOTH")
                .build();

        var totalPrice = bookingService.getChoreographerBookingTotalPrice(request);

        return ResponseEntity.ok(TestResponse.builder()
                .message("HAPPY CASE URGENT: Buổi tập đầu tiên trong khoảng 16–48h. Validation thời gian PASSED.")
                .totalPrice(totalPrice)
                .build());
    }

    /**
     * 1.A.4. BAD CASE - Choreographer URGENT: buổi tập đầu tiên < 16h.
     *
     * <p>**Kỳ vọng:** Ném lỗi `TRAINING_SESSION_URGENT_MIN`.
     */
    @PostMapping("/booking/choreographer/price/urgent-too-soon")
    @Operation(
            summary = "BAD CASE – Choreographer URGENT (buổi tập đầu tiên < 16h)",
            description =
                    """
            Dựng request URGENT với buổi tập đầu tiên sau 8h rồi gọi `getChoreographerBookingTotalPrice`.

            **Kỳ vọng:**
            - ❌ Ném lỗi `TRAINING_SESSION_URGENT_MIN`
            """)
    @Transactional(readOnly = true)
    public ResponseEntity<TestResponse> testChoreographerUrgentTooSoon() {
        User choreographerUser = userRepository.findAll().stream()
                .filter(u -> u.getRoles().stream().anyMatch(r -> r.getName() == RoleEnum.CHOREOGRAPHY))
                .findFirst()
                .orElseThrow(() -> new ApplicationException(ErrorConstant.USER_NOT_FOUND));

        LocalDateTime now = LocalDateTime.now(VN_ZONE);
        LocalDateTime sessionTime = now.plusHours(8); // < 16h

        var sessionReq = capstone.dhop.site.dto.request.training.TrainingSessionRequest.builder()
                .durationMinutes(60)
                .scheduledTime(sessionTime)
                .build();

        var request = ChoreographyBookingRequest.builder()
                .choreographerId(choreographerUser.getId())
                .trainingSessionRequests(List.of(sessionReq))
                .bookingNature("URGENT")
                .numberOfStudents(3)
                .studentGender("BOTH")
                .build();

        bookingService.getChoreographerBookingTotalPrice(request);

        return ResponseEntity.ok(TestResponse.builder()
                .message(
                        "EXPECTED ERROR nhưng không nhận được. Vui lòng kiểm tra lại logic TRAINING_SESSION_URGENT_MIN.")
                .build());
    }

    /**
     * 1.A.5. BAD CASE - Choreographer URGENT: buổi tập đầu tiên > 48h.
     *
     * <p>**Kỳ vọng:** Ném lỗi `TRAINING_SESSION_URGENT_MAX`.
     */
    @PostMapping("/booking/choreographer/price/urgent-too-late")
    @Operation(
            summary = "BAD CASE – Choreographer URGENT (buổi tập đầu tiên > 48h)",
            description =
                    """
            Dựng request URGENT với buổi tập đầu tiên sau 60h rồi gọi `getChoreographerBookingTotalPrice`.

            **Kỳ vọng:**
            - ❌ Ném lỗi `TRAINING_SESSION_URGENT_MAX`
            """)
    @Transactional(readOnly = true)
    public ResponseEntity<TestResponse> testChoreographerUrgentTooLate() {
        User choreographerUser = userRepository.findAll().stream()
                .filter(u -> u.getRoles().stream().anyMatch(r -> r.getName() == RoleEnum.CHOREOGRAPHY))
                .findFirst()
                .orElseThrow(() -> new ApplicationException(ErrorConstant.USER_NOT_FOUND));

        LocalDateTime now = LocalDateTime.now(VN_ZONE);
        LocalDateTime sessionTime = now.plusHours(60); // > 48h

        var sessionReq = capstone.dhop.site.dto.request.training.TrainingSessionRequest.builder()
                .durationMinutes(60)
                .scheduledTime(sessionTime)
                .build();

        var request = ChoreographyBookingRequest.builder()
                .choreographerId(choreographerUser.getId())
                .trainingSessionRequests(List.of(sessionReq))
                .bookingNature("URGENT")
                .numberOfStudents(3)
                .studentGender("BOTH")
                .build();

        bookingService.getChoreographerBookingTotalPrice(request);

        return ResponseEntity.ok(TestResponse.builder()
                .message(
                        "EXPECTED ERROR nhưng không nhận được. Vui lòng kiểm tra lại logic TRAINING_SESSION_URGENT_MAX.")
                .build());
    }

    /**
     * 1.A.6. BAD CASE - Choreographer DEFAULT (không gửi bookingNature): buổi tập đầu tiên < 48h.
     *
     * <p>**Kỳ vọng:** Ném lỗi `TRAINING_SESSION_TOO_SOON` (rule 48h default).
     */
    @PostMapping("/booking/choreographer/price/default-too-soon")
    @Operation(
            summary = "BAD CASE – Choreographer DEFAULT (không bookingNature, buổi tập đầu tiên < 48h)",
            description =
                    """
            Không gửi bookingNature (mặc định rule 48h), buổi tập đầu tiên chỉ sau 12h.

            **Kỳ vọng:**
            - ❌ Ném lỗi `TRAINING_SESSION_TOO_SOON`
            """)
    @Transactional(readOnly = true)
    public ResponseEntity<TestResponse> testChoreographerDefaultTooSoon() {
        User choreographerUser = userRepository.findAll().stream()
                .filter(u -> u.getRoles().stream().anyMatch(r -> r.getName() == RoleEnum.CHOREOGRAPHY))
                .findFirst()
                .orElseThrow(() -> new ApplicationException(ErrorConstant.USER_NOT_FOUND));

        LocalDateTime now = LocalDateTime.now(VN_ZONE);
        LocalDateTime sessionTime = now.plusHours(12); // < 48h

        var sessionReq = capstone.dhop.site.dto.request.training.TrainingSessionRequest.builder()
                .durationMinutes(60)
                .scheduledTime(sessionTime)
                .build();

        var request = ChoreographyBookingRequest.builder()
                .choreographerId(choreographerUser.getId())
                .trainingSessionRequests(List.of(sessionReq))
                .numberOfStudents(3)
                .studentGender("BOTH")
                .build();

        bookingService.getChoreographerBookingTotalPrice(request);

        return ResponseEntity.ok(TestResponse.builder()
                .message(
                        "EXPECTED ERROR nhưng không nhận được. Vui lòng kiểm tra lại logic TRAINING_SESSION_TOO_SOON (48h).")
                .build());
    }

    // ---------- 1.B. DANCER – TẠO REQUEST TÍNH GIÁ ĐỂ TEST VALIDATION THỜI GIAN ----------

    /**
     * 1.B.1. HAPPY CASE - Dancer STANDARD: show sau ≥ 1 tuần.
     *
     * <p>**Kỳ vọng:** 200 OK, không ném `SHOW_STANDARD_MIN`.
     */
    @PostMapping("/booking/dancer/price/standard-valid")
    @Operation(
            summary = "Test HAPPY CASE – Dancer STANDARD (show sau ≥ 1 tuần)",
            description =
                    """
            Dựng request `DancerBookingPriceRequest` với:
            - `bookingNature = STANDARD`
            - `bookingDate + startTime` sau 14 ngày

            Sau đó gọi `bookingService.getDancerBookingTotalPrice`.

            **Kỳ vọng:**
            - ✅ 200 OK với `TotalPriceResponse`
            - ❌ Không ném lỗi `SHOW_STANDARD_MIN`
            """)
    @Transactional(readOnly = true)
    public ResponseEntity<TestResponse> testDancerStandardValid() {
        Dancer dancer = dancerRepository.findAll().stream()
                .findFirst()
                .orElseThrow(() -> new ApplicationException(ErrorConstant.DANCER_NOT_FOUND));

        LocalDate today = LocalDate.now(VN_ZONE);
        LocalDate bookingDate = today.plusWeeks(2); // ≥ 2 tuần
        LocalTime start = LocalTime.of(19, 0);
        LocalTime end = LocalTime.of(21, 0);

        var request = DancerBookingPriceRequest.builder()
                .dancerId(dancer.getId())
                .bookingDate(bookingDate)
                .startTime(start)
                .endTime(end)
                .bookingNature("STANDARD")
                .build();

        var totalPrice = bookingService.getDancerBookingTotalPrice(request);

        return ResponseEntity.ok(TestResponse.builder()
                .message("HAPPY CASE DANCER STANDARD: Show sau ≥ 1 tuần. Validation thời gian PASSED.")
                .totalPrice(totalPrice)
                .build());
    }

    /**
     * 1.B.2. BAD CASE - Dancer STANDARD: show < 1 tuần.
     *
     * <p>**Kỳ vọng:** Ném lỗi `SHOW_STANDARD_MIN`.
     */
    @PostMapping("/booking/dancer/price/standard-too-soon")
    @Operation(
            summary = "BAD CASE – Dancer STANDARD (show < 1 tuần)",
            description =
                    """
            Dựng request STANDARD với `bookingDate + startTime` chỉ sau 2 ngày rồi gọi `getDancerBookingTotalPrice`.

            **Kỳ vọng:**
            - ❌ Ném lỗi `SHOW_STANDARD_MIN`
            """)
    @Transactional(readOnly = true)
    public ResponseEntity<TestResponse> testDancerStandardTooSoon() {
        Dancer dancer = dancerRepository.findAll().stream()
                .findFirst()
                .orElseThrow(() -> new ApplicationException(ErrorConstant.DANCER_NOT_FOUND));

        LocalDate today = LocalDate.now(VN_ZONE);
        LocalDate bookingDate = today.plusDays(2); // < 1 tuần
        LocalTime start = LocalTime.of(19, 0);
        LocalTime end = LocalTime.of(21, 0);

        var request = DancerBookingPriceRequest.builder()
                .dancerId(dancer.getId())
                .bookingDate(bookingDate)
                .startTime(start)
                .endTime(end)
                .bookingNature("STANDARD")
                .build();

        bookingService.getDancerBookingTotalPrice(request);

        return ResponseEntity.ok(TestResponse.builder()
                .message("EXPECTED ERROR nhưng không nhận được. Vui lòng kiểm tra lại logic SHOW_STANDARD_MIN.")
                .build());
    }

    /**
     * 1.B.3. HAPPY CASE - Dancer URGENT: show trong khoảng 16–48h.
     *
     * <p>**Kỳ vọng:** 200 OK, không ném `SHOW_URGENT_MIN` / `SHOW_URGENT_MAX`.
     */
    @PostMapping("/booking/dancer/price/urgent-valid")
    @Operation(
            summary = "Test HAPPY CASE – Dancer URGENT (show trong khoảng 16–48h)",
            description =
                    """
            Dựng request URGENT với show sau 24h rồi gọi `getDancerBookingTotalPrice`.

            **Kỳ vọng:**
            - ✅ 200 OK
            - ❌ Không ném lỗi `SHOW_URGENT_MIN` / `SHOW_URGENT_MAX`
            """)
    @Transactional(readOnly = true)
    public ResponseEntity<TestResponse> testDancerUrgentValid() {
        Dancer dancer = dancerRepository.findAll().stream()
                .findFirst()
                .orElseThrow(() -> new ApplicationException(ErrorConstant.DANCER_NOT_FOUND));

        LocalDateTime now = LocalDateTime.now(VN_ZONE).plusHours(24);
        LocalDate bookingDate = now.toLocalDate();
        LocalTime start = now.toLocalTime();
        LocalTime end = start.plusHours(2);

        var request = DancerBookingPriceRequest.builder()
                .dancerId(dancer.getId())
                .bookingDate(bookingDate)
                .startTime(start)
                .endTime(end)
                .bookingNature("URGENT")
                .build();

        var totalPrice = bookingService.getDancerBookingTotalPrice(request);

        return ResponseEntity.ok(TestResponse.builder()
                .message("HAPPY CASE DANCER URGENT: Show trong khoảng 16–48h. Validation thời gian PASSED.")
                .totalPrice(totalPrice)
                .build());
    }

    /**
     * 1.B.4. BAD CASE - Dancer URGENT: show < 16h.
     *
     * <p>**Kỳ vọng:** Ném lỗi `SHOW_URGENT_MIN`.
     */
    @PostMapping("/booking/dancer/price/urgent-too-soon")
    @Operation(
            summary = "BAD CASE – Dancer URGENT (show < 16h)",
            description =
                    """
            Dựng request URGENT với show chỉ sau 8h rồi gọi `getDancerBookingTotalPrice`.

            **Kỳ vọng:**
            - ❌ Ném lỗi `SHOW_URGENT_MIN`
            """)
    @Transactional(readOnly = true)
    public ResponseEntity<TestResponse> testDancerUrgentTooSoon() {
        Dancer dancer = dancerRepository.findAll().stream()
                .findFirst()
                .orElseThrow(() -> new ApplicationException(ErrorConstant.DANCER_NOT_FOUND));

        LocalDateTime now = LocalDateTime.now(VN_ZONE).plusHours(8);
        LocalDate bookingDate = now.toLocalDate();
        LocalTime start = now.toLocalTime();
        LocalTime end = start.plusHours(2);

        var request = DancerBookingPriceRequest.builder()
                .dancerId(dancer.getId())
                .bookingDate(bookingDate)
                .startTime(start)
                .endTime(end)
                .bookingNature("URGENT")
                .build();

        bookingService.getDancerBookingTotalPrice(request);

        return ResponseEntity.ok(TestResponse.builder()
                .message("EXPECTED ERROR nhưng không nhận được. Vui lòng kiểm tra lại logic SHOW_URGENT_MIN.")
                .build());
    }

    /**
     * 1.B.5. BAD CASE - Dancer URGENT: show > 48h.
     *
     * <p>**Kỳ vọng:** Ném lỗi `SHOW_URGENT_MAX`.
     */
    @PostMapping("/booking/dancer/price/urgent-too-late")
    @Operation(
            summary = "BAD CASE – Dancer URGENT (show > 48h)",
            description =
                    """
            Dựng request URGENT với show sau 60h rồi gọi `getDancerBookingTotalPrice`.

            **Kỳ vọng:**
            - ❌ Ném lỗi `SHOW_URGENT_MAX`
            """)
    @Transactional(readOnly = true)
    public ResponseEntity<TestResponse> testDancerUrgentTooLate() {
        Dancer dancer = dancerRepository.findAll().stream()
                .findFirst()
                .orElseThrow(() -> new ApplicationException(ErrorConstant.DANCER_NOT_FOUND));

        LocalDateTime now = LocalDateTime.now(VN_ZONE).plusHours(60);
        LocalDate bookingDate = now.toLocalDate();
        LocalTime start = now.toLocalTime();
        LocalTime end = start.plusHours(2);

        var request = DancerBookingPriceRequest.builder()
                .dancerId(dancer.getId())
                .bookingDate(bookingDate)
                .startTime(start)
                .endTime(end)
                .bookingNature("URGENT")
                .build();

        bookingService.getDancerBookingTotalPrice(request);

        return ResponseEntity.ok(TestResponse.builder()
                .message("EXPECTED ERROR nhưng không nhận được. Vui lòng kiểm tra lại logic SHOW_URGENT_MAX.")
                .build());
    }

    /**
     * 1.B.6. BAD CASE - Dancer: bookingDate trong quá khứ.
     *
     * <p>**Kỳ vọng:** Ném lỗi `BOOKING_DATE_IN_PAST`.
     */
    @PostMapping("/booking/dancer/price/past-date")
    @Operation(
            summary = "BAD CASE – Dancer (bookingDate trong quá khứ)",
            description =
                    """
            Dựng request với `bookingDate` = hôm qua, `startTime` = 20:00, `endTime` = 22:00.

            **Kỳ vọng:**
            - ❌ Ném lỗi `BOOKING_DATE_IN_PAST`
            """)
    @Transactional(readOnly = true)
    public ResponseEntity<TestResponse> testDancerBookingDateInPast() {
        Dancer dancer = dancerRepository.findAll().stream()
                .findFirst()
                .orElseThrow(() -> new ApplicationException(ErrorConstant.DANCER_NOT_FOUND));

        LocalDate today = LocalDate.now(VN_ZONE);
        LocalDate bookingDate = today.minusDays(1); // quá khứ
        LocalTime start = LocalTime.of(20, 0);
        LocalTime end = LocalTime.of(22, 0);

        var request = DancerBookingPriceRequest.builder()
                .dancerId(dancer.getId())
                .bookingDate(bookingDate)
                .startTime(start)
                .endTime(end)
                .bookingNature("STANDARD")
                .build();

        bookingService.getDancerBookingTotalPrice(request);

        return ResponseEntity.ok(TestResponse.builder()
                .message("EXPECTED ERROR nhưng không nhận được. Vui lòng kiểm tra lại logic BOOKING_DATE_IN_PAST.")
                .build());
    }

    // ---------- 1.C. SAMPLE BOOKING DATA (PENDING) ĐỂ TEST FLOW TRONG BOOKING CONTROLLER ----------

    /**
     * 1.1. Tạo booking mẫu cho CHOREOGRAPHER (PENDING) để test Booking Controller.
     *
     * <p>**Mục đích:**
     * <ul>
     *   <li>Tạo nhanh 1 booking CHOREOGRAPHER ở trạng thái PENDING để test các API:</li>
     *   <li>- `POST /booking/choreographer` (flow tạo booking thực tế)</li>
     *   <li>- `GET  /booking/{bookingId}` (xem chi tiết booking)</li>
     *   <li>- `PATCH /booking/choreographer/status` (chuyển trạng thái ACCEPTED/ACTIVATE/COMPLETED)</li>
     *   <li>- `PATCH /booking/cancel` (hủy booking khi đang PENDING)</li>
     * </ul>
     *
     * <p>**Bad case có thể test được:**
     * <ul>
     *   <li>Hủy booking khi đã chuyển sang ACCEPTED/ACTIVATE/COMPLETED (Booking Controller sẽ reject).</li>
     *   <li>Cập nhật status sai flow (ví dụ: từ PENDING → COMPLETED thẳng, hoặc từ COMPLETED quay lại PENDING).</li>
     *   <li>Kiểm tra booking limit khi gọi `PATCH /booking/choreographer/status` với status = BOOKING_ACCEPTED.</li>
     * </ul>
     *
     * <p>**Cách dùng nhanh trên Swagger:**
     * <ol>
     *   <li>Gọi API này → lấy `booking.id` trong response.</li>
     *   <li>Dùng `booking.id` đó để test các API trong `BookingController`.</li>
     * </ol>
     */
    @PostMapping("/booking/choreographer/sample")
    @Operation(
            summary = "Tạo booking CHOREOGRAPHER mẫu (PENDING) để test Booking Controller",
            description =
                    """
            Tạo nhanh 1 booking CHOREOGRAPHER ở trạng thái `BOOKING_PENDING` với 1 buổi `TrainingSession`.

            **Request Body (CreateChoreographerBookingRequest):**
            - `choreographerId`: ID user của biên đạo (bắt buộc)
            - `scheduledTime`: Thời điểm buổi học đầu tiên (format: `dd-MM-yyyy HH:mm:ss`, giờ Việt Nam)
            - `durationMinutes`: Thời lượng buổi học (phút) - optional, default = 60

            **Response:**
            - `booking`: Thông tin booking đầy đủ (BookingResponse)
            - `session`: Thông tin session đầu tiên
            - `message`: Hướng dẫn tiếp theo để test Booking Controller.
            """)
    @Transactional
    public ResponseEntity<TestResponse> createChoreographerBooking(
            @Valid @RequestBody CreateChoreographerBookingRequest request) {
        Choreography choreography = choreographyRepository
                .findByUserId(request.getChoreographerId())
                .orElseThrow(() -> new ApplicationException(ErrorConstant.USER_NOT_FOUND));

        User customer = userRepository.findAll().stream()
                .filter(u -> u.getRoles().stream().anyMatch(r -> r.getName() == RoleEnum.USER))
                .findFirst()
                .orElseThrow(() -> new ApplicationException(ErrorConstant.USER_NOT_FOUND));

        LocalDateTime scheduledTime = parseVNTime(request.getScheduledTime());

        // Chọn 1 area bất kỳ để tránh violate FK (chỉ dùng cho mục đích test)
        var area = areaRepository.findAll().stream()
                .findFirst()
                .orElseThrow(() -> new ApplicationException(ErrorConstant.AREA_NOT_FOUND));

        Booking booking = Booking.builder()
                .address("Test Address")
                .detail("Test booking for time validation")
                .bookingDate(Instant.now())
                .area(area)
                .customer(customer)
                .choreography(choreography)
                .status(statusHelperService.get(StatusEnum.BOOKING_PENDING))
                .previousStatus(statusHelperService.get(StatusEnum.BOOKING_PENDING))
                .price(java.math.BigDecimal.valueOf(1000000))
                .basePrice(java.math.BigDecimal.valueOf(800000))
                .platformFee(java.math.BigDecimal.valueOf(200000))
                .build();

        TrainingSession session = TrainingSession.builder()
                .scheduledTime(scheduledTime)
                .durationMinutes(request.getDurationMinutes() != null ? request.getDurationMinutes() : 60)
                .choreography(choreography)
                .booking(booking)
                .sessionNo(1)
                .status(statusHelperService.get(StatusEnum.SESSION_NOT_STARTED))
                .choreographerChecked(false)
                .customerChecked(false)
                .build();

        booking.setTrainingSessions(java.util.Set.of(session));
        booking.setNumberOfTrainingSessions(1);

        Booking saved = bookingRepository.save(booking);

        return ResponseEntity.ok(TestResponse.builder()
                .message(
                        "Đã tạo booking CHOREOGRAPHER mẫu (PENDING) thành công. "
                                + "Dùng bookingId này để gọi các API trong Booking Controller (GET /booking/{id}, PATCH /booking/choreographer/status, PATCH /booking/cancel, ...)")
                .booking(BookingResponse.convert(saved))
                .session(new TrainingSessionResponse().convertToTrainingSession(session))
                .build());
    }

    /**
     * 1.2. Tạo booking mẫu cho DANCER (PENDING) để test Booking Controller.
     *
     * <p>**Mục đích:**
     * <ul>
     *   <li>Tạo nhanh 1 booking DANCER ở trạng thái PENDING để test các API:</li>
     *   <li>- `POST /booking/dancers` (flow tạo booking nhóm nhảy thực tế)</li>
     *   <li>- `GET  /booking/{bookingId}` (xem chi tiết booking)</li>
     *   <li>- `PATCH /booking/dancer/accept` (dancer accept + assign crew)</li>
     *   <li>- `PATCH /booking/cancel` (hủy booking khi đang PENDING)</li>
     * </ul>
     *
     * <p>**Bad case có thể test được:**
     * <ul>
     *   <li>Customer hủy booking khi đang ở các trạng thái khác PENDING (Booking Controller sẽ reject).</li>
     *   <li>Dancer accept booking khi crew đã full 3 booking active, hoặc trùng lịch (logic trong service).</li>
     *   <li>Kiểm tra booking limit cho dancer khi accept booking.</li>
     * </ul>
     *
     * <p>**Cách dùng nhanh trên Swagger:**
     * <ol>
     *   <li>Gọi API này → lấy `booking.id` trong response.</li>
     *   <li>Dùng `booking.id` đó để test các API trong `BookingController` dành cho DANCER.</li>
     * </ol>
     */
    @PostMapping("/booking/dancer/sample")
    @Operation(
            summary = "Tạo booking DANCER mẫu (PENDING) để test Booking Controller",
            description =
                    """
            Tạo nhanh 1 booking DANCER ở trạng thái `BOOKING_PENDING` với startTime/endTime theo giờ Việt Nam.

            **Request Body (CreateDancerBookingRequest):**
            - `dancerId`: ID user của nhóm nhảy (bắt buộc)
            - `startTime`: Thời gian bắt đầu show (format: `dd-MM-yyyy HH:mm:ss`, giờ Việt Nam)
            - `endTime`: Thời gian kết thúc show (format: `dd-MM-yyyy HH:mm:ss`, giờ Việt Nam)

            **Response:**
            - `booking`: Thông tin booking đầy đủ (BookingResponse)
            - `message`: Hướng dẫn tiếp theo để test Booking Controller.
            """)
    @Transactional
    public ResponseEntity<TestResponse> createDancerBooking(@Valid @RequestBody CreateDancerBookingRequest request) {
        Dancer dancer = dancerRepository
                .findByUserId(request.getDancerId())
                .orElseThrow(() -> new ApplicationException(ErrorConstant.USER_NOT_FOUND));

        User customer = userRepository.findAll().stream()
                .filter(u -> u.getRoles().stream().anyMatch(r -> r.getName() == RoleEnum.USER))
                .findFirst()
                .orElseThrow(() -> new ApplicationException(ErrorConstant.USER_NOT_FOUND));

        var area = areaRepository.findAll().stream()
                .findFirst()
                .orElseThrow(() -> new ApplicationException(ErrorConstant.AREA_NOT_FOUND));

        Instant startTime = toUTCInstant(parseVNTime(request.getStartTime()));
        Instant endTime = toUTCInstant(parseVNTime(request.getEndTime()));

        Booking booking = Booking.builder()
                .address("Test Address")
                .detail("Test dancer booking for time validation")
                .bookingDate(Instant.now())
                .area(area)
                .customer(customer)
                .dancer(dancer)
                .startTime(startTime)
                .endTime(endTime)
                .status(statusHelperService.get(StatusEnum.BOOKING_PENDING))
                .previousStatus(statusHelperService.get(StatusEnum.BOOKING_PENDING))
                .price(java.math.BigDecimal.valueOf(1000000))
                .basePrice(java.math.BigDecimal.valueOf(800000))
                .platformFee(java.math.BigDecimal.valueOf(200000))
                .build();

        Booking saved = bookingRepository.save(booking);

        return ResponseEntity.ok(TestResponse.builder()
                .message(
                        "Đã tạo booking DANCER mẫu (PENDING) thành công. "
                                + "Dùng bookingId này để test các API trong Booking Controller (GET /booking/{id}, PATCH /booking/dancer/accept, PATCH /booking/cancel, ...)")
                .booking(BookingResponse.convert(saved))
                .build());
    }

    // ==================== 2. FORCE STATUS & TIME ====================

    /**
     * 2.1. Ép trạng thái booking (bỏ qua flow & quyền) để dựng nhanh các case cho Booking Controller.
     *
     * <p>**Mục đích:**
     * <ul>
     *   <li>Dễ dàng đưa 1 booking vào trạng thái bất kỳ (`BOOKING_PENDING`, `BOOKING_ACCEPTED`,
     *   `BOOKING_ACTIVATE`, `BOOKING_COMPLETED`, `BOOKING_CANCELLED`, ...).</li>
     *   <li>Phục vụ test các bad case của Booking Controller, ví dụ:</li>
     *   <li>- Customer cố cancel booking khi đã ACTIVATE/COMPLETED.</li>
     *   <li>- Cố xác nhận hoàn thành khi booking chưa ACTIVATE.</li>
     *   <li>- Cố chuyển status sai flow.</li>
     * </ul>
     *
     * <p>**Lưu ý:**
     * <ul>
     *   <li>API này chỉ dùng trong môi trường test/dev, vì bypass toàn bộ business rule & security.</li>
     *   <li>Service Booking Controller sẽ vẫn kiểm tra hợp lệ khi bạn gọi các API chính thức.</li>
     * </ul>
     */
    @PostMapping("/booking/{bookingId}/force-status")
    @Operation(
            summary = "Ép trạng thái booking để test các flow & bad case của Booking Controller",
            description =
                    """
            **Query Parameters:**
            - `bookingId`: ID booking cần ép trạng thái.
            - `statusName`: Tên enum trạng thái, ví dụ:
              - `BOOKING_PENDING`
              - `BOOKING_ACCEPTED`
              - `BOOKING_ACTIVATE`
              - `BOOKING_COMPLETED`
              - `BOOKING_CANCELLED`

            API sẽ set cả `status` và `previousStatus` = trạng thái được chọn (đơn giản cho mục đích test).

            **Ví dụ bad case có thể dựng nhanh:**
            - Set booking sang `BOOKING_COMPLETED` rồi gọi `PATCH /booking/cancel` → kỳ vọng bị từ chối.
            - Set booking sang `BOOKING_ACTIVATE` rồi gọi `POST /booking/confirm-completion` nhiều lần.
            """)
    @Transactional
    public ResponseEntity<TestResponse> forceBookingStatus(
            @PathVariable Long bookingId, @RequestParam String statusName) {
        Booking booking = bookingRepository
                .findBookingById(bookingId)
                .orElseThrow(() -> new ApplicationException(ErrorConstant.BOOKING_NOT_FOUND));

        StatusEnum statusEnum;
        try {
            statusEnum = StatusEnum.valueOf(statusName);
        } catch (IllegalArgumentException ex) {
            throw new ApplicationException(ErrorConstant.BOOKING_STATUS_INVALID);
        }

        var status = statusHelperService.get(statusEnum);
        booking.setStatus(status);
        booking.setPreviousStatus(status);

        bookingRepository.save(booking);

        return ResponseEntity.ok(TestResponse.builder()
                .message("Đã force trạng thái booking sang: " + statusEnum.name()
                        + ". Bây giờ có thể dùng booking này để test các API Booking Controller.")
                .booking(BookingResponse.convert(booking))
                .build());
    }

    /**
     * 2.2. Dịch chuyển startTime/endTime của booking DANCER để test validation thời gian.
     *
     * <p>**Mục đích:**
     * <ul>
     *   <li>Dịch chuyển đồng thời `startTime` và `endTime` lên/xuống X giờ (tính theo giờ Việt Nam).</li>
     *   <li>Test các rule trong Booking Controller, ví dụ:</li>
     *   <li>- `bookingDate` + `startTime` không được trong quá khứ.</li>
     *   <li>- Thời gian đặt trước tối thiểu cho `STANDARD` / `URGENT` booking.</li>
     * </ul>
     *
     * <p>**Cách dùng:**
     * <ol>
     *   <li>Dùng API 1.2 để tạo booking DANCER mẫu.</li>
     *   <li>Dùng API này để đẩy thời gian show vào quá khứ / tương lai.</li>
     *   <li>Sau đó gọi lại các API trong Booking Controller (ví dụ tạo mới / validate) để xem hệ thống xử lý.</li>
     * </ol>
     */
    @PostMapping("/booking/{bookingId}/shift-event-time")
    @Operation(
            summary = "Dịch chuyển startTime/endTime của booking DANCER để test validation thời gian",
            description =
                    """
            **Query Parameters:**
            - `bookingId`: ID booking DANCER cần chỉnh thời gian.
            - `hours`: Số giờ cần dịch chuyển:
              - `> 0`: Dời thời gian show về tương lai X giờ.
              - `< 0`: Dời thời gian show về quá khứ X giờ.

            API sẽ:
            - Convert `startTime` và `endTime` sang giờ Việt Nam.
            - Cộng/trừ `hours`.
            - Lưu lại dưới dạng UTC (Instant) như cũ.

            **Ví dụ:**
            - `hours = -5`: đưa show về 5 giờ trước → test case "show đã qua nhưng booking vẫn đang PENDING/ACTIVATE".
            - `hours = 10`: đưa show lên 10 giờ sau → test các rule đặt gấp/đặt sớm.
            """)
    @Transactional
    public ResponseEntity<TestResponse> shiftDancerEventTime(@PathVariable Long bookingId, @RequestParam int hours) {
        Booking booking = bookingRepository
                .findBookingById(bookingId)
                .orElseThrow(() -> new ApplicationException(ErrorConstant.BOOKING_NOT_FOUND));

        if (booking.getDancer() == null) {
            throw new ApplicationException(ErrorConstant.DANCER_NOT_FOUND);
        }
        if (booking.getStartTime() == null || booking.getEndTime() == null) {
            throw new ApplicationException(ErrorConstant.INVALID_DATE);
        }

        LocalDateTime startVN = LocalDateTime.ofInstant(booking.getStartTime(), VN_ZONE);
        LocalDateTime endVN = LocalDateTime.ofInstant(booking.getEndTime(), VN_ZONE);

        LocalDateTime newStartVN = startVN.plus(hours, ChronoUnit.HOURS);
        LocalDateTime newEndVN = endVN.plus(hours, ChronoUnit.HOURS);

        booking.setStartTime(toUTCInstant(newStartVN));
        booking.setEndTime(toUTCInstant(newEndVN));

        bookingRepository.save(booking);

        return ResponseEntity.ok(TestResponse.builder()
                .message("Đã dịch chuyển thời gian show của booking DANCER " + bookingId + " thêm " + hours
                        + " giờ (theo giờ Việt Nam).")
                .booking(BookingResponse.convert(booking))
                .build());
    }

    // ==================== 3. GET INFO SAU KHI TEST ====================

    /**
     * 3.1. Get booking info sau khi test (wrapper đơn giản, dễ xem trên Swagger).
     *
     * <p>Dùng để:
     * <ul>
     *   <li>Xem lại booking sau khi đã dùng các API test ở trên.</li>
     *   <li>So sánh trạng thái/thời gian trước & sau khi gọi API Booking Controller.</li>
     * </ul>
     */
    @GetMapping("/booking/{bookingId}")
    @Operation(
            summary = "Xem thông tin booking sau khi test",
            description =
                    """
            Lấy thông tin booking theo `bookingId` dưới dạng `TestResponse` (bọc `BookingResponse` + message).

            Thích hợp để:
            - Kiểm tra nhanh dữ liệu sau khi:
              - Tạo booking mẫu (1.1 / 1.2)
              - Force trạng thái (2.1)
              - Dịch chuyển thời gian (2.2)
              - Gọi các API chính trong `BookingController`.
            """)
    public ResponseEntity<TestResponse> getBookingInfo(@PathVariable Long bookingId) {
        Booking booking = bookingRepository
                .findBookingById(bookingId)
                .orElseThrow(() -> new ApplicationException(ErrorConstant.BOOKING_NOT_FOUND));

        return ResponseEntity.ok(TestResponse.builder()
                .message("Thông tin booking ID: " + bookingId)
                .booking(BookingResponse.convert(booking))
                .build());
    }

    /**
     * 3.2. Get session info sau khi test (dành cho booking CHOREOGRAPHER).
     *
     * <p>Dùng để:
     * <ul>
     *   <li>Xem lại `TrainingSession` sau khi chỉnh `scheduledTime` hoặc sau khi flow booking chạy.</li>
     * </ul>
     */
    @GetMapping("/session/{sessionId}")
    @Operation(
            summary = "Xem thông tin training session sau khi test",
            description =
                    """
            Lấy thông tin `TrainingSession` (buổi học) theo `sessionId`.

            Phù hợp để:
            - Kiểm tra lịch tập của booking CHOREOGRAPHER mẫu (tạo từ API 1.1).
            - Kết hợp với Booking Controller để xem các thay đổi sau từng bước flow.
            """)
    public ResponseEntity<TestResponse> getSessionInfo(@PathVariable Long sessionId) {
        TrainingSession session = trainingSessionRepository
                .findTrainingSessionById(sessionId)
                .orElseThrow(() -> new ApplicationException(ErrorConstant.SESSION_NOT_FOUND));

        return ResponseEntity.ok(TestResponse.builder()
                .message("Thông tin session ID: " + sessionId)
                .session(new TrainingSessionResponse().convertToTrainingSession(session))
                .build());
    }
}
