package capstone.dhop.site.controller;

import capstone.dhop.site.dto.request.AuthRequest;
import capstone.dhop.site.dto.request.LogoutRequest;
import capstone.dhop.site.dto.request.RefreshTokenRequest;
import capstone.dhop.site.dto.response.AuthResponse;
import capstone.dhop.site.service.AuthService;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import static capstone.dhop.site.constant.ApplicationConstant.AuthConstant.MAX_AGE;
import static capstone.dhop.site.constant.ApplicationConstant.TokenConstant.REFRESH_TOKEN_TYPE;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthService authService;

    @PostMapping("/login")
    public ResponseEntity<AuthResponse> login(@RequestBody AuthRequest request, HttpServletResponse response) {
        return setUpCookieForRefreshToken(response, authService.login(request));
    }

    @PostMapping("/refresh")
    public ResponseEntity<AuthResponse> refresh
            (
                    @CookieValue(REFRESH_TOKEN_TYPE) String refreshToken,
                    HttpServletResponse response
            ) throws Exception {
        RefreshTokenRequest request = RefreshTokenRequest.builder().token(refreshToken).build();

        return setUpCookieForRefreshToken(response, authService.refreshToken(request));
    }


    @PostMapping("/logout")
    public ResponseEntity<Void> logout(@CookieValue(REFRESH_TOKEN_TYPE) String refreshToken, @RequestBody LogoutRequest deviceId, HttpServletResponse response) {
        authService.logout(refreshToken, deviceId.getDeviceId());

        addCookie(response, "", 0);

        return ResponseEntity.noContent().build();
    }

    private ResponseEntity<AuthResponse> setUpCookieForRefreshToken(HttpServletResponse response, AuthResponse authResponse) {
        addCookie(response, authResponse.getRefreshToken(), MAX_AGE);

        return ResponseEntity.ok(AuthResponse.builder().accessToken(authResponse.getAccessToken()).deviceId(authResponse.getDeviceId()).build());
    }

    private void addCookie(HttpServletResponse response, String value, int maxAge) {
        String cookie = String.format("%s=%s; Max-Age=%d; Path=/api/auth; HttpOnly; Secure; SameSite=Strict", REFRESH_TOKEN_TYPE, value, maxAge);
        response.addHeader("Set-Cookie", cookie);
    }

}
