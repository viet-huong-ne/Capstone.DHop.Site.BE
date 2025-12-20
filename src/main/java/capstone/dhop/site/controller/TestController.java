package capstone.dhop.site.controller;

import capstone.dhop.site.cronjob.BookingActivationScheduler;
import capstone.dhop.site.cronjob.BookingScheduler;
import capstone.dhop.site.cronjob.ChoreographerBookingReminderScheduler;
import capstone.dhop.site.cronjob.DancerBookingWorkDoneScheduler;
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
import capstone.dhop.site.repository.BookingRepository;
import capstone.dhop.site.repository.ChoreographyRepository;
import capstone.dhop.site.repository.DancerRepository;
import capstone.dhop.site.repository.TrainingSessionRepository;
import capstone.dhop.site.repository.UserRepository;
import capstone.dhop.site.service.interfaces.StatusHelperService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/test")
@Tag(name = "Test Controller - Time Validation Testing")
@Slf4j
public class TestController {

    private final BookingRepository bookingRepository;
    private final TrainingSessionRepository trainingSessionRepository;
    private final StatusHelperService statusHelperService;
    private final BookingScheduler bookingScheduler;
    private final ChoreographerBookingReminderScheduler choreographerBookingReminderScheduler;
    private final BookingActivationScheduler bookingActivationScheduler;
    private final DancerBookingWorkDoneScheduler dancerBookingWorkDoneScheduler;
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

    // ==================== SET TIME FOR BOOKING ====================

    /**
     * 1.1. Set bookingDate - Test auto-cancel PENDING sau 12h
     * Test case: Set bookingDate = X giờ trước → Trigger scheduler → Booking → CANCELLED + refund
     * Dành cho: Choreographer + Dancer booking
     *
     * @param bookingId ID của booking cần set
     * @param hours Số giờ trước hiện tại (mặc định 13 giờ để test auto-cancel sau 12h)
     */
    @PostMapping("/booking/{bookingId}/set-booking-date")
    @Operation(
            summary =
                    "Set bookingDate để test auto-cancel PENDING sau 12h (Choreographer + Dancer). Tự động tính: NOW() - hours")
    @Transactional
    public ResponseEntity<TestResponse> setBookingDate(
            @PathVariable Long bookingId, @RequestParam(defaultValue = "13") int hours) {
        Booking booking = bookingRepository
                .findBookingById(bookingId)
                .orElseThrow(() -> new ApplicationException(ErrorConstant.BOOKING_NOT_FOUND));

        // Tự động tính: NOW() - hours (VN time)
        LocalDateTime now = LocalDateTime.now(VN_ZONE);
        LocalDateTime targetTime = now.minusHours(hours);
        Instant utcInstant = toUTCInstant(targetTime);

        booking.setBookingDate(utcInstant);
        bookingRepository.save(booking);

        String vnTimeStr = targetTime.format(VN_FORMATTER);
        return ResponseEntity.ok(TestResponse.builder()
                .message("Đã set bookingDate thành công. Thời gian: " + vnTimeStr
                        + " (" + hours + " giờ trước hiện tại: " + now.format(VN_FORMATTER) + "). "
                        + "Test case: Auto-cancel PENDING sau 12h")
                .booking(BookingResponse.convert(booking))
                .build());
    }

