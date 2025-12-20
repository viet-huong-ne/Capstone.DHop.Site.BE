package capstone.dhop.site.service.implement;

import static capstone.dhop.site.model.enums.NotificationEventEnum.CHECK_IN_COMPLETED;

import capstone.dhop.site.dto.request.training.TrainingSessionRequest;
import capstone.dhop.site.dto.response.training.TrainingSessionResponse;
import capstone.dhop.site.event.NotificationEvent;
import capstone.dhop.site.exception.ApplicationException;
import capstone.dhop.site.exception.ErrorConstant;
import capstone.dhop.site.mapper.NotificationMapper;
import capstone.dhop.site.model.*;
import capstone.dhop.site.model.enums.NotificationEventEnum;
import capstone.dhop.site.model.enums.StatusEnum;
import capstone.dhop.site.model.enums.WalletTransactionType;
import capstone.dhop.site.repository.BookingRepository;
import capstone.dhop.site.repository.TrainingSessionRepository;
import capstone.dhop.site.repository.UserRepository;
import capstone.dhop.site.service.interfaces.AuthService;
import capstone.dhop.site.service.interfaces.BookingPayoutService;
import capstone.dhop.site.service.interfaces.StatusHelperService;
import capstone.dhop.site.service.interfaces.TrainingSessionService;
import capstone.dhop.site.util.DateTimeUtils;
import jakarta.transaction.Transactional;
import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZonedDateTime;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
@Slf4j(topic = "Training Session Service")
class TrainingSessionServiceImpl implements TrainingSessionService {
    private final AuthService authService;
    private final TrainingSessionRepository trainingSessionRepository;
    private final UserRepository userRepository;
    private final StatusHelperService statusHelperService;
    private final BookingRepository bookingRepository;
    private final BookingPayoutService bookingPayoutService;
    private final ApplicationEventPublisher applicationEventPublisher;

