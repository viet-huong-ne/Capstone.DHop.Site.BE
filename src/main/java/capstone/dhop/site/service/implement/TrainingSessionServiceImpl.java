package capstone.dhop.site.service.implement;

import capstone.dhop.site.exception.ApplicationException;
import capstone.dhop.site.exception.ErrorConstant;
import capstone.dhop.site.model.TrainingSession;
import capstone.dhop.site.model.User;
import capstone.dhop.site.model.enums.StatusEnum;
import capstone.dhop.site.repository.TrainingSessionRepository;
import capstone.dhop.site.repository.UserRepository;
import capstone.dhop.site.service.interfaces.AuthService;
import capstone.dhop.site.service.interfaces.StatusHelperService;
import capstone.dhop.site.service.interfaces.TrainingSessionService;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
@Slf4j(topic = "Training Session Service")
public class TrainingSessionServiceImpl implements TrainingSessionService {
    private final AuthService authService;
    private final TrainingSessionRepository trainingSessionRepository;
    private final UserRepository userRepository;
    private final StatusHelperService statusHelperService;

    @Transactional
    @Override
    public void checkIn(Long sessionId, Long userId) {
        String userUUID = SecurityContextHolder.getContext().getAuthentication().getName();
        User choreographer = userRepository
                .findByUserUUID(userUUID)
                .orElseThrow(() -> new ApplicationException(ErrorConstant.USER_NOT_FOUND));
        User user = userRepository
                .findById(userId)
                .orElseThrow(() -> new ApplicationException(ErrorConstant.USER_NOT_FOUND));
        TrainingSession session = trainingSessionRepository
                .findById(sessionId)
                .orElseThrow(() -> new ApplicationException(ErrorConstant.SESSION_NOT_FOUND));
        if (session.getBooking().getCustomer().equals(user)
                && session.getBooking().getChoreography().getUser().equals(choreographer)) {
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

            trainingSessionRepository.save(session);
        } else {
            throw new ApplicationException(ErrorConstant.UNAUTHORIZED);
        }
    }
}
