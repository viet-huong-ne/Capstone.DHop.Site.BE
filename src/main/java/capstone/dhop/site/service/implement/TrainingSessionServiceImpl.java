package capstone.dhop.site.service.implement;

import capstone.dhop.site.dto.request.training.TrainingSessionRequest;
import capstone.dhop.site.dto.request.training.TrainingSessionUpdateStatusRequest;
import capstone.dhop.site.dto.response.training.TrainingSessionResponse;
import capstone.dhop.site.dto.response.training.TrainingSessionUpdateStatusResponse;
import capstone.dhop.site.exception.ApplicationException;
import capstone.dhop.site.exception.ErrorConstant;
import capstone.dhop.site.model.*;
import capstone.dhop.site.model.enums.StatusEnum;
import capstone.dhop.site.model.enums.WalletTransactionType;
import capstone.dhop.site.repository.*;
import capstone.dhop.site.service.interfaces.AuthService;
import capstone.dhop.site.service.interfaces.StatusHelperService;
import capstone.dhop.site.service.interfaces.TrainingSessionService;
import capstone.dhop.site.service.interfaces.WalletService;
import jakarta.transaction.Transactional;
import java.math.BigDecimal;
import java.time.LocalDateTime;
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
    private final StatusRepository statusRepository;
    private final AuthService authService;
    private final TrainingSessionRepository trainingSessionRepository;
    private final UserRepository userRepository;
    private final StatusHelperService statusHelperService;
    private final BookingRepository bookingRepository;
    private final WalletService walletService;
    private final ChoreographyRepository choreographyRepository;

    @Transactional
    @Override
    public String checkIn(Long sessionId, Long userId) {
        User choreographer = authService.getCurrentUser();
        User user = userRepository
                .findUserById(userId)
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

        if (checkBookingSussessed(session.getBooking())) {
            session.getChoreography()
                    .getUser()
                    .getWallet()
                    .setBalance(choreographer
                            .getWallet()
                            .getBalance()
                            .add(session.getBooking().getPrice().multiply(BigDecimal.valueOf(0.8))));
            session.getBooking().setStatus(statusHelperService.get(StatusEnum.BOOKING_COMPLETE));
            Status successStatus = statusHelperService.get(StatusEnum.BOOKING_TRANSACTION_REFUNDED);
            WalletTransaction refundTransaction = WalletTransaction.builder()
                    .wallet(session.getChoreography().getUser().getWallet())
                    .booking(session.getBooking())
                    .type(WalletTransactionType.REFUND)
                    .amount(session.getBooking().getPrice().multiply(BigDecimal.valueOf(0.8)))
                    .description("Refund for booking completed")
                    .status(successStatus)
                    .build();

            session.getChoreography().getUser().getWallet().getTransactions().add(refundTransaction);
        }
        trainingSessionRepository.save(session);
        return "Check in completed";
    }

    private boolean checkBookingSussessed(Booking booking) {
        boolean checkBookingSussessed = true;
        Status status = statusHelperService.get(StatusEnum.SESSION_SUCCESSFUL);
        for (TrainingSession trainingSession : booking.getTrainingSessions()) {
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
    @Transactional
    public List<TrainingSessionUpdateStatusResponse> updateStatus(List<TrainingSessionUpdateStatusRequest> requests) { // <-- 1. Sửa thành List

        List<TrainingSessionUpdateStatusResponse> responses = new ArrayList<>();

        for (TrainingSessionUpdateStatusRequest request : requests) {

            TrainingSession trainingSession = trainingSessionRepository.findById(request.getTrainingSessionId())
                    .orElseThrow(() -> new ApplicationException(ErrorConstant.TRAINING_SESSION_NOT_FOUND));

            Status status = statusRepository
                    .findByStatusName(request.getStaus()) //
                    .orElseThrow(() -> new ApplicationException(ErrorConstant.STATUS_NOT_FOUND));

            trainingSession.setStatus(status);
            trainingSessionRepository.save(trainingSession);

            responses.add(TrainingSessionUpdateStatusResponse.builder()
                    .trainingSessionId(trainingSession.getId())
                    .staus(status.getStatusName()) // Sửa "staus" thành "status" cho nhất quán
                    .build());
        }

        return responses;
    }


}
