package capstone.dhop.site.service.implement;

import capstone.dhop.site.dto.ResponseData;
import capstone.dhop.site.dto.request.auth.*;
import capstone.dhop.site.dto.response.auth.AuthResponse;
import capstone.dhop.site.dto.response.auth.ForgotPasswordResponse;
import capstone.dhop.site.event.MetaDataEvent;
import capstone.dhop.site.event.UserRegisterEvent;
import capstone.dhop.site.exception.ApplicationException;
import capstone.dhop.site.exception.ErrorConstant;
import capstone.dhop.site.mapper.AuthMapper;
import capstone.dhop.site.mapper.CommonMapper;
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
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.text.ParseException;
import java.util.Map;
import java.util.Optional;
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

        if (user.getStatus().getStatusName().equals(StatusEnum.USER_BANNED.getName())) {
            throw new ApplicationException(ErrorConstant.USER_BAN);
        }

        log.info("User {} login successfully", user.getEmail());

        return AuthMapper.from(tokenService.generateTokenPair(user));
    }

    @Override
    @Transactional
    public AuthResponse refreshToken(TokenRequest request) throws ParseException, JOSEException {
        var signedJWT = tokenService.verifyToken(request.getToken(), REFRESHABLE_DURATION, true);

        var user = userRepository
                .findByUserUUID(signedJWT.getSubject())
                .orElseThrow(() -> new ApplicationException(ErrorConstant.EMAIL_NOT_FOUND));

        return AuthMapper.from(tokenService.generateTokenPair(user));
    }

    @Override
    public ResponseData register(RegisterRequest request) {

        Optional<User> existingUserOpt = userRepository.findByEmail(request.getEmail());

        if (existingUserOpt.isPresent()) {
            User existingUser = existingUserOpt.get();

            if (existingUser.getStatus() != null
                    && existingUser.getStatus().getStatusName().equals(StatusEnum.USER_ACTIVE.getName())) {

                throw new ApplicationException(ErrorConstant.EMAIL_ALREADY_EXISTS);
            }

            sendOtpEmail(existingUser.getEmail(), existingUser.getName(), "Xác nhận tài khoản");

            return CommonMapper.successResponse(
                    "Tài khoản đã được đăng ký nhưng chưa kích hoạt. OTP mới đã được gửi lại đến email của bạn", null);
        }

        User user = createNewUserByRole(request);

        sendOtpEmail(user.getEmail(), user.getName(), "Xác nhận tài khoản");

        return CommonMapper.successResponse(
                "Đăng ký thành công, vui lòng xác nhận OTP được gửi đến email của bạn", null);
    }

    private User createNewUserByRole(RegisterRequest request) {
        Role role = roleService.findRoleByName(request.getRole());
        User user;

        // Tạo user chung
        user = User.builder()
                .email(request.getEmail())
                .name(request.getName())
                .password(passwordEncoder.encode(request.getPassword()))
                .roles(Set.of(role))
                .age(request.getAge())
                .gender(request.isGender())
                .build();

        // Xử lý theo từng role
        if (request.getRole().equals(RoleEnum.USER)) {
            Status status = statusHelperService.get(StatusEnum.USER_INACTIVE);
            user.setStatus(status);
            user.setActive(true);
            user = userRepository.save(user);

        } else if (request.getRole().equals(RoleEnum.DANCER)) {
            Status dancerStatus = statusHelperService.get(StatusEnum.DANCER_PENDING_APPROVAL);

            Status status = statusHelperService.get(StatusEnum.USER_INACTIVE);
            user.setStatus(status);
            user.setActive(false);
            user = userRepository.save(user);

            dancerRepository.save(Dancer.builder()
                    .user(user)
                    .status(dancerStatus)
                    .identificationDocument("")
                    .businessLicense("")
                    .build());

        } else if (request.getRole().equals(RoleEnum.CHOREOGRAPHY)) {
            Status choreographerStatus = statusHelperService.get(StatusEnum.CHOREOGRAPHER_PENDING_APPROVAL);

            Status status = statusHelperService.get(StatusEnum.USER_INACTIVE);
            user.setStatus(status);
            user.setActive(false);
            user = userRepository.save(user);

            choreographyRepository.save(Choreography.builder()
                    .user(user)
                    .status(choreographerStatus)
                    .identificationDocument("")
                    .build());
        }
        return user;
    }

    @Override
    @Transactional
    public AuthResponse verifyOtpThenActiveUser(OtpRequest request) {

        User user = userRepository
                .findByEmail(request.getEmail())
                .orElseThrow(() -> new ApplicationException(ErrorConstant.EMAIL_NOT_FOUND));

        otpService.validateOtp(user.getEmail(), request.getOtp());

        Status status = statusHelperService.get(StatusEnum.USER_ACTIVE);

        user.setStatus(status);

        userRepository.save(user);

        log.info("OTP verified successfully for user {}", user.getEmail());

        otpService.deleteOtp(user.getEmail());

        return AuthMapper.from(tokenService.generateTokenPair(user));
    }

    @Override
    @Transactional
    public ResponseData forgotPassword(ForgotPasswordRequest request) {
        User user = userRepository
                .findByEmail(request.getEmail())
                .orElseThrow(() -> new ApplicationException(ErrorConstant.EMAIL_NOT_FOUND));

        log.info("{} quên mật khẩu rồi sir", request);

        sendOtpEmail(user.getEmail(), user.getName(), "Đặt lại mật khẩu");

        return CommonMapper.successResponse(
                "Gửi mail đặt lại mật khẩu thành công, vui lòng xác nhận OTP bằng được gửi đến email của bạn", null);
    }

    @Override
    @Transactional
    public ForgotPasswordResponse verifyForgotPasswordOtp(OtpRequest request) {
        otpService.validateOtp(request.getEmail(), request.getOtp());

        User user = userRepository
                .findByEmail(request.getEmail())
                .orElseThrow(() -> new ApplicationException(ErrorConstant.EMAIL_NOT_FOUND));

        log.info("OTP for forgot password verified successfully for user {}", user.getEmail());

        otpService.deleteOtp(user.getEmail());

        return AuthMapper.build(tokenService.generateResetToken(user));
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

        return AuthMapper.from(tokenService.generateTokenPair(user));
    }

    @Override
    @Transactional
    public ResponseData resendOtp(ForgotPasswordRequest request) {
        User user = userRepository
                .findByEmail(request.getEmail())
                .orElseThrow(() -> new ApplicationException(ErrorConstant.EMAIL_NOT_FOUND));

        otpService.deleteOtp(user.getEmail());

        sendOtpEmail(user.getEmail(), user.getName(), "Gửi lại OTP");

        return CommonMapper.successResponse(
                "Gửi lại OTP thành công, vui lòng xác nhận OTP được gửi đến email của bạn", null);
    }

    @Override
    @Transactional
    public ResponseData dancerFillInformation(DancerRegisterRequest request) {
        User user = getCurrentUser();
        dancerUpdateInformation(request, user);

        return CommonMapper.successResponse("Nhóm nhảy đã đăng ký thành công", null);
    }

    @Override
    @Transactional
    public ResponseData choreographerFillInformation(ChoreographerRegisterRequest request) {
        User user = getCurrentUser();

        choreographerUpdateInformation(request, user);

        return CommonMapper.successResponse("Biên đạo đã đăng ký thành công", null);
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
        log.info("OTP: {}", otp);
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

        applicationEventPublisher.publishEvent(new UserRegisterEvent(this, user));

        applicationEventPublisher.publishEvent(new MetaDataEvent(this, dancer, null));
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

        applicationEventPublisher.publishEvent(new MetaDataEvent(this, null, choreography));
    }
}
