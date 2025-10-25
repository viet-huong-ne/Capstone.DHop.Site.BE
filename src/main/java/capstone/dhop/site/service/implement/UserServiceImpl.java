package capstone.dhop.site.service.implement;

import capstone.dhop.site.dto.request.chat.SearchUserRequest;
import capstone.dhop.site.dto.response.choreographer.ChoreographyResponse;
import capstone.dhop.site.dto.response.dancer.DancerResponse;
import capstone.dhop.site.dto.response.role.RoleResponse;
import capstone.dhop.site.dto.response.statistics.UserStatisticResponse;
import capstone.dhop.site.dto.response.user.UserResponse;
import capstone.dhop.site.dto.response.user.UserWithProfileDTO;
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
import capstone.dhop.site.service.interfaces.StatusHelperService;
import capstone.dhop.site.service.interfaces.UserService;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.modelmapper.ModelMapper;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
@Slf4j(topic = "User Service")
public class UserServiceImpl implements UserService {

    private final UserRepository userRepository;
    private final ModelMapper modelMapper;
    private final RoleRepository roleRepository;
    private final StatusHelperService statusHelperService;
    private final PasswordEncoder passwordEncoder;
    private final PermissionRepository permissionRepository;
    private final BookingRepository bookingRepository;

    @Override
    public List<UserResponse> getAllUser() {
        return userRepository.findAll().stream()
                .map(user -> modelMapper.map(user, UserResponse.class))
                .toList();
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

        UserWithProfileDTO dto = userRepository
                .findUserWithProfile(userUUID)
                .orElseThrow(() -> new ApplicationException(ErrorConstant.USER_NOT_FOUND));

        boolean profileEmpty = dto.isProfileEmpty();

        return UserResponse.builder()
                .id(dto.getUserId())
                .userUUID(dto.getUserUUID())
                .name(dto.getName())
                .email(dto.getEmail())
                .active(dto.isActive())
                .role(Collections.singletonList(new RoleResponse(dto.getRole())))
                .profileEmpty(profileEmpty)
                .walletBalance(dto.getWalletBalance())
                .build();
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
    public List<UserResponse> getAllChoreographerOrDancer(RoleEnum roleEnum) {
        if (roleEnum == RoleEnum.DANCER) {
            return userRepository.findAllDancerByRoles(RoleEnum.DANCER).stream()
                    .map(user -> UserResponse.mappingUserAndDancer(user, user.getDancer()))
                    .toList();
        } else if (roleEnum == RoleEnum.CHOREOGRAPHY) {
            return userRepository.findAllChoreographerByRoles(RoleEnum.CHOREOGRAPHY).stream()
                    .map(user -> UserResponse.mappingUserAndChoreographer(user, user.getChoreography()))
                    .toList();
        }
        return List.of();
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
            } else if (user.isActive() && user.getRoles().stream().anyMatch(role -> role.getName() == RoleEnum.DANCER)) {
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
                    if (booking.getBookingDate() == null || !booking.getStatus().getStatusName().equals(StatusEnum.BOOKING_COMPLETE.toString())) return false;

                    // Lấy bookingDate ra dạng LocalDate theo múi giờ hệ thống
                    LocalDate bookingLocalDate = booking.getBookingDate()
                            .atZone(ZoneId.systemDefault())
                            .toLocalDate();

                    LocalDate now = LocalDate.now();

                    return bookingLocalDate.getYear() == now.getYear() &&
                            bookingLocalDate.getMonth() == now.getMonth();
                })
                .collect(Collectors.toList());
        for (Booking booking : bookingsInThisMonth){
            if (booking.getPrice() != null){
                revenueInMonth = revenueInMonth.add(booking.getPrice());
            }
        }
        for (Booking booking : bookings){
            if(booking.getStatus().getStatusName().equals(StatusEnum.BOOKING_COMPLETE.toString())){
                revenueTotal = revenueTotal.add(booking.getPrice());
            }
        }

        UserStatisticResponse response = new UserStatisticResponse().builder()
                .userTotal(users.size())
                .bookingTotal(bookings.size())
                .revenueInMonth(revenueInMonth)
                .revenueTotal(revenueTotal)
                .choreographyResponses(choreographyResponses)
                .dancerResponses(dancerResponses)
                .userResponses(userResponses)
                .build();

        return response;
    }
}