    @Transactional
    @Override
    public String checkIn(Long sessionId, Long userId) {
        NotificationEvent event = null;
        User choreographer = authService.getCurrentUser();
        User user = userRepository
                .findById(userId)
                .orElseThrow(() -> new ApplicationException(ErrorConstant.USER_NOT_FOUND));
        TrainingSession session = trainingSessionRepository
                .findById(sessionId)
                .orElseThrow(() -> new ApplicationException(ErrorConstant.SESSION_NOT_FOUND));

        log.info("=== CHECK-IN PROCESS START ===");
        log.info(
                "Session ID: {}, User ID: {}, Booking ID: {}",
                sessionId,
                userId,
                session.getBooking().getId());
        log.info("Current Session Status: {}", session.getStatus().getStatusName());
        log.info(
                "Customer Checked: {}, Choreographer Checked: {}",
                session.getCustomerChecked(),
                session.getChoreographerChecked());

        // Xác định vai trò
        boolean isCustomer = session.getBooking().getCustomer().equals(user);
        boolean isChoreographer = session.getChoreography().getUser().equals(choreographer);

        if (!isCustomer && !isChoreographer) {
            throw new ApplicationException(ErrorConstant.UNAUTHORIZED);
        }

        log.info("User Role - IsCustomer: {}, IsChoreographer: {}", isCustomer, isChoreographer);

        // Validation: Check-in chỉ được phép trong khoảng -30 phút trước giờ bắt đầu và +30 phút sau giờ kết thúc
        if (session.getScheduledTime() != null) {
            LocalDateTime now = LocalDateTime.now(DateTimeUtils.VN_ZONE);
            LocalDateTime scheduledTime = session.getScheduledTime();
            LocalDateTime checkInStart = scheduledTime.minusMinutes(30);
            // Tính thời gian kết thúc = scheduledTime + durationMinutes, sau đó +30 phút
            LocalDateTime sessionEndTime = scheduledTime.plusMinutes(session.getDurationMinutes());
            LocalDateTime checkInEnd = sessionEndTime.plusMinutes(30);

            log.info(
                    "Scheduled Time: {}, End Time: {}, Current Time: {}, Check-in Window: {} - {}",
                    scheduledTime,
                    sessionEndTime,
                    now,
                    checkInStart,
                    checkInEnd);

            if (now.isBefore(checkInStart) || now.isAfter(checkInEnd)) {
                throw new ApplicationException(ErrorConstant.CHECK_IN_TIME_INVALID);
            }
        }

        // Đánh dấu check-in
        if (isCustomer) {
            if (session.getCustomerChecked()) {
                throw new ApplicationException(ErrorConstant.CUSTOMER_CHECKED_IN);
            }
            session.setCustomerChecked(true);
            log.info("✅ Customer check-in completed");
        }

        if (isChoreographer) {
            if (session.getChoreographerChecked()) {
                throw new ApplicationException(ErrorConstant.CHOREOGRAPHER_CHECKED_IN);
            }
            session.setChoreographerChecked(true);
            log.info("✅ Choreographer check-in completed");

            // ====== LOGIC ĐẶC BIỆT CHO CHOREOGRAPHER BOOKING ======
            // Khi biên đạo quét QR check-in của khách hàng → tự động chuyển status sang SUCCESSFUL
            if (session.getBooking().getChoreography() != null) {
                // Tự động coi customer đã check-in (vì biên đạo đã xác nhận có mặt khách hàng)
                session.setCustomerChecked(true);

                String oldStatus = session.getStatus().getStatusName();
                session.setStatus(statusHelperService.get(StatusEnum.SESSION_SUCCESSFUL));
                log.info(
                        "🎉 Choreographer checked in customer's QR! Session status changed: {} → {} (Choreographer booking)",
                        oldStatus,
                        session.getStatus().getStatusName());
                log.info("   → Customer automatically marked as checked-in by provider");
            }
            String customerUUID = session.getBooking().getCustomer().getUserUUID();
            event = new NotificationEvent(
                    this,
                    customerUUID,
                    CHECK_IN_COMPLETED,
                    NotificationMapper.choreographerCheckIn(
                            customerUUID, session.getBooking().getId()));
        }

        // ====== LOGIC CHO DANCER BOOKING (vẫn cần cả 2 check-in) ======
        // Chỉ áp dụng cho Dancer booking (không phải Choreographer booking)
        if (session.getBooking().getChoreography() == null
                && session.getBooking().getDancer() != null) {
            // Dancer booking: vẫn cần cả 2 check-in
            if (Boolean.TRUE.equals(session.getCustomerChecked())
                    && Boolean.TRUE.equals(session.getChoreographerChecked())) {
                String oldStatus = session.getStatus().getStatusName();
                session.setStatus(statusHelperService.get(StatusEnum.SESSION_SUCCESSFUL));
                log.info(
                        "🎉 Both users checked in! Session status changed: {} → {} (Dancer booking)",
                        oldStatus,
                        session.getStatus().getStatusName());
            } else {
                log.info(
                        "⏳ Waiting for other user. Customer: {}, Choreographer: {} (Dancer booking)",
                        session.getCustomerChecked(),
                        session.getChoreographerChecked());
            }
        }

        // Nếu booking thành công (tất cả sessions đã hoàn thành)
        // → đánh dấu booking COMPLETE và tự động xử lý thanh toán cho choreographer
        if (checkBookingSussessed(session.getBooking())) {
            Booking booking = session.getBooking();
            String oldBookingStatus = booking.getStatus().getStatusName();
            // Chỉ áp dụng auto payout cho booking có choreography (biên đạo)
            if (booking.getChoreography() != null) {
                booking.setStatus(statusHelperService.get(StatusEnum.BOOKING_COMPLETE));
                // Persist trạng thái hoàn thành trước khi thực hiện payout
                bookingRepository.save(booking);
                log.info(
                        "🎊 All sessions completed! Booking status changed: {} → {}",
                        oldBookingStatus,
                        booking.getStatus().getStatusName());
                log.info("Booking ID: {} is now COMPLETE", booking.getId());
                // Thực hiện chuyển tiền cho choreographer (auto, không cần API confirm completion)
                bookingPayoutService.payChoreographerForBooking(booking);
            }
        }
        trainingSessionRepository.save(session);
        log.info(
                "=== CHECK-IN PROCESS END === Session ID: {}, Final Status: {}",
                sessionId,
                session.getStatus().getStatusName());
        if (event != null) {
            applicationEventPublisher.publishEvent(event);
        }
        return "Check in completed";
    }

