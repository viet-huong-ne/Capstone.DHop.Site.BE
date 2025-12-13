package capstone.dhop.site.service.implement;

import capstone.dhop.site.dto.request.auth.*;
import capstone.dhop.site.dto.response.auth.AuthResponse;
import capstone.dhop.site.dto.response.auth.TokenPairResponse;
import capstone.dhop.site.event.MetaDataEvent;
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
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.HashSet;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AuthServiceImplTest {

    @Mock
    private UserRepository userRepository;
    @Mock
    private PasswordEncoder passwordEncoder;
    @Mock
    private TokenService tokenService;
    @Mock
    private OtpService otpService;
    @Mock
    private RoleService roleService;
    @Mock
    private StatusHelperService statusHelperService;
    @Mock
    private MailService mailService;
    @Mock
    private AreaService areaService;
    @Mock
    private DanceTypeService danceTypeService;
    @Mock
    private DancerRepository dancerRepository;
    @Mock
    private ChoreographyRepository choreographyRepository;
    @Mock
    private ApplicationEventPublisher applicationEventPublisher;

    @InjectMocks
    private AuthServiceImpl authService;

    @BeforeEach
    void setup() {
        // Inject giá trị cho các biến @Value
        ReflectionTestUtils.setField(authService, "REFRESHABLE_DURATION", 3600L);
        ReflectionTestUtils.setField(authService, "RESET_DURATION", 300L);
    }

    @AfterEach
    void tearDown() {
        // Xóa context bảo mật sau mỗi test để tránh ảnh hưởng test khác
        SecurityContextHolder.clearContext();
    }

    @Test
    @DisplayName("Login: Success")
    void login_Success() {
        // Arrange
        AuthRequest request = new AuthRequest("test@email.com", "password");

        Status activeStatus = new Status();
        activeStatus.setStatusName(StatusEnum.USER_ACTIVE.getName());

        User user = User.builder()
                .email("test@email.com")
                .password("encodedPassword")
                .status(activeStatus)
                .build();

        TokenPairResponse tokenResponse = new TokenPairResponse("access", "refresh");

        when(userRepository.findByEmail(request.getEmail())).thenReturn(Optional.of(user));
        when(passwordEncoder.matches(request.getPassword(), user.getPassword())).thenReturn(true);
        when(tokenService.generateTokenPair(user)).thenReturn(tokenResponse);

        // Act
        AuthResponse response = authService.login(request);

        // Assert
        assertThat(response.getAccessToken()).isEqualTo("access");
        verify(tokenService).generateTokenPair(user);
    }

    @Test
    @DisplayName("Login: Wrong password throws Exception")
    void login_WrongPassword_ThrowsException() {
        // Arrange
        AuthRequest request = new AuthRequest("test@email.com", "wrong");
        User user = User.builder().email("test@email.com").password("encoded").build();

        when(userRepository.findByEmail(request.getEmail())).thenReturn(Optional.of(user));
        when(passwordEncoder.matches(request.getPassword(), user.getPassword())).thenReturn(false);

        // Act & Assert
        assertThatThrownBy(() -> authService.login(request))
                .isInstanceOf(ApplicationException.class)
                .hasMessageContaining(ErrorConstant.PASSWORD_NOT_MATCH.getMessage());
    }

    @Test
    @DisplayName("Login: Banned user throws Exception")
    void login_BannedUser_ThrowsException() {
        // Arrange
        AuthRequest request = new AuthRequest("test@email.com", "pass");
        Status bannedStatus = new Status();
        bannedStatus.setStatusName(StatusEnum.USER_BANNED.getName());

        User user = User.builder()
                .email("test@email.com")
                .password("encoded")
                .status(bannedStatus)
                .build();

        when(userRepository.findByEmail(request.getEmail())).thenReturn(Optional.of(user));
        when(passwordEncoder.matches(request.getPassword(), user.getPassword())).thenReturn(true);

        // Act & Assert
        assertThatThrownBy(() -> authService.login(request))
                .isInstanceOf(ApplicationException.class)
                .hasMessageContaining(ErrorConstant.USER_BAN.getMessage());
    }


    @Test
    @DisplayName("Register: Success for User Role")
    void register_UserRole_Success() {
        // Arrange
        RegisterRequest request = new RegisterRequest("new@mail.com", "Name", "pass", RoleEnum.USER);

        Role role = new Role();
        role.setName(RoleEnum.USER);
        Status inactiveStatus = new Status();

        when(userRepository.findByEmail(request.getEmail())).thenReturn(Optional.empty());
        when(roleService.findRoleByName(RoleEnum.USER)).thenReturn(role);
        when(statusHelperService.get(StatusEnum.USER_INACTIVE)).thenReturn(inactiveStatus);
        when(passwordEncoder.encode("pass")).thenReturn("encoded");
        when(otpService.generateOTP(any())).thenReturn("123456");

        User savedUser = User.builder().email("new@mail.com").name("Name").build();
        when(userRepository.save(any(User.class))).thenReturn(savedUser);

        // Act
        authService.register(request);

        // Assert
        verify(userRepository).save(any(User.class));
        verify(mailService).sendEmail(any()); // Kiểm tra đã gửi mail OTP
    }

    @Test
    @DisplayName("Register: Success for Dancer Role")
    void register_DancerRole_Success() {
        // Arrange
        RegisterRequest request = new RegisterRequest("dancer@mail.com", "Dancer", "pass", RoleEnum.DANCER);

        // Mock các dependency phụ
        when(userRepository.findByEmail(request.getEmail())).thenReturn(Optional.empty());
        when(roleService.findRoleByName(RoleEnum.DANCER)).thenReturn(new Role());
        when(statusHelperService.get(any())).thenReturn(new Status());
        when(otpService.generateOTP(anyString())).thenReturn("123456");

        User savedUser = User.builder()
                .email("dancer@mail.com")
                .name("Dancer Name")
                .build();

        when(userRepository.save(any(User.class))).thenReturn(savedUser);

        // Act
        authService.register(request);

        // Assert
        verify(userRepository).save(any(User.class));
        verify(dancerRepository).save(any(Dancer.class));

        // Verify cụ thể hơn để chắc chắn nó gửi đúng người
        verify(mailService).sendEmail(argThat(emailRequest ->
                emailRequest.getTo().equals("dancer@mail.com") &&
                        emailRequest.getVariables().get("name").equals("Dancer Name")
        ));
    }

    @Test
    @DisplayName("Register: Email exists and Active -> Throw Exception")
    void register_EmailExistsActive_ThrowsException() {
        // Arrange
        RegisterRequest request = new RegisterRequest("exist@mail.com", "Name", "pass", RoleEnum.USER);
        Status activeStatus = new Status();
        activeStatus.setStatusName(StatusEnum.USER_ACTIVE.getName());

        User existingUser = User.builder().status(activeStatus).build();

        when(userRepository.findByEmail(request.getEmail())).thenReturn(Optional.of(existingUser));

        // Act & Assert
        assertThatThrownBy(() -> authService.register(request))
                .isInstanceOf(ApplicationException.class)
                .hasMessageContaining(ErrorConstant.EMAIL_ALREADY_EXISTS.getMessage());

        verify(mailService, never()).sendEmail(any());
    }

    // --- TEST VERIFY OTP ---

    @Test
    @DisplayName("Verify OTP: Success -> Active User & Return Token")
    void verifyOtp_Success() {
        // Arrange
        OtpRequest request = new OtpRequest("test@mail.com", "123456");
        User user = User.builder().email("test@mail.com").build();
        Status activeStatus = new Status();
        TokenPairResponse tokenResponse = new TokenPairResponse("acc", "ref");

        when(userRepository.findByEmail(request.getEmail())).thenReturn(Optional.of(user));
        // Mock otpService.validateOtp (nếu hàm này void, mặc định doNothing, nếu throw lỗi thì mock throw)
        doNothing().when(otpService).validateOtp("test@mail.com", "123456");
        when(statusHelperService.get(StatusEnum.USER_ACTIVE)).thenReturn(activeStatus);
        when(tokenService.generateTokenPair(user)).thenReturn(tokenResponse);

        // Act
        AuthResponse response = authService.verifyOtpThenActiveUser(request);

        // Assert
        assertThat(response).isNotNull();
        assertThat(user.getStatus()).isEqualTo(activeStatus); // User phải được set active
        verify(otpService).deleteOtp("test@mail.com");
        verify(userRepository).save(user);
    }

    // --- TEST DANCER FILL INFO (Complex - Mock Security Context) ---

    @Test
    @DisplayName("Dancer Fill Info: Success -> Updates User & Dancer, Publishes Event")
    void dancerFillInformation_Success() {
        // 1. Mock Security Context (Giả lập user đang đăng nhập)
        String userUUID = "user-uuid-123";
        Authentication authentication = mock(Authentication.class);
        SecurityContext securityContext = mock(SecurityContext.class);
        when(securityContext.getAuthentication()).thenReturn(authentication);
        when(authentication.getName()).thenReturn(userUUID);
        SecurityContextHolder.setContext(securityContext);

        // Arrange Data
        DancerRegisterRequest request = new DancerRegisterRequest();
        request.setPhone("0999999999");
        request.setAvatar("avatar.png");
        // Giả sử request có list ID area/danceType

        User user = User.builder().userUUID(userUUID).build();
        Dancer dancer = Dancer.builder().user(user).build();

        when(userRepository.findByUserUUID(userUUID)).thenReturn(Optional.of(user));
        when(dancerRepository.findByUser(user)).thenReturn(Optional.of(dancer));
        when(areaService.findBatchArea(any())).thenReturn(new HashSet<>()); // Mock empty list return
        when(danceTypeService.findBatchDanceType(any())).thenReturn(new HashSet<>());

        // Act
        authService.dancerFillInformation(request);

        // Assert
        verify(userRepository, times(1)).save(user); // 1 lần update phone, 1 lần có thể trong flow
        verify(dancerRepository).save(dancer);

        // Kiểm tra Event đã được bắn
        verify(applicationEventPublisher).publishEvent(any(UserRegisterEvent.class));
        verify(applicationEventPublisher).publishEvent(any(MetaDataEvent.class));
    }

    @Test
    @DisplayName("Register: Success for Choreographer Role")
    void register_ChoreographerRole_Success() {
        // Arrange
        RegisterRequest request = new RegisterRequest("choreographer@mail.com", "Choreographer", "pass", RoleEnum.CHOREOGRAPHY);

        // Mock các dependency phụ
        when(userRepository.findByEmail(request.getEmail())).thenReturn(Optional.empty());
        when(roleService.findRoleByName(RoleEnum.CHOREOGRAPHY)).thenReturn(new Role());
        when(statusHelperService.get(any())).thenReturn(new Status());
        when(otpService.generateOTP(anyString())).thenReturn("123456");

        User savedUser = User.builder()
                .email("choreographer@mail.com")
                .name("Choreographer")
                .build();

        when(userRepository.save(any(User.class))).thenReturn(savedUser);

        // Act
        authService.register(request);

        // Assert
        verify(userRepository).save(any(User.class));
        verify(choreographyRepository).save(any(Choreography.class));

        // Verify cụ thể hơn để chắc chắn nó gửi đúng người
        verify(mailService).sendEmail(argThat(emailRequest ->
                emailRequest.getTo().equals("choreographer@mail.com") &&
                        emailRequest.getVariables().get("name").equals("Choreographer")
        ));
    }

    @Test
    @DisplayName("Choreographer Fill Info: Success -> Updates User & Choreographer, Publishes Event")
    void choreographerFillInformation_Success() {
        // 1. Mock Security Context (Giả lập user đang đăng nhập)
        String userUUID = "user-uuid-123";
        Authentication authentication = mock(Authentication.class);
        SecurityContext securityContext = mock(SecurityContext.class);
        when(securityContext.getAuthentication()).thenReturn(authentication);
        when(authentication.getName()).thenReturn(userUUID);
        SecurityContextHolder.setContext(securityContext);

        // Arrange Data
        ChoreographerRegisterRequest request = new ChoreographerRegisterRequest();
        request.setPhone("0999999999");
        request.setAvatar("avatar.png");

        User user = User.builder().userUUID(userUUID).build();
        Choreography choreography = Choreography.builder().user(user).build();

        when(userRepository.findByUserUUID(userUUID)).thenReturn(Optional.of(user));
        when(choreographyRepository.findChoreographyByUser(user)).thenReturn(Optional.of(choreography));
        when(areaService.findBatchArea(any())).thenReturn(new HashSet<>()); // Mock empty list return
        when(danceTypeService.findBatchDanceType(any())).thenReturn(new HashSet<>());

        // Act
        authService.choreographerFillInformation(request);

        // Assert
        verify(userRepository, times(1)).save(user);
        verify(choreographyRepository).save(choreography);

        // Kiểm tra Event đã được bắn
        verify(applicationEventPublisher).publishEvent(any(UserRegisterEvent.class));
        verify(applicationEventPublisher).publishEvent(any(MetaDataEvent.class));
    }
}
