package capstone.dhop.site.controller;

import capstone.dhop.site.dto.ResponseData;
import capstone.dhop.site.dto.request.auth.*;
import capstone.dhop.site.dto.request.auth.ChoreographerRegisterRequest;
import capstone.dhop.site.dto.response.auth.AuthResponse;
import capstone.dhop.site.dto.response.auth.ForgotPasswordResponse;
import capstone.dhop.site.service.interfaces.AuthService;
import com.nimbusds.jose.JOSEException;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import java.text.ParseException;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
@RequestMapping("/auth")
@Tag(name = "Auth Controller")
public class AuthController {

    private final AuthService authService;

    @PostMapping("/login")
    @Operation(summary = "Đăng nhập")
    public ResponseEntity<AuthResponse> login(@Valid @RequestBody AuthRequest request) {
        return ResponseEntity.ok(authService.login(request));
    }

    @PostMapping("/refresh")
    @Operation(summary = "Refresh lại token")
    public ResponseEntity<AuthResponse> refresh(@RequestBody TokenRequest request)
            throws ParseException, JOSEException {
        return ResponseEntity.ok(authService.refreshToken(request));
    }

    @PostMapping("/register")
    @Operation(summary = "Đăng ký")
    public ResponseEntity<ResponseData> register(@Valid @RequestBody RegisterRequest request) {
        return ResponseEntity.ok(authService.register(request));
    }

    @PostMapping("/verify-otp")
    @Operation(summary = "Xác thực OTP và kích hoạt tài khoản")
    public ResponseEntity<AuthResponse> verifyOtp(@RequestBody OtpRequest request) {
        return ResponseEntity.ok(authService.verifyOtpThenActiveUser(request));
    }

    @PostMapping("/forgot-password")
    @Operation(summary = "Yêu cầu đặt lại mật khẩu (gửi email)")
    public ResponseEntity<ResponseData> forgotPassword(@RequestBody ForgotPasswordRequest request) {
        return ResponseEntity.ok(authService.forgotPassword(request));
    }

    @PostMapping("/reset-password")
    @Operation(summary = "Đặt lại mật khẩu bằng token")
    public ResponseEntity<AuthResponse> resetPassword(@RequestBody ResetPasswordRequest request)
            throws ParseException, JOSEException {
        return ResponseEntity.ok(authService.resetPassword(request));
    }

    @PostMapping("/verify-reset-password")
    @Operation(summary = "Xác thực OTP để reset password")
    public ResponseEntity<ForgotPasswordResponse> verifyForgotPassword(@RequestBody OtpRequest request) {
        return ResponseEntity.ok(authService.verifyForgotPasswordOtp(request));
    }

    @PostMapping("/resend-otp")
    @Operation(summary = "Gửi lại OTP")
    public ResponseEntity<ResponseData> resendOTP(@RequestBody ForgotPasswordRequest request) {
        return ResponseEntity.ok(authService.resendOtp(request));
    }

    @PostMapping("/dancer")
    @PreAuthorize("hasRole('ROLE_DANCER')")
    @Operation(summary = "API for dancer fill information")
    public ResponseEntity<ResponseData> dancerFillInformation(@RequestBody DancerRegisterRequest request) {
        return ResponseEntity.ok(authService.dancerFillInformation(request));
    }

    @PostMapping("/choreographer")
    @Operation(summary = "API for choreographer fill information")
    public ResponseEntity<ResponseData> choreographerFillInformation(
            @RequestBody ChoreographerRegisterRequest request) {
        return ResponseEntity.ok(authService.choreographerFillInformation(request));
    }
}