    @Override
    public void checkCountTrainingSession(Long bookingId) {
        int count = 0;
        Booking booking = bookingRepository
                .findBookingById(bookingId)
                .orElseThrow(() -> new ApplicationException(ErrorConstant.BOOKING_NOT_FOUND));

        for (TrainingSession t : booking.getTrainingSessions()) {
            if (t.getStatus().getStatusName().equals(StatusEnum.SESSION_CANCELLED.getName())) {
                count++;
            }
        }
        if (count == booking.getTrainingSessions().size()) {
            booking.setStatus(statusHelperService.get(StatusEnum.BOOKING_INCOMPLETE));

            Wallet customerWallet = booking.getCustomer().getWallet();
            BigDecimal bookingPrice = booking.getPrice();

            customerWallet.setBalance(customerWallet.getBalance().add(bookingPrice));
            customerWallet.createTransaction(
                    customerWallet,
                    null,
                    bookingPrice,
                    WalletTransactionType.REFUND,
                    "trả tiền booking bị huỷ",
                    statusHelperService.get(StatusEnum.WALLET_STATUS_BOOKING_RECEIVE));
            bookingRepository.save(booking);
            applicationEventPublisher.publishEvent(new NotificationEvent(
                    this,
                    booking.getCustomer().getUserUUID(),
                    NotificationEventEnum.REFUND_BOOKING_INACTIVATED,
                    NotificationMapper.refundForBookingCancelled(
                            booking.getId(), booking.getCustomer().getUserUUID())));
        }
    }

    private boolean checkBookingSussessed(Booking booking) {
        log.info("🔍 Checking if booking {} is successful (all sessions completed)", booking.getId());
        boolean checkBookingSussessed = true;
        Status status = statusHelperService.get(StatusEnum.SESSION_SUCCESSFUL);
        Status cancelledStatus = statusHelperService.get(StatusEnum.SESSION_CANCELLED);
        int totalSessions = booking.getTrainingSessions().size();
        int successfulSessions = 0;
        int cancelledSessions = 0;
        int otherSessions = 0;

        for (TrainingSession trainingSession : booking.getTrainingSessions()) {
            String sessionStatus = trainingSession.getStatus().getStatusName();
            // Bỏ qua các session đã bị hủy
            if (sessionStatus.equals(cancelledStatus.getStatusName())) {
                cancelledSessions++;
                log.info(
                        "   Session {} (No. {}) is CANCELLED, skipped",
                        trainingSession.getId(),
                        trainingSession.getSessionNo());
                continue;
            }
            if (sessionStatus.equals(status.getStatusName())) {
                successfulSessions++;
                log.info(
                        "   ✅ Session {} (No. {}) is SUCCESSFUL",
                        trainingSession.getId(),
                        trainingSession.getSessionNo());
            } else {
                otherSessions++;
                checkBookingSussessed = false;
                log.info(
                        "   ⚠️  Session {} (No. {}) status: {} (not SUCCESSFUL)",
                        trainingSession.getId(),
                        trainingSession.getSessionNo(),
                        sessionStatus);
            }
        }

        log.info(
                "Booking {} session summary - Total: {}, Successful: {}, Cancelled: {}, Other: {}",
                booking.getId(),
                totalSessions,
                successfulSessions,
                cancelledSessions,
                otherSessions);
        log.info("Booking {} is {} successful", booking.getId(), checkBookingSussessed ? "✅" : "❌ NOT");
        return checkBookingSussessed;
    }

    @Override
    public boolean checkSessionAvailable(Long choreographerId, List<TrainingSessionRequest> sessions) {
        List<TrainingSession> existingSessions =
                trainingSessionRepository.findActiveSessionsByChoreographer(choreographerId);
        List<TrainingSessionRequest> sortedRequests = sessions.stream()
                .sorted(Comparator.comparing(TrainingSessionRequest::getScheduledTime))
                .toList();
        for (TrainingSessionRequest req : sortedRequests) {
            LocalDateTime newStart = req.getScheduledTime();
            LocalDateTime newEnd = newStart.plus(req.getDurationMinutes(), ChronoUnit.MINUTES);

            for (TrainingSession existing : existingSessions) {
                LocalDateTime existStart = existing.getScheduledTime();
                LocalDateTime existEnd = existStart.plus(existing.getDurationMinutes(), ChronoUnit.MINUTES);

                boolean overlap = newStart.isBefore(existEnd) && newEnd.isAfter(existStart);
                if (overlap) {
                    return false;
                }
            }
        }
        return true;
    }

