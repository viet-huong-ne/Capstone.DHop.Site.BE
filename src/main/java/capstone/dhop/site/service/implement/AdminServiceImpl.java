package capstone.dhop.site.service.implement;

import static capstone.dhop.site.model.enums.PermissionEnum.*;

import capstone.dhop.site.dto.ResponseData;
import capstone.dhop.site.dto.request.user.CreateStaffRequest;
import capstone.dhop.site.dto.response.admin.AdminDashBoardResponse;
import capstone.dhop.site.exception.ApplicationException;
import capstone.dhop.site.exception.ErrorConstant;
import capstone.dhop.site.model.Permission;
import capstone.dhop.site.model.Role;
import capstone.dhop.site.model.User;
import capstone.dhop.site.model.enums.RoleEnum;
import capstone.dhop.site.model.enums.StatusEnum;
import capstone.dhop.site.repository.*;
import capstone.dhop.site.dto.response.admin.SettlePlatformFeesResponse;
import capstone.dhop.site.service.interfaces.AdminService;
import capstone.dhop.site.service.interfaces.PlatformFeeService;
import capstone.dhop.site.service.interfaces.StatusHelperService;
import java.math.BigDecimal;
import java.util.Set;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Slf4j(topic = "Admin Service")
class AdminServiceImpl implements AdminService {
    private final BookingFeedbackRepository bookingFeedbackRepository;
    private final BookingRepository bookingRepository;
    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final StatusHelperService statusHelperService;
    private final PaymentRepository paymentRepository;
    private final PasswordEncoder passwordEncoder;
    private final PlatformFeeService platformFeeService;

    @Value("${dhop.site.application.password}")
    private String DEFAULT_PASSWORD;

    @Value("${dhop.site.application.adminEmail}")
    private String ADMIN_DEFAULT_EMAIL;

    @Value("${dhop.site.application.staffEmail}")
    private String STAFF_DEFAULT_EMAIL;

    @Override
    @Transactional(readOnly = true)
    public AdminDashBoardResponse getDashBoardMetrics() {
        long feedbackCount = bookingFeedbackRepository.count();
        long bookingCount = bookingRepository.count();
        long userCount = userRepository.count();
        BigDecimal revenue = paymentRepository.getTotalRevenue();
        long customerTotal = userRepository.countByRoles(RoleEnum.USER);
        long choreographerTotal = userRepository.countByRoles(RoleEnum.CHOREOGRAPHY);
        long dancerTotal = userRepository.countByRoles(RoleEnum.DANCER);
        return AdminDashBoardResponse.builder()
                .customerTotal(customerTotal)
                .choreographerTotal(choreographerTotal)
                .dancerTotal(dancerTotal)
                .bookingTotal(bookingCount)
                .feedBackTotal(feedbackCount)
                .usersTotal(userCount)
                .revenueTotal(revenue != null ? revenue : BigDecimal.ZERO)
                .build();
    }

    @Override
    public void defaultAdmin() {
        if (userRepository.findByEmail(ADMIN_DEFAULT_EMAIL).isEmpty()) {
            Set<Permission> permissions = Set.of(
                    Permission.builder().name(CREATE_AREA).build(),
                    Permission.builder().name(EDIT_AREA).build(),
                    Permission.builder().name(DISABLE_AREA).build(),
                    Permission.builder().name(VIEW_USER).build(),
                    Permission.builder().name(CREATE_STAFF_ACCOUNT).build(),
                    Permission.builder().name(UPDATE_USER_STATUS).build(),
                    Permission.builder().name(MANAGE_DASHBOARD).build());

            Role role = roleRepository.findByName(RoleEnum.ADMIN).orElse(null);

            if (role == null) {
                role = Role.builder()
                        .name(RoleEnum.ADMIN)
                        .permissions(permissions)
                        .build();
            } else {
                role.addPermissions(permissions);
            }

            userRepository.save(User.builder()
                    .email(ADMIN_DEFAULT_EMAIL)
                    .password(passwordEncoder.encode(DEFAULT_PASSWORD))
                    .status(statusHelperService.get(StatusEnum.USER_ACTIVE))
                    .roles(Set.of(roleRepository.save(role)))
                    .active(true)
                    .build());
        } else {
            log.info("Admin user already exists, skipping initialization.");
        }
    }

    @Override
    public void defaultStaff() {
        if (userRepository.findByEmail(STAFF_DEFAULT_EMAIL).isEmpty()) {
            Role role = roleRepository.findByName(RoleEnum.STAFF).orElse(null);

            if (role == null) {
                role = Role.builder().name(RoleEnum.STAFF).build();
            }

            userRepository.save(User.builder()
                    .email(STAFF_DEFAULT_EMAIL)
                    .password(passwordEncoder.encode(DEFAULT_PASSWORD))
                    .status(statusHelperService.get(StatusEnum.USER_ACTIVE))
                    .roles(Set.of(roleRepository.save(role)))
                    .active(true)
                    .build());
        } else {
            log.info("Staff user already exists, skipping initialization.");
        }
    }

    @Override
    public ResponseData createStaff(CreateStaffRequest request) {
        if (userRepository.existsByEmail(request.getEmail())) {
            throw new ApplicationException(ErrorConstant.STAFF_ALREADY_EXIST);
        }

        Role role = roleRepository.findByName(RoleEnum.STAFF).orElse(null);

        if (role == null) {
            role = Role.builder().name(RoleEnum.STAFF).build();
        }

        userRepository.save(User.builder()
                .email(request.getEmail())
                .password(passwordEncoder.encode(request.getPassword()))
                .status(statusHelperService.get(StatusEnum.USER_ACTIVE))
                .roles(Set.of(roleRepository.save(role)))
                .active(true)
                .build());

        return ResponseData.builder()
                .code(200)
                .message("Tạo tài khoản cho nhân viên thành công")
                .build();
    }

    @Override
    public void banUser(Long id) {
        User user = userRepository
                .findUserById(id)
                .orElseThrow(() -> new ApplicationException(ErrorConstant.USER_NOT_FOUND));
        user.setStatus(statusHelperService.get(StatusEnum.USER_BANNED));
        userRepository.save(user);
    }

    @Override
    public void deleteUser(Long id) {
        userRepository
                .findById(id)
                .map(user -> {
                    userRepository.delete(user);
                    return user;
                })
                .orElseThrow(() -> new ApplicationException(ErrorConstant.USER_NOT_FOUND));
    }

    @Override
    @Transactional
    public SettlePlatformFeesResponse settlePlatformFees(Long staffUserId) {
        BigDecimal totalSettled = platformFeeService.settlePlatformFeesToAdmin(staffUserId);

        // Count number of staff settled
        int numberOfStaffSettled = 1; // At least 1 if staffUserId provided
        if (staffUserId == null) {
            // Count all staff users
            numberOfStaffSettled = (int) userRepository.countByRoles(RoleEnum.STAFF);
        }

        return SettlePlatformFeesResponse.builder()
                .totalAmountSettled(totalSettled)
                .numberOfStaffSettled(numberOfStaffSettled)
                .message(String.format(
                        "Đã tất toán %s từ %d staff vào ví admin",
                        totalSettled,
                        numberOfStaffSettled))
                .build();
    }
}
