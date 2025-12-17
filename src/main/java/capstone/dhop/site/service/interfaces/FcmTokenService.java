package capstone.dhop.site.service.interfaces;

import capstone.dhop.site.dto.request.fcm.FcmTokenRequest;

public interface FcmTokenService {
    /**
     * Register or update FCM token for current user
     */
    void registerToken(FcmTokenRequest request);

    /**
     * Remove FCM token for current user
     */
    void removeToken(String token);
}