    @Override
    public TrainingSessionResponse updateDateTime(Long trainingSessionId, LocalDateTime date) {
        TrainingSession trainingSession = trainingSessionRepository
                .findById(trainingSessionId)
                .orElseThrow(() -> new ApplicationException(ErrorConstant.TRAINING_SESSION_NOT_FOUND));
        if (!trainingSession.getBooking().getStatus().getStatusName().equals(StatusEnum.BOOKING_PENDING)) {
            throw new ApplicationException(ErrorConstant.CAN_NOT_MODIFIED_DATE);
        }

        // Validation: scheduledTime mới không được trong quá khứ
        LocalDateTime now = LocalDateTime.now(DateTimeUtils.VN_ZONE);
        if (date.isBefore(now)) {
            throw new ApplicationException(ErrorConstant.BOOKING_DATE_IN_PAST);
        }

        List<TrainingSessionRequest> trainingSessionRequests = new ArrayList<>();
        trainingSessionRequests.add(TrainingSessionRequest.builder()
                .durationMinutes(trainingSession.getDurationMinutes())
                .scheduledTime(date)
                .build());
        if (!checkSessionAvailable(trainingSession.getChoreography().getUser().getId(), trainingSessionRequests)) {
            throw new ApplicationException(ErrorConstant.TRAINING_SESSION_UNAVAILABLE);
        }
        trainingSession.setScheduledTime(date);
        trainingSessionRepository.save(trainingSession);

        // ===== UPDATE PERFORMANCE_DATE NẾU CẦN =====
        Booking booking = trainingSession.getBooking();
        if (booking != null && booking.getChoreography() != null) {
            // Tìm training session sớm nhất của booking này
            List<TrainingSession> allSessions = booking.getTrainingSessions().stream()
                    .filter(s -> s.getScheduledTime() != null)
                    .sorted(Comparator.comparing(TrainingSession::getScheduledTime))
                    .toList();
            
            if (!allSessions.isEmpty()) {
                TrainingSession earliestSession = allSessions.get(0);
                LocalDate newPerformanceDate = earliestSession.getScheduledTime()
                        .atZone(DateTimeUtils.VN_ZONE)
                        .toLocalDate();
                
                // Update performance_date của booking
                booking.setPerformanceDate(newPerformanceDate);
                bookingRepository.save(booking);
            }
        }
        // ===========================================

        return new TrainingSessionResponse().convertToTrainingSession(trainingSession);
    }

    @Override
    public boolean checkDancerBookingAvailable(Long dancerId, Instant startTime, Instant endTime) {
        // Lấy tất cả các booking active của dancer (không bao gồm CANCELLED)
        List<Booking> activeBookings = bookingRepository.findActiveBookingsByDancerId(dancerId);

        // Kiểm tra xem có booking nào trùng thời gian không
        for (Booking existingBooking : activeBookings) {
            if (existingBooking.getStartTime() != null && existingBooking.getEndTime() != null) {
                // Kiểm tra overlap: startTime < existingEndTime && endTime > existingStartTime
                boolean timeOverlap = (startTime.isBefore(existingBooking.getEndTime())
                        && endTime.isAfter(existingBooking.getStartTime()));
                if (timeOverlap) {
                    return false; // Có conflict, không available
                }
            }
        }
        return true; // Không có conflict, available
    }