    /**
     * 1.2. Set activatedAt - Test dancer auto-inactivate ACTIVATE sau 18h
     * Test case: Set activatedAt = X giờ trước → Trigger scheduler → Booking → INACTIVATE + refund
     * Dành cho: Dancer booking
     *
     * @param bookingId ID của booking cần set
     * @param hours Số giờ trước hiện tại (mặc định 19 giờ để test auto-inactivate sau 18h)
     */
    @PostMapping("/booking/{bookingId}/set-activated-at")
    @Operation(summary = "Set activatedAt để test dancer auto-inactivate ACTIVATE sau 18h. Tự động tính: NOW() - hours")
    @Transactional
    public ResponseEntity<TestResponse> setActivatedAt(
            @PathVariable Long bookingId, @RequestParam(defaultValue = "19") int hours) {
        Booking booking = bookingRepository
                .findBookingById(bookingId)
                .orElseThrow(() -> new ApplicationException(ErrorConstant.BOOKING_NOT_FOUND));

        // Validation: Booking phải có dancer
        if (booking.getDancer() == null) {
            throw new ApplicationException(ErrorConstant.DANCER_NOT_FOUND);
        }

        // Validation: Booking status phải là ACTIVATE
        if (booking.getStatus() == null
                || !StatusEnum.BOOKING_ACTIVATE
                        .getName()
                        .equals(booking.getStatus().getStatusName())) {
            throw new ApplicationException(ErrorConstant.BOOKING_STATUS_INVALID);
        }

        // Tự động tính: NOW() - hours (VN time)
        LocalDateTime now = LocalDateTime.now(VN_ZONE);
        LocalDateTime targetTime = now.minusHours(hours);
        Instant utcInstant = toUTCInstant(targetTime);

        booking.setActivatedAt(utcInstant);
        bookingRepository.save(booking);

        String vnTimeStr = targetTime.format(VN_FORMATTER);
        return ResponseEntity.ok(TestResponse.builder()
                .message("Đã set activatedAt thành công. Thời gian: " + vnTimeStr
                        + " (" + hours + " giờ trước hiện tại: " + now.format(VN_FORMATTER) + "). "
                        + "Test case: Dancer auto-inactivate ACTIVATE sau 18h")
                .booking(BookingResponse.convert(booking))
                .build());
    }

    /**
     * 1.3. Set updatedAt - Test dancer auto-complete WORK_DONE sau 12h
     * Test case: Set updatedAt = X giờ trước, status = WORK_DONE → Trigger scheduler → Booking → COMPLETE
     * Dành cho: Dancer booking
     *
     * @param bookingId ID của booking cần set
     * @param hours Số giờ trước hiện tại (mặc định 13 giờ để test auto-complete sau 12h)
     */
    @PostMapping("/booking/{bookingId}/set-updated-at")
    @Operation(summary = "Set updatedAt để test dancer auto-complete WORK_DONE sau 12h. Tự động tính: NOW() - hours")
    @Transactional
    public ResponseEntity<TestResponse> setUpdatedAt(
            @PathVariable Long bookingId, @RequestParam(defaultValue = "13") int hours) {
        Booking booking = bookingRepository
                .findBookingById(bookingId)
                .orElseThrow(() -> new ApplicationException(ErrorConstant.BOOKING_NOT_FOUND));

        // Validation: Booking phải có dancer
        if (booking.getDancer() == null) {
            throw new ApplicationException(ErrorConstant.DANCER_NOT_FOUND);
        }

        // Validation: Booking status phải là WORK_DONE
        if (booking.getStatus() == null
                || !StatusEnum.BOOKING_WORK_DONE
                        .getName()
                        .equals(booking.getStatus().getStatusName())) {
            throw new ApplicationException(ErrorConstant.BOOKING_STATUS_INVALID);
        }

        // Tự động tính: NOW() - hours (VN time)
        LocalDateTime now = LocalDateTime.now(VN_ZONE);
        LocalDateTime targetTime = now.minusHours(hours);
        Instant utcInstant = toUTCInstant(targetTime);

        // Sử dụng native query để set updated_at trực tiếp
        bookingRepository.updateUpdatedAt(bookingId, utcInstant);
        booking = bookingRepository.findBookingById(bookingId).orElse(booking);

        String vnTimeStr = targetTime.format(VN_FORMATTER);
        return ResponseEntity.ok(TestResponse.builder()
                .message("Đã set updatedAt thành công. Thời gian: " + vnTimeStr
                        + " (" + hours + " giờ trước hiện tại: " + now.format(VN_FORMATTER) + "). "
                        + "Test case: Dancer auto-complete WORK_DONE sau 12h")
                .booking(BookingResponse.convert(booking))
                .build());
    }

    // ==================== SET TIME FOR SESSION ====================

