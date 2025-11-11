package capstone.dhop.site.service.implement;

import capstone.dhop.site.dto.ResponseData;
import capstone.dhop.site.dto.request.auth.*;
import capstone.dhop.site.dto.response.auth.AuthResponse;
import capstone.dhop.site.dto.response.auth.ForgotPasswordResponse;
import capstone.dhop.site.dto.response.auth.TokenPairResponse;
import capstone.dhop.site.event.UserLoginEvent;
import capstone.dhop.site.event.UserRegisterEvent;
import capstone.dhop.site.exception.ApplicationException;
import capstone.dhop.site.exception.ErrorConstant;
import capstone.dhop.site.model.*;
import capstone.dhop.site.model.enums.RoleEnum;
import capstone.dhop.site.model.enums.StatusEnum;
import capstone.dhop.site.repository.ChoreographyRepository;
import capstone.dhop.site.repository.DancerRepository;
import capstone.dhop.site.repository.UserRepository;
import capstone.dhop.site.service.interfaces.*;
import com.nimbusds.jose.JOSEException;
import com.nimbusds.jwt.JWTClaimsSet;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.experimental.NonFinal;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.text.ParseException;
import java.util.Map;
import java.util.Set;

@Service
@RequiredArgsConstructor
@Slf4j(topic = "Auth Service")
@Transactional(rollbackOn = {ApplicationException.class, Exception.class})
class AuthServiceImpl implements AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final TokenService tokenService;
    private final OtpService otpService;
    private final RoleService roleService;
    private final StatusHelperService statusHelperService;
    private final MailService mailService;
    private final AreaService areaService;
    private final DanceTypeService danceTypeService;
    private final DancerRepository dancerRepository;
    private final UserSubscriptionService userSubscriptionService;
    private final ChoreographyRepository choreographyRepository;
    private final ApplicationEventPublisher applicationEventPublisher;

    @NonFinal
    @Value("${dhop.site.refreshableDuration}")
    private long REFRESHABLE_DURATION;

    @NonFinal
    @Value("${dhop.site.resetDuration}")
    private long RESET_DURATION;

    @Override
    @Transactional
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

        log.info("User {} login successfully", user.getEmail());

        applicationEventPublisher.publishEvent(
                new UserLoginEvent(this, user.getUserUUID(), user.getAvatar(), user.getName()));

        TokenPairResponse tokenPair = tokenService.generateTokenPair(user);

        return AuthResponse.builder()
                .accessToken(tokenPair.getAccessToken())
                .refreshToken(tokenPair.getRefreshToken())
                .build();
    }

    @Override
    @Transactional
    public AuthResponse refreshToken(TokenRequest request) throws ParseException, JOSEException {
        var signedJWT = tokenService.verifyToken(request.getToken(), REFRESHABLE_DURATION, true);

        var user = userRepository
                .findByUserUUID(signedJWT.getSubject())
                .orElseThrow(() -> new ApplicationException(ErrorConstant.EMAIL_NOT_FOUND));

        TokenPairResponse tokenPair = tokenService.generateTokenPair(user);

        return AuthResponse.builder()
                .accessToken(tokenPair.getAccessToken())
                .refreshToken(tokenPair.getRefreshToken())
                .build();
    }

    @Override
    public ResponseData register(RegisterRequest request) {
        if (userRepository.existsByEmail(request.getEmail())) {
            throw new ApplicationException(ErrorConstant.EMAIL_ALREADY_EXISTS);
        }

        User user = checkNewUser(request);

        Status status;

        if (request.getRole().equals(RoleEnum.DANCER)) {
            status = statusHelperService.get(StatusEnum.DANCER_PENDING_APPROVAL);
            dancerRepository.save(Dancer.builder()
                    .user(user)
                    .status(status)
                    .identificationDocument("")
                    .businessLicense("")
                    .build());
        } else if (request.getRole().equals(RoleEnum.CHOREOGRAPHY)) {
            status = statusHelperService.get(StatusEnum.CHOREOGRAPHER_PENDING_APPROVAL);
            choreographyRepository.save(Choreography.builder()
                    .user(user)
                    .identificationDocument("")
                    .status(status)
                    .build());
        }

        sendOtpEmail(user.getEmail(), user.getName(), "Xác nhận tài khoản");

        return ResponseData.builder()
                .code(HttpStatus.OK.value())
                .message("Đăng ký thành công, vui lòng xác nhận OTP được gửi đến email của bạn")
                .build();
    }

    @Override
    @Transactional
    public AuthResponse verifyOtpThenActiveUser(OtpRequest request) {

        User user = userRepository
                .findByEmail(request.getEmail())
                .orElseThrow(() -> new ApplicationException(ErrorConstant.EMAIL_NOT_FOUND));

        otpService.validateOtp(user.getEmail(), request.getOtp());

        Status status = statusHelperService.get(StatusEnum.USER_ACTIVE);

        user.setActive(true);
        user.setStatus(status);

        userRepository.save(user);

        TokenPairResponse tokenPair = tokenService.generateTokenPair(user);

        return AuthResponse.builder()
                .accessToken(tokenPair.getAccessToken())
                .refreshToken(tokenPair.getRefreshToken())
                .build();
    }

    @Override
    @Transactional
    public ResponseData forgotPassword(ForgotPasswordRequest request) {
        User user = userRepository
                .findByEmail(request.getEmail())
                .orElseThrow(() -> new ApplicationException(ErrorConstant.EMAIL_NOT_FOUND));

        log.info("{} quên mật khẩu rồi sir", request);

        sendOtpEmail(user.getEmail(), user.getName(), "Đặt lại mật khẩu");

        return ResponseData.builder()
                .code(HttpStatus.OK.value())
                .message("Gửi mail đặt lại mật khẩu thành công, vui lòng xác nhận OTP bằng được gửi đến email của bạn")
                .build();
    }

    @Override
    @Transactional
    public ForgotPasswordResponse verifyForgotPasswordOtp(OtpRequest request) {
        otpService.validateOtp(request.getEmail(), request.getOtp());

        User user = userRepository
                .findByEmail(request.getEmail())
                .orElseThrow(() -> new ApplicationException(ErrorConstant.EMAIL_NOT_FOUND));

        log.info("OTP for forgot password verified successfully for user {}", user.getEmail());

        return ForgotPasswordResponse.builder()
                .resetToken(tokenService.generateResetToken(user))
                .build();
    }

    @Override
    @Transactional
    public AuthResponse resetPassword(ResetPasswordRequest request) throws ParseException, JOSEException {
        JWTClaimsSet claimsSet = tokenService.verifyToken(request.getToken(), RESET_DURATION, false);

        User user = userRepository
                .findByUserUUID(claimsSet.getSubject())
                .orElseThrow(() -> new ApplicationException(ErrorConstant.USER_NOT_FOUND));

        user.setPassword(passwordEncoder.encode(request.getNewPassword()));
        userRepository.save(user);

        TokenPairResponse tokenPair = tokenService.generateTokenPair(user);

        return AuthResponse.builder()
                .accessToken(tokenPair.getAccessToken())
                .refreshToken(tokenPair.getRefreshToken())
                .build();
    }

    @Override
    @Transactional
    public ResponseData resendOtp(ForgotPasswordRequest request) {
        User user = userRepository
                .findByEmail(request.getEmail())
                .orElseThrow(() -> new ApplicationException(ErrorConstant.EMAIL_NOT_FOUND));

        sendOtpEmail(user.getEmail(), user.getName(), "Gửi lại OTP");

        return ResponseData.builder()
                .code(HttpStatus.OK.value())
                .message("Gửi lại OTP thành công, vui lòng xác nhận OTP được gửi đến email của bạn")
                .build();
    }

    @Override
    @Transactional
    public ResponseData dancerFillInformation(DancerRegisterRequest request) {
        User user = getCurrentUser();
        dancerUpdateInformation(request, user);

        return ResponseData.builder()
                .code(HttpStatus.OK.value())
                .message("Dancer register successfully, you must create performance for staff to review")
                .build();
    }

    @Override
    @Transactional
    public ResponseData choreographerFillInformation(ChoreographerRegisterRequest request) {
        User user = getCurrentUser();

        choreographerUpdateInformation(request, user);

        return ResponseData.builder()
                .code(HttpStatus.OK.value())
                .message("Choreographer register successfully, waiting for staff approve")
                .build();
    }

    @Override
    public User getCurrentUser() {
        String userUUID = SecurityContextHolder.getContext().getAuthentication().getName();
        return userRepository
                .findByUserUUID(userUUID)
                .orElseThrow(() -> new ApplicationException(ErrorConstant.USER_NOT_FOUND));
    }

    private void sendOtpEmail(String email, String name, String subject) {
        String otp = otpService.generateOTP(email);

        EmailRequest emailRequest = EmailRequest.builder()
                .to(email)
                .subject(subject)
                .template("email")
                .variables(Map.of(
                        "name", name,
                        "OTP", otp,
                        "OTP_EXPIRATION_MINUTES", 5))
                .build();

        mailService.sendEmail(emailRequest);
    }

    private void dancerUpdateInformation(DancerRegisterRequest request, User user) {
        user.setAvatar(request.getAvatar());
        user.setPhone(request.getPhone());
        userRepository.save(user);

        Dancer dancer = dancerRepository
                .findByUser(user)
                .orElseThrow(() -> new ApplicationException(ErrorConstant.DANCER_NOT_REGISTER));

        Set<Area> areas = areaService.findBatchArea(request.getAreaId());
        Set<DanceType> danceTypes = danceTypeService.findBatchDanceType(request.getDanceType());

        dancer.updateFromRequest(request, areas, danceTypes);
        dancerRepository.save(dancer);
    }

    private void choreographerUpdateInformation(ChoreographerRegisterRequest request, User user) {
        user.setAvatar(request.getAvatar());
        user.setPhone(request.getPhone());
        Set<Area> batchArea = areaService.findBatchArea(request.getAreaId());
        Set<DanceType> batchDanceType = danceTypeService.findBatchDanceType(request.getDanceType());

        Choreography choreography = choreographyRepository
                .findChoreographyByUser(user)
                .orElseThrow(() -> new ApplicationException(ErrorConstant.CHOREOGRAPHER_NOT_REGISTER));

        choreography.updateFromRequest(request, batchArea, batchDanceType);
        choreographyRepository.save(choreography);
        userRepository.save(user);

        applicationEventPublisher.publishEvent(new UserRegisterEvent(this, user));
    }

    private User checkNewUser(RegisterRequest request) {
        Role role = roleService.findRoleByName(request.getRole());
        Status status = statusHelperService.get(StatusEnum.USER_INACTIVE);

        return userRepository.save(User.builder()
                .email(request.getEmail())
                .name(request.getName())
                .password(passwordEncoder.encode(request.getPassword()))
                .roles(Set.of(role))
                .active(false)
                .status(status)
                .build());
    }
}
