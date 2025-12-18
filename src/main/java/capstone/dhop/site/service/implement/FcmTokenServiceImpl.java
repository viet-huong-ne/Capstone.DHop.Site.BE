package capstone.dhop.site.service.implement;

import capstone.dhop.site.dto.request.fcm.FcmTokenRequest;
import capstone.dhop.site.exception.ApplicationException;
import capstone.dhop.site.exception.ErrorConstant;
import capstone.dhop.site.model.User;
import capstone.dhop.site.repository.UserRepository;
import capstone.dhop.site.service.interfaces.AuthService;
import capstone.dhop.site.service.interfaces.FcmTokenService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@Service
@RequiredArgsConstructor
class FcmTokenServiceImpl implements FcmTokenService {

    private final UserRepository userRepository;
    private final AuthService authService;

    @Override
    @Transactional
    public void registerToken(FcmTokenRequest request) {
        User currentUser = authService.getCurrentUser();
        if (currentUser == null) {
            throw new IllegalStateException("User not authenticated");
        }

        String token = request.getToken().trim();
        if (token.isEmpty()) {
            throw new IllegalArgumentException("FCM token cannot be empty");
        }

        // Check if token already exists for this user
        if (currentUser.getToken() == null || currentUser.getToken().isBlank()) {
            // Update existing token with new device info if provided
            currentUser.setToken(token);
            log.info("FCM token updated for user: {}", currentUser.getUserUUID());
        } else {
            // Check if token exists for another user (token reuse scenario)
            User tokenForOtherUser = userRepository
                    .findByFCMToken(token)
                    .orElseThrow(() -> new ApplicationException(ErrorConstant.USER_NOT_FOUND));
            if (tokenForOtherUser != null) {
                // Remove old token association
                tokenForOtherUser.setToken(null);
                userRepository.save(tokenForOtherUser);
                log.info("Removed FCM token from previous user association");
            }
            currentUser.setToken(token);
            userRepository.save(currentUser);
            log.info("FCM token registered for user: {}", currentUser.getUserUUID());
        }
    }

    @Override
    @Transactional
    public void removeToken(String token) {
        User currentUser = authService.getCurrentUser();
        if (currentUser == null) {
            throw new IllegalStateException("User not authenticated");
        }
        if (currentUser.getToken().equals(token)) {
            currentUser.setToken(null);
            userRepository.save(currentUser);
            log.info("FCM token removed for user: {}", currentUser.getUserUUID());
        } else {
            log.warn("FCM token not found for user: {}", currentUser.getUserUUID());
        }
    }
}