    /**
     * 2.1. Set scheduledTime - Test validation 48h, check-in validation, session auto-status
     * Test cases:
     * - hours > 0: Set = X giờ nữa (tương lai) → Test validation 48h khi accept booking, check-in validation
     * - hours < 0: Set = X giờ trước (quá khứ) → Test session auto-status (ABSENT/STARTED)
     * Dành cho: Choreographer booking
     *
     * @param sessionId ID của session cần set
     * @param hours Số giờ (dương = tương lai, âm = quá khứ). Mặc định 2 giờ (tương lai)
     */
    @PostMapping("/session/{sessionId}/set-scheduled-time")
    @Operation(
            summary =
                    "Set scheduledTime để test validation 48h, check-in, session auto-status. Tự động tính: NOW() + hours (nếu hours > 0) hoặc NOW() - hours (nếu hours < 0)")
    @Transactional
    public ResponseEntity<TestResponse> setScheduledTime(
            @PathVariable Long sessionId, @RequestParam(defaultValue = "2") int hours) {
        TrainingSession session = trainingSessionRepository
                .findTrainingSessionById(sessionId)
                .orElseThrow(() -> new ApplicationException(ErrorConstant.SESSION_NOT_FOUND));

        // Tự động tính: NOW() + hours (nếu hours > 0) hoặc NOW() - hours (nếu hours < 0)
        LocalDateTime now = LocalDateTime.now(VN_ZONE);
        LocalDateTime targetTime = hours >= 0
                ? now.plusHours(hours) // Tương lai
                : now.minusHours(Math.abs(hours)); // Quá khứ

        session.setScheduledTime(targetTime);
        trainingSessionRepository.save(session);

        String vnTimeStr = targetTime.format(VN_FORMATTER);
        String direction = hours >= 0 ? "sau" : "trước";
        String testCases = hours >= 0
                ? "Validation 48h khi accept booking, check-in validation"
                : "Session auto-status (ABSENT/STARTED)";

        return ResponseEntity.ok(TestResponse.builder()
                .message("Đã set scheduledTime thành công. Thời gian: " + vnTimeStr
                        + " (" + Math.abs(hours) + " giờ " + direction + " hiện tại: " + now.format(VN_FORMATTER)
                        + "). "
                        + "Test cases: " + testCases)
                .session(new TrainingSessionResponse().convertToTrainingSession(session))
                .build());
    }

    // ==================== TRIGGER SCHEDULERS ====================

    /**
     * 3.1. Trigger auto-cancel scheduler - Test auto-cancel PENDING sau 12h
     * Dành cho: Choreographer + Dancer booking
     */
    @PostMapping("/scheduler/auto-cancel")
    @Operation(summary = "Trigger auto-cancel scheduler - Test auto-cancel PENDING sau 12h (Choreographer + Dancer)")
    @Transactional
    public ResponseEntity<TestResponse> triggerAutoCancel() {
        List<Booking> beforeBookings =
                bookingRepository.findAllPendingBefore(Instant.now().minus(12, java.time.temporal.ChronoUnit.HOURS));

        bookingScheduler.autoCancelUnconfirmedBookings();

        List<Booking> afterBookings =
                bookingRepository.findAllPendingBefore(Instant.now().minus(12, java.time.temporal.ChronoUnit.HOURS));
        List<Long> cancelledIds = new ArrayList<>();
        for (Booking b : beforeBookings) {
            if (!afterBookings.contains(b)) {
                cancelledIds.add(b.getId());
            }
        }

        return ResponseEntity.ok(TestResponse.builder()
                .message("Đã trigger auto-cancel scheduler. Số lượng bookings đã cancel: " + cancelledIds.size())
                .count(cancelledIds.size())
                .affectedIds(cancelledIds)
                .build());
    }

    /**
     * 3.2. Trigger reminder scheduler - Test nhắc nhở trước session (24h, 12h, 6h, 1h)
     * Dành cho: Choreographer booking
     */
    @PostMapping("/scheduler/choreographer-reminder")
    @Operation(summary = "Trigger reminder scheduler - Test nhắc nhở trước session (24h, 12h, 6h, 1h) - Choreographer")
    @Transactional
    public ResponseEntity<TestResponse> triggerChoreographerReminder() {
        choreographerBookingReminderScheduler.sendChoreographerBookingReminders();

        return ResponseEntity.ok(TestResponse.builder()
                .message("Đã trigger choreographer reminder scheduler. Kiểm tra notifications đã được gửi.")
                .build());
    }

