package capstone.dhop.site.service.implement;

import capstone.dhop.site.dto.request.training.TrainingSessionRequest;
import capstone.dhop.site.dto.response.training.TrainingSessionResponse;
import capstone.dhop.site.exception.ApplicationException;
import capstone.dhop.site.exception.ErrorConstant;
import capstone.dhop.site.model.*;
import capstone.dhop.site.model.enums.StatusEnum;
import capstone.dhop.site.repository.BookingRepository;
import capstone.dhop.site.repository.TrainingSessionRepository;
import capstone.dhop.site.repository.UserRepository;
import capstone.dhop.site.service.interfaces.AuthService;
import capstone.dhop.site.service.interfaces.BookingPayoutService;
import capstone.dhop.site.service.interfaces.StatusHelperService;
import capstone.dhop.site.service.interfaces.TrainingSessionService;
import jakarta.transaction.Transactional;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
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

    @Transactional
    @Override
    public String checkIn(Long sessionId, Long userId) {
        User choreographer = authService.getCurrentUser();
        User user = userRepository
                .findById(userId)
                .orElseThrow(() -> new ApplicationException(ErrorConstant.USER_NOT_FOUND));
        TrainingSession session = trainingSessionRepository
                .findById(sessionId)
                .orElseThrow(() -> new ApplicationException(ErrorConstant.SESSION_NOT_FOUND));
        // Xác định vai trò
        boolean isCustomer = session.getBooking().getCustomer().equals(user);
        boolean isChoreographer = session.getChoreography().getUser().equals(choreographer);

        if (!isCustomer && !isChoreographer) {
            throw new ApplicationException(ErrorConstant.UNAUTHORIZED);
        }

        // Validation: Check-in chỉ được phép trong khoảng ±30 phút quanh scheduledTime
        if (session.getScheduledTime() != null) {
            LocalDateTime now = LocalDateTime.now(ZoneId.of("Asia/Ho_Chi_Minh"));
            LocalDateTime scheduledTime = session.getScheduledTime();
            LocalDateTime checkInStart = scheduledTime.minusMinutes(30);
            LocalDateTime checkInEnd = scheduledTime.plusMinutes(30);
            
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
        }

        if (isChoreographer) {
            if (session.getChoreographerChecked()) {
                throw new ApplicationException(ErrorConstant.CHOREOGRAPHER_CHECKED_IN);
            }
            session.setChoreographerChecked(true);
        }

        // Nếu cả 2 đã check-in → chuyển status sang COMPLETED
        if (Boolean.TRUE.equals(session.getCustomerChecked())
                && Boolean.TRUE.equals(session.getChoreographerChecked())) {
            session.setStatus(statusHelperService.get(StatusEnum.SESSION_SUCCESSFUL));
        }

        // Nếu booking thành công (tất cả sessions đã hoàn thành)
        // → đánh dấu booking COMPLETE và tự động xử lý thanh toán cho choreographer
        if (checkBookingSussessed(session.getBooking())) {
            Booking booking = session.getBooking();
            // Chỉ áp dụng auto payout cho booking có choreography (biên đạo)
            if (booking.getChoreography() != null) {
                booking.setStatus(statusHelperService.get(StatusEnum.BOOKING_COMPLETE));
                // Persist trạng thái hoàn thành trước khi thực hiện payout
                bookingRepository.save(booking);
                // Thực hiện chuyển tiền cho choreographer (auto, không cần API confirm completion)
                bookingPayoutService.payChoreographerForBooking(booking);
            }
        }
        trainingSessionRepository.save(session);
        return "Check in completed";
    }

    private boolean checkBookingSussessed(Booking booking) {
        boolean checkBookingSussessed = true;
        Status status = statusHelperService.get(StatusEnum.SESSION_SUCCESSFUL);
        Status cancelledStatus = statusHelperService.get(StatusEnum.SESSION_CANCELLED);
        for (TrainingSession trainingSession : booking.getTrainingSessions()) {
            // Bỏ qua các session đã bị hủy
            if (trainingSession.getStatus().getStatusName().equals(cancelledStatus.getStatusName())) {
                continue;
            }
            if (!trainingSession.getStatus().getStatusName().equals(status.getStatusName())) {
                checkBookingSussessed = false;
            }
        }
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
        LocalDateTime now = LocalDateTime.now(ZoneId.of("Asia/Ho_Chi_Minh"));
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

        List<TrainingSessionResponse> updatedSessions = new ArrayList<>();
        List<TrainingSession> sessions = trainingSessionRepository.findAllById(sessionIdList);

        // Server đang chạy UTC nhưng app logic chạy theo giờ VN
        ZoneId VN_ZONE = ZoneId.of("Asia/Ho_Chi_Minh");

        // NOW theo giờ VN
        Instant now = Instant.now(); // vẫn là now UTC

        for (TrainingSession session : sessions) {

            // === Bỏ qua buổi bị cancel ===
            Status cancelled = statusHelperService.get(StatusEnum.SESSION_CANCELLED);
            if (session.getStatus().getStatusName().equals(cancelled.getStatusName())) {
                updatedSessions.add(new TrainingSessionResponse().convertToTrainingSession(session));
                continue;
            }

            // ==================== CHUẨN HÓA START - END =====================
            // LocalDateTime trong DB chính là giờ VN → gán đúng timezone
            ZonedDateTime startVN = session.getScheduledTime().atZone(VN_ZONE);
            ZonedDateTime endVN = startVN.plusMinutes(session.getDurationMinutes());

            Instant startInstant = startVN.toInstant();
            Instant endInstant = endVN.toInstant();

            boolean customerChecked = Boolean.TRUE.equals(session.getCustomerChecked());
            boolean choreographerChecked = Boolean.TRUE.equals(session.getChoreographerChecked());

            // =============== AUTO STATUS LOGIC ===================
            // Buổi đang diễn ra → STARTED
            if (now.isAfter(startInstant) && now.isBefore(endInstant)) {
                if (!session.getStatus().getStatusName().equals(StatusEnum.SESSION_STARTED.getName())) {
                    session.setStatus(statusHelperService.get(StatusEnum.SESSION_STARTED));
                }
            }

            // Buổi đã kết thúc → ABSENT
            if (now.isAfter(endInstant)) {
                if (!customerChecked && !choreographerChecked) {
                    session.setStatus(statusHelperService.get(StatusEnum.SESSION_ABSENT));
                }
            }

            trainingSessionRepository.save(session);
            updatedSessions.add(new TrainingSessionResponse().convertToTrainingSession(session));
        }

        return updatedSessions;
    }
}