    @Override
    @Transactional
    public List<TrainingSessionResponse> updateStatusTrainingSession(List<Long> sessionIdList) {
        log.info("=== UPDATE SESSION STATUS START ===");
        log.info("Processing {} session(s)", sessionIdList.size());

        List<TrainingSessionResponse> updatedSessions = new ArrayList<>();
        List<TrainingSession> sessions = trainingSessionRepository.findAllById(sessionIdList);

        // Server đang chạy UTC nhưng app logic chạy theo giờ VN
        // NOW theo giờ VN
        Instant now = Instant.now(); // vẫn là now UTC

        for (TrainingSession session : sessions) {
            log.info("--- Processing Session ID: {} ---", session.getId());
            log.info(
                    "Session No: {}, Booking ID: {}",
                    session.getSessionNo(),
                    session.getBooking().getId());
            log.info("Current Status: {}", session.getStatus().getStatusName());
            log.info(
                    "Customer Checked: {}, Choreographer Checked: {}",
                    session.getCustomerChecked(),
                    session.getChoreographerChecked());

            // === Bỏ qua buổi bị cancel ===
            Status cancelled = statusHelperService.get(StatusEnum.SESSION_CANCELLED);
            if (session.getStatus().getStatusName().equals(cancelled.getStatusName())) {
                log.info("⏭️  Session {} is CANCELLED, skipping auto status update", session.getId());
                updatedSessions.add(new TrainingSessionResponse().convertToTrainingSession(session));
                continue;
            }

            // === Bỏ qua buổi đã hoàn thành (đã check-in đủ) ===
            Status successful = statusHelperService.get(StatusEnum.SESSION_SUCCESSFUL);
            if (session.getStatus().getStatusName().equals(successful.getStatusName())) {
                log.info(
                        "✅ Session {} is already SUCCESSFUL (both users checked in), skipping auto status update",
                        session.getId());
                log.info("   This prevents status from being reset to STARTED");
                updatedSessions.add(new TrainingSessionResponse().convertToTrainingSession(session));
                continue;
            }

            // ==================== CHUẨN HÓA START - END =====================
            // LocalDateTime trong DB chính là giờ VN → gán đúng timezone
            ZonedDateTime startVN = session.getScheduledTime().atZone(DateTimeUtils.VN_ZONE);
            ZonedDateTime endVN = startVN.plusMinutes(session.getDurationMinutes());

            Instant startInstant = startVN.toInstant();
            Instant endInstant = endVN.toInstant();

            boolean customerChecked = Boolean.TRUE.equals(session.getCustomerChecked());
            boolean choreographerChecked = Boolean.TRUE.equals(session.getChoreographerChecked());

            log.info(
                    "Session Time: {} - {} (Duration: {} minutes)",
                    startVN.toLocalDateTime(),
                    endVN.toLocalDateTime(),
                    session.getDurationMinutes());
            log.info("Current Time (UTC): {}", now);

            String oldStatus = session.getStatus().getStatusName();
            String newStatus = oldStatus;

            // =============== AUTO STATUS LOGIC ===================
            // Buổi đang diễn ra → STARTED
            if (now.isAfter(startInstant) && now.isBefore(endInstant)) {
                if (!session.getStatus().getStatusName().equals(StatusEnum.SESSION_STARTED.getName())) {
                    session.setStatus(statusHelperService.get(StatusEnum.SESSION_STARTED));
                    newStatus = session.getStatus().getStatusName();
                    log.info("🔄 Session is in progress. Status updated: {} → {}", oldStatus, newStatus);
                } else {
                    log.info("ℹ️  Session is in progress, status already STARTED");
                }
            }

            // Buổi đã kết thúc → ABSENT (chỉ nếu chưa có ai check-in)
            // Tính thời gian kết thúc check-in = endTime + 30 phút (nhất quán với logic check-in)
            Instant checkInEndInstant = endVN.plusMinutes(30).toInstant();

            if (now.isAfter(checkInEndInstant)) {
                if (!customerChecked && !choreographerChecked) {
                    session.setStatus(statusHelperService.get(StatusEnum.SESSION_ABSENT));
                    newStatus = session.getStatus().getStatusName();
                    log.info(
                            "❌ Session ended without check-in (after check-in window). Status updated: {} → {}",
                            oldStatus,
                            newStatus);
                } else {
                    log.info(
                            "ℹ️  Session ended. Check-in status - Customer: {}, Choreographer: {}",
                            customerChecked,
                            choreographerChecked);
                    if (customerChecked || choreographerChecked) {
                        log.info("   ⚠️  Partial check-in detected but session not marked as SUCCESSFUL");
                    }
                }
            }

            if (now.isBefore(startInstant)) {
                log.info("⏰ Session has not started yet");
            }

            trainingSessionRepository.save(session);
            TrainingSessionResponse response = new TrainingSessionResponse().convertToTrainingSession(session);
            updatedSessions.add(response);

            log.info("Final Status for Session {}: {}", session.getId(), response.getStatusCode());
            log.info("--- End Session ID: {} ---", session.getId());
        }

        log.info("=== UPDATE SESSION STATUS END === Processed {} session(s)", updatedSessions.size());
        return updatedSessions;
    }
}
