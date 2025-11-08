package capstone.dhop.site.service.implement;

import capstone.dhop.site.dto.ResponseData;
import capstone.dhop.site.dto.request.chat.SearchUserRequest;
import capstone.dhop.site.dto.request.user.CreateStaffRequest;
import capstone.dhop.site.dto.request.user.UserFilterRequest;
import capstone.dhop.site.dto.request.user.UserUpdateRequest;
import capstone.dhop.site.dto.response.choreographer.ChoreographyResponse;
import capstone.dhop.site.dto.response.dancer.DancerResponse;
import capstone.dhop.site.dto.response.statistics.UserStatisticResponse;
import capstone.dhop.site.dto.response.user.UserDetailResponse;
import capstone.dhop.site.dto.response.user.UserResponse;
import capstone.dhop.site.event.UserProfileUpdateEvent;
import capstone.dhop.site.exception.ApplicationException;
import capstone.dhop.site.exception.ErrorConstant;
import capstone.dhop.site.model.*;
import capstone.dhop.site.model.enums.PermissionEnum;
import capstone.dhop.site.model.enums.RoleEnum;
import capstone.dhop.site.model.enums.StatusEnum;
import capstone.dhop.site.repository.BookingRepository;
import capstone.dhop.site.repository.PermissionRepository;
import capstone.dhop.site.repository.RoleRepository;
import capstone.dhop.site.repository.UserRepository;
import capstone.dhop.site.repository.specification.UserSpecification;
import capstone.dhop.site.service.interfaces.StatusHelperService;
import capstone.dhop.site.service.interfaces.UserService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.modelmapper.ModelMapper;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j(topic = "User Service")
class UserServiceImpl implements UserService {

    private final UserRepository userRepository;
    private final ModelMapper modelMapper;
    private final RoleRepository roleRepository;
    private final StatusHelperService statusHelperService;
    private final PasswordEncoder passwordEncoder;
    private final PermissionRepository permissionRepository;
    private final BookingRepository bookingRepository;
    private final ApplicationEventPublisher applicationEventPublisher;

    @Override
    public Page<UserDetailResponse> getAllUser() {
        List<User> users = userRepository.findAllUsers();
        return new PageImpl<>(users.stream().map(UserDetailResponse::from).toList());
    }

    @Override
    public List<UserResponse> searchUser(SearchUserRequest request) {
        String userUUID = SecurityContextHolder.getContext().getAuthentication().getName();
        return userRepository.findAllByNameLike(request.getKeyword()).stream()
                .filter(user -> !user.getUserUUID().equals(userUUID))
                .map(user -> modelMapper.map(user, UserResponse.class))
                .toList();
    }

    @Override
    public UserResponse getCurrentUserInfo() {
        String userUUID = SecurityContextHolder.getContext().getAuthentication().getName();

        User user = userRepository
                .findUserWithAllDetails(userUUID)
                .orElseThrow(() -> new ApplicationException(ErrorConstant.USER_NOT_FOUND));
        Choreography choreography = user.getChoreography();
        Dancer dancer = user.getDancer();
        if (user.hasRole(RoleEnum.CHOREOGRAPHY)) {
            boolean profileEmpty = (choreography == null);
            return UserResponse.mappingUserAndChoreographer(user, choreography, profileEmpty);
        } else if (user.hasRole(RoleEnum.DANCER)) {
            boolean profileEmpty = (dancer == null);
            return UserResponse.mappingUserAndDancer(user, dancer, profileEmpty);
        }
        return UserResponse.ofUser(user);
    }

    @Override
    public void defaultAdmin() {
        if (userRepository.findByEmail("admin@gmail.com").isEmpty()) {
            Permission permission =
                    Permission.builder().name(PermissionEnum.CREATE_AREA).build();
            permissionRepository.save(permission);

            Role role = Role.builder()
                    .name(RoleEnum.ADMIN)
                    .permissions(Set.of(permission))
                    .build();

            roleRepository.save(role);

            Status status = statusHelperService.get(StatusEnum.USER_ACTIVE);

            User user = User.builder()
                    .email("admin@gmail.com")
                    .password(passwordEncoder.encode("admin"))
                    .status(status)
                    .roles(Set.of(role))
                    .active(true)
                    .build();
            userRepository.save(user);
            log.info("Admin user created with email: admin@gmail.com and password: admin");
        } else {
            log.info("Admin user already exists, skipping initialization.");
        }
    }

    @Override
    public void defaultStaff() {
        if (userRepository.findByEmail("staff@gmail.com").isEmpty()) {
            Role role = Role.builder().name(RoleEnum.STAFF).build();

            roleRepository.save(role);

            Status status = statusHelperService.get(StatusEnum.USER_ACTIVE);

            User user = User.builder()
                    .email("staff@gmail.com")
                    .password(passwordEncoder.encode("staff"))
                    .status(status)
                    .roles(Set.of(role))
                    .active(true)
                    .build();
            userRepository.save(user);
            log.info("Staff user created with email: staff@gmail.com and password: staff");
        } else {
            log.info("Staff user already exists, skipping initialization.");
        }
    }

