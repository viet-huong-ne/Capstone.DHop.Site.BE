package capstone.dhop.site.service.implement;

import capstone.dhop.site.dto.ResponseData;
import capstone.dhop.site.dto.request.*;
import capstone.dhop.site.dto.response.AuthResponse;
import capstone.dhop.site.dto.response.ForgotPasswordResponse;
import capstone.dhop.site.exception.ApplicationException;
import capstone.dhop.site.exception.ErrorConstant;
import capstone.dhop.site.model.Role;
import capstone.dhop.site.model.Status;
import capstone.dhop.site.model.User;
import capstone.dhop.site.model.enums.StatusEnum;
import capstone.dhop.site.repository.UserRepository;
import capstone.dhop.site.service.interfaces.*;
import com.nimbusds.jose.JOSEException;
import com.nimbusds.jwt.JWTClaimsSet;
import java.text.ParseException;
import java.util.Map;
import java.util.Set;
import lombok.RequiredArgsConstructor;
import lombok.experimental.NonFinal;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
@Slf4j(topic = "Auth Service")
public class AuthServiceImpl implements AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final TokenService tokenService;
    private final OtpService otpService;
    private final RoleService roleService;
    private final StatusHelperService statusHelperService;
    private final MailService mailService;

    @NonFinal
    @Value("${dhop.site.validDuration}")
    private long VALID_DURATION;

    @NonFinal
    @Value("${dhop.site.refreshableDuration}")
    private long REFRESHABLE_DURATION;

    @NonFinal
    @Value("${dhop.site.resetDuration}")
    private long RESET_DURATION;

    @Override
    public AuthResponse login(AuthRequest request) {
        User user = userRepository
                .findByEmail(request.getEmail())
                .orElseThrow(() -> new ApplicationException(ErrorConstant.EMAIL_NOT_FOUND));
        boolean authenticated = passwordEncoder.matches(request.getPassword(), user.getPassword());

        if (!authenticated) {
            throw new ApplicationException(ErrorConstant.PASSWORD_NOT_MATCH);
        }

        if (!user.isActive()) {
            throw new ApplicationException(ErrorConstant.USER_NOT_ACTIVE);
        }

        String accessToken = tokenService.generateToken(user, VALID_DURATION, false);
        String refreshToken = tokenService.generateToken(user, REFRESHABLE_DURATION, true);

        log.info("User {} login successfully", user.getEmail());

        return AuthResponse.builder()
                .accessToken(accessToken)
                .refreshToken(refreshToken)
                .build();
    }

    @Override
    public AuthResponse refreshToken(TokenRequest request) throws ParseException, JOSEException {
        var signedJWT = tokenService.verifyToken(request.getToken(), REFRESHABLE_DURATION, true);

        var user = userRepository
                .findByUserUUID(signedJWT.getSubject())
                .orElseThrow(() -> new ApplicationException(ErrorConstant.EMAIL_NOT_FOUND));

        var accessToken = tokenService.generateToken(user, VALID_DURATION, false);
        var refreshToken = tokenService.generateToken(user, REFRESHABLE_DURATION, true);

        return AuthResponse.builder()
                .accessToken(accessToken)
                .refreshToken(refreshToken)
                .build();
    }

    @Override
    public ResponseData register(RegisterRequest request) {
        Role role = roleService.findRoleByName(request.getRole());

        Status status = statusHelperService.get(StatusEnum.USER_INACTIVE);

        User user = userRepository
                .findByEmail(request.getEmail())
                .orElseGet(() -> userRepository.save(capstone.dhop.site.model.User.builder()
                        .email(request.getEmail())
                        .name(request.getName())
                        .password(passwordEncoder.encode(request.getPassword()))
                        .roles(Set.of(role))
                        .active(false)
                        .status(status)
                        .build()));

        if (user.isActive()) {
            throw new ApplicationException(ErrorConstant.ACCOUNT_ALREADY_ACTIVE);
        }

        EmailRequest emailRequest = EmailRequest.builder()
                .to(user.getEmail())
                .subject("Xác nhận tài khoản")
                .template("email")
                .variables(Map.of(
                        "name", user.getEmail(),
                        "OTP", otpService.generateOTP(user.getEmail()),
                        "OTP_EXPIRATION_MINUTES", 5))
                .build();

        mailService.sendEmail(emailRequest);

        return ResponseData.builder()
                .code(HttpStatus.OK.value())
                .message("Đăng ký thành công, vui lòng xác nhận OTP được gửi đến email của bạn")
                .build();
    }

    @Override
    public AuthResponse verifyOtpThenActiveUser(OtpRequest request) {

        User user = userRepository
                .findByEmail(request.getEmail())
                .orElseThrow(() -> new ApplicationException(ErrorConstant.EMAIL_NOT_FOUND));

        otpService.validateOtp(user.getEmail(), request.getOtp());

        Status status = statusHelperService.get(StatusEnum.USER_ACTIVE);

        user.setActive(true);
        user.setStatus(status);

        userRepository.save(user);

        String accessToken = tokenService.generateToken(user, VALID_DURATION, false);
        String refreshToken = tokenService.generateToken(user, REFRESHABLE_DURATION, true);

        return AuthResponse.builder()
                .accessToken(accessToken)
                .refreshToken(refreshToken)
                .build();
    }

    @Override
    public ResponseData forgotPassword(ForgotPasswordRequest request) {
        User user = userRepository
                .findByEmail(request.getEmail())
                .orElseThrow(() -> new ApplicationException(ErrorConstant.EMAIL_NOT_FOUND));

        log.info("{} quên mật khẩu rồi sir", request);

        EmailRequest emailRequest = EmailRequest.builder()
                .to(user.getEmail())
                .subject("Đặt lại mật khẩu")
                .template("email")
                .variables(Map.of(
                        "name", user.getEmail(),
                        "OTP", otpService.generateOTP(user.getEmail()),
                        "OTP_EXPIRATION_MINUTES", 5))
                .build();

        mailService.sendEmail(emailRequest);

        return ResponseData.builder()
                .code(HttpStatus.OK.value())
                .message("Gửi mail đặt lại mật khẩu thành công, vui lòng xác nhận OTP bằng được gửi đến email của bạn")
                .build();
    }

    @Override
    public ForgotPasswordResponse verifyForgotPasswordOtp(OtpRequest request) {
        otpService.validateOtp(request.getEmail(), request.getOtp());

        User user = userRepository
                .findByEmail(request.getEmail())
                .orElseThrow(() -> new ApplicationException(ErrorConstant.EMAIL_NOT_FOUND));

        log.info("OTP for forgot password verified successfully for user {}", user.getEmail());

        String resetToken = tokenService.generateToken(user, RESET_DURATION, false);

        return ForgotPasswordResponse.builder().resetToken(resetToken).build();
    }

    @Override
    public AuthResponse resetPassword(ResetPasswordRequest request) throws ParseException, JOSEException {
        JWTClaimsSet claimsSet = tokenService.verifyToken(request.getToken(), RESET_DURATION, false);

        User user = userRepository
                .findByUserUUID(claimsSet.getSubject())
                .orElseThrow(() -> new ApplicationException(ErrorConstant.USER_NOT_FOUND));

        user.setPassword(passwordEncoder.encode(request.getNewPassword()));
        userRepository.save(user);

        String accessToken = tokenService.generateToken(user, VALID_DURATION, false);
        String refreshToken = tokenService.generateToken(user, REFRESHABLE_DURATION, true);

        return AuthResponse.builder()
                .accessToken(accessToken)
                .refreshToken(refreshToken)
                .build();
    }

    @Override
    public ResponseData resendOtp(ForgotPasswordRequest request) {
        User user = userRepository
                .findByEmail(request.getEmail())
                .orElseThrow(() -> new ApplicationException(ErrorConstant.EMAIL_NOT_FOUND));

        EmailRequest emailRequest = EmailRequest.builder()
                .to(user.getEmail())
                .subject("Xác nhận tài khoản")
                .template("email")
                .variables(Map.of(
                        "name", user.getEmail(),
                        "OTP", otpService.generateOTP(user.getEmail()),
                        "OTP_EXPIRATION_MINUTES", 5))
                .build();

        mailService.sendEmail(emailRequest);

        return ResponseData.builder()
                .code(HttpStatus.OK.value())
                .message("Gửi lại OTP thành công, vui lòng xác nhận OTP được gửi đến email của bạn")
                .build();
    }
}
