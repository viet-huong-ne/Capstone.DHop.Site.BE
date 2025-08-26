package capstone.dhop.site.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import capstone.dhop.site.dto.request.AuthRequest;
import capstone.dhop.site.dto.request.IntrospectRequest;
import capstone.dhop.site.dto.request.DeviceIdRequest;
import capstone.dhop.site.dto.request.RefreshTokenRequest;
import capstone.dhop.site.dto.response.AuthResponse;
import capstone.dhop.site.dto.response.IntrospectResponse;
import capstone.dhop.site.exception.ApplicationException;
import capstone.dhop.site.exception.ErrorConstant;
import capstone.dhop.site.service.AuthService;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthService authService;

    @PostMapping("/login")
    public ResponseEntity<AuthResponse> login(@RequestBody AuthRequest request, HttpServletResponse response) {
        return setUpCookieForRefreshToken(response, authService.login(request));
    }

    @PostMapping("/introspect")
    public ResponseEntity<IntrospectResponse> introspect(@RequestBody IntrospectRequest request) {
        return ResponseEntity.ok(authService.introspect(request));
    }

    @PostMapping("/refresh")
    public ResponseEntity<AuthResponse> refresh(
            @CookieValue(value = "refresh", required = false) String refreshToken, @RequestBody DeviceIdRequest request, HttpServletResponse response)
            throws Exception {
        if (refreshToken == null) {
            throw new ApplicationException(ErrorConstant.INVALID_TOKEN);
        }
        RefreshTokenRequest refreshTokenRequest =
                RefreshTokenRequest.builder().token(refreshToken).deviceId(request.getDeviceId()).build();
        return setUpCookieForRefreshToken(response, authService.refreshToken(refreshTokenRequest));
    }

    @PostMapping("/logout")
    public ResponseEntity<Void> logout(
            @CookieValue("refresh") String refreshToken,
            @RequestBody DeviceIdRequest request,
            HttpServletResponse response) {

        authService.logout(refreshToken, request.getDeviceId());

        // clear refresh token cookie
        addCookie(response, "", 0);

        return ResponseEntity.noContent().build();
    }

    @PostMapping("/register")
    public ResponseEntity<AuthResponse> register(@RequestBody AuthRequest request, HttpServletResponse response) {
        return setUpCookieForRefreshToken(response, authService.register(request));
    }

    // ================= Helper =================

    private ResponseEntity<AuthResponse> setUpCookieForRefreshToken(
            HttpServletResponse response, AuthResponse authResponse) {
        addCookie(response, authResponse.getRefreshToken(), 7 * 24 * 60 * 60); // 7 ngày
        return ResponseEntity.ok(AuthResponse.builder()
                .accessToken(authResponse.getAccessToken())
                .deviceId(authResponse.getDeviceId())
                .build());
    }

    private void addCookie(HttpServletResponse response, String value, int maxAge) {
        String cookie =
                String.format("%s=%s; Max-Age=%d; Path=/; HttpOnly; Secure; SameSite=Strict", "refresh", value, maxAge);
        response.addHeader("Set-Cookie", cookie);
    }
}