    @Override
    public Page<UserResponse> getAllChoreographerOrDancer(
            RoleEnum roleEnum, UserFilterRequest filter, Pageable pageable) {
        Specification<User> spec =
                Specification.allOf(UserSpecification.hasRole(roleEnum), UserSpecification.filterBy(filter, roleEnum));

        Page<User> userPage = userRepository.findAll(spec, pageable);
        List<Long> ids = userPage.stream().map(User::getId).toList();

        if (ids.isEmpty()) {
            return Page.empty(pageable);
        }

        List<User> fullUsers = userRepository.findAllWithRelationsByIdIn(ids);

        Map<Long, User> userMap = fullUsers.stream().collect(Collectors.toMap(User::getId, u -> u));

        List<UserResponse> responses = userPage.stream()
                .map(u -> {
                    User fullUser = userMap.get(u.getId());
                    if (roleEnum == RoleEnum.DANCER) {
                        return UserResponse.mappingUserAndDancer(fullUser, fullUser.getDancer());
                    } else {
                        return UserResponse.mappingUserAndChoreographer(fullUser, fullUser.getChoreography());
                    }
                })
                .toList();

        return new PageImpl<>(responses, pageable, userPage.getTotalElements());
    }

    @Override
    public ResponseData createStaff(CreateStaffRequest request) {
        if (userRepository.existsByEmail(request.getEmail())) {
            throw new ApplicationException(ErrorConstant.STAFF_ALREADY_EXIST);
        }

        Role role = Role.builder().name(RoleEnum.STAFF).build();

        roleRepository.save(role);

        Status status = statusHelperService.get(StatusEnum.USER_ACTIVE);

        userRepository.save(User.builder()
                .email(request.getEmail())
                .password(passwordEncoder.encode(request.getPassword()))
                .status(status)
                .roles(Set.of(role))
                .active(true)
                .build());

        return ResponseData.builder()
                .code(200)
                .message("Create new staff successfully")
                .build();
    }

    @Override
    public UserStatisticResponse getStatistics() {
        List<User> users = userRepository.findAll();
        List<ChoreographyResponse> choreographyResponses = new ArrayList<>();
        List<DancerResponse> dancerResponses = new ArrayList<>();
        List<UserResponse> userResponses = new ArrayList<>();
        for (User user : users) {
            if (user.isActive() && user.getRoles().stream().anyMatch(role -> role.getName() == RoleEnum.CHOREOGRAPHY)) {
                choreographyResponses.add(ChoreographyResponse.mappingToDto(user.getChoreography()));
            } else if (user.isActive()
                    && user.getRoles().stream().anyMatch(role -> role.getName() == RoleEnum.DANCER)) {
                dancerResponses.add(DancerResponse.buildDancerResponse(user.getDancer()));
            } else if (user.isActive() && user.getRoles().stream().anyMatch(role -> role.getName() == RoleEnum.USER)) {
                userResponses.add(UserResponse.ofUser(user));
            }
        }
        List<Booking> bookings = bookingRepository.findAll();
        BigDecimal revenueInMonth = BigDecimal.ZERO;
        BigDecimal revenueTotal = BigDecimal.ZERO;
        List<Booking> bookingsInThisMonth = bookings.stream()
                .filter(booking -> {
                    if (booking.getBookingDate() == null
                            || !booking.getStatus().getStatusName().equals(StatusEnum.BOOKING_COMPLETE.toString()))
                        return false;

                    // Lấy bookingDate ra dạng LocalDate theo múi giờ hệ thống
                    LocalDate bookingLocalDate = booking.getBookingDate()
                            .atZone(ZoneId.systemDefault())
                            .toLocalDate();

                    LocalDate now = LocalDate.now();

                    return bookingLocalDate.getYear() == now.getYear() && bookingLocalDate.getMonth() == now.getMonth();
                })
                .toList();
        for (Booking booking : bookingsInThisMonth) {
            if (booking.getPrice() != null) {
                revenueInMonth = revenueInMonth.add(booking.getPrice());
            }
        }
        for (Booking booking : bookings) {
            if (booking.getStatus().getStatusName().equals(StatusEnum.BOOKING_COMPLETE.toString())) {
                revenueTotal = revenueTotal.add(booking.getPrice());
            }
        }

        return UserStatisticResponse.builder()
                .userTotal(users.size())
                .bookingTotal(bookings.size())
                .revenueInMonth(revenueInMonth)
                .revenueTotal(revenueTotal)
                .choreographyResponses(choreographyResponses)
                .dancerResponses(dancerResponses)
                .userResponses(userResponses)
                .build();
    }

    @Override
    public void userUpdateProfile(UserUpdateRequest request) {
        User user = userRepository
                .findByUserUUID(
                        SecurityContextHolder.getContext().getAuthentication().getName())
                .orElseThrow(() -> new ApplicationException(ErrorConstant.USER_NOT_FOUND));
        user.update(request);
        userRepository.save(user);
        log.info("User {} updated profile successfully", user.getUserUUID());
        applicationEventPublisher.publishEvent(new UserProfileUpdateEvent(
                this,
                user.getUserUUID(),
                user.getAvatar(),
                user.getName()
        ));
    }

    @Override
    public void banUser(Long id) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new ApplicationException(ErrorConstant.USER_NOT_FOUND));
        user.setStatus(statusHelperService.get(StatusEnum.USER_BANNED));
        user.setActive(false);
        userRepository.save(user);
    }
}