    /**
     * 3.3. Trigger dancer auto-inactivate scheduler - Test dancer auto-inactivate ACTIVATE sau 18h
     * Dành cho: Dancer booking
     */
    @PostMapping("/scheduler/dancer-auto-inactivate")
    @Operation(summary = "Trigger dancer auto-inactivate scheduler - Test auto-inactivate ACTIVATE sau 18h - Dancer")
    @Transactional
    public ResponseEntity<TestResponse> triggerDancerAutoInactivate() {
        bookingActivationScheduler.autoCancelExpiredActivatedBookings();

        return ResponseEntity.ok(TestResponse.builder()
                .message("Đã trigger dancer auto-inactivate scheduler. Kiểm tra bookings đã chuyển sang INACTIVATE.")
                .build());
    }

    /**
     * 3.4. Trigger dancer auto-complete scheduler - Test dancer auto-complete WORK_DONE sau 12h
     * Dành cho: Dancer booking
     */
    @PostMapping("/scheduler/dancer-auto-complete")
    @Operation(summary = "Trigger dancer auto-complete scheduler - Test auto-complete WORK_DONE sau 12h - Dancer")
    @Transactional
    public ResponseEntity<TestResponse> triggerDancerAutoComplete() {
        dancerBookingWorkDoneScheduler.autoCompleteWorkDone();

        return ResponseEntity.ok(TestResponse.builder()
                .message("Đã trigger dancer auto-complete scheduler. Kiểm tra bookings đã chuyển sang COMPLETE.")
                .build());
    }

    // ==================== CREATE SAMPLE DATA ====================

    /**
     * 4.1. Tạo choreographer booking mẫu để test
     * Dành cho: Choreographer booking
     */
    @PostMapping("/create-choreographer-booking")
    @Operation(summary = "Tạo choreographer booking mẫu để test")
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

        Booking booking = Booking.builder()
                .address("Test Address")
                .detail("Test booking for time validation")
                .bookingDate(Instant.now())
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
                .booking(booking)
                .choreography(choreography)
                .sessionNo(1)
                .status(statusHelperService.get(StatusEnum.SESSION_NOT_STARTED))
                .choreographerChecked(false)
                .customerChecked(false)
                .build();

        booking.setTrainingSessions(java.util.Set.of(session));
        booking.setNumberOfTrainingSessions(1);

        Booking saved = bookingRepository.save(booking);

        return ResponseEntity.ok(TestResponse.builder()
                .message("Đã tạo choreographer booking mẫu thành công. Booking ID: " + saved.getId())
                .booking(BookingResponse.convert(saved))
                .build());
    }

    /**
     * 4.2. Tạo dancer booking mẫu để test
     * Dành cho: Dancer booking
     */
    @PostMapping("/create-dancer-booking")
    @Operation(summary = "Tạo dancer booking mẫu để test")
    @Transactional
    public ResponseEntity<TestResponse> createDancerBooking(@Valid @RequestBody CreateDancerBookingRequest request) {
        Dancer dancer = dancerRepository
                .findByUserId(request.getDancerId())
                .orElseThrow(() -> new ApplicationException(ErrorConstant.USER_NOT_FOUND));

        User customer = userRepository.findAll().stream()
                .filter(u -> u.getRoles().stream().anyMatch(r -> r.getName() == RoleEnum.USER))
                .findFirst()
                .orElseThrow(() -> new ApplicationException(ErrorConstant.USER_NOT_FOUND));

        Instant startTime = toUTCInstant(parseVNTime(request.getStartTime()));
        Instant endTime = toUTCInstant(parseVNTime(request.getEndTime()));

        Booking booking = Booking.builder()
                .address("Test Address")
                .detail("Test dancer booking for time validation")
                .bookingDate(Instant.now())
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
                .message("Đã tạo dancer booking mẫu thành công. Booking ID: " + saved.getId())
                .booking(BookingResponse.convert(saved))
                .build());
    }

    // ==================== GET INFO ====================

    /**
     * 5.1. Get booking info sau khi test
     */
    @GetMapping("/booking/{bookingId}")
    @Operation(summary = "Xem thông tin booking sau khi test")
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
     * 5.2. Get session info sau khi test
     */
    @GetMapping("/session/{sessionId}")
    @Operation(summary = "Xem thông tin session sau khi test")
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
