package capstone.dhop.site.service.implement;

import capstone.dhop.site.constant.StatusConstant;
import capstone.dhop.site.dto.request.chat.SearchUserRequest;
import capstone.dhop.site.dto.request.user.UserFilterRequest;
import capstone.dhop.site.dto.request.user.UserUpdateRequest;
import capstone.dhop.site.dto.response.user.UserDetailResponse;
import capstone.dhop.site.dto.response.user.UserResponse;
import capstone.dhop.site.event.UserProfileUpdateEvent;
import capstone.dhop.site.exception.ApplicationException;
import capstone.dhop.site.exception.ErrorConstant;
import capstone.dhop.site.mapper.ChoreographerMapper;
import capstone.dhop.site.mapper.DancerMapper;
import capstone.dhop.site.mapper.UserMapper;
import capstone.dhop.site.model.User;
import capstone.dhop.site.model.enums.RoleEnum;
import capstone.dhop.site.model.enums.StatusEnum;
import capstone.dhop.site.repository.UserRepository;
import capstone.dhop.site.service.interfaces.UserService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j(topic = "User Service")
class UserServiceImpl implements UserService {

    private final UserRepository userRepository;
    private final ApplicationEventPublisher applicationEventPublisher;

    private static final String ACTIVE_STATUS = StatusEnum.USER_SUBSCRIPTION_ACTIVE.getName();
    private static final List<String> VIP_PERMISSIONS = List.of(
            StatusConstant.Subscription.VIP_PUSH_DURATION
    );
    private static final List<String> BASE_PERMISSIONS = List.of(
            StatusConstant.Subscription.BASE_PUSH_DURATION
    );
    private static final List<String> ALL_BOOST_PERMISSIONS = List.of(
            StatusConstant.Subscription.VIP_PUSH_DURATION,
            StatusConstant.Subscription.BASE_PUSH_DURATION
    );

    @Override
    public Page<UserDetailResponse> getAllUser() {
        List<User> users = userRepository.findAllUsers();
        return new PageImpl<>(users.stream().map(UserMapper::from).toList());
    }

    @Override
    public List<UserDetailResponse> searchUser(SearchUserRequest request) {
        String userUUID = SecurityContextHolder.getContext().getAuthentication().getName();
        return userRepository.findUsersByName("%" + request.getKeyword() + "%").stream()
                .filter(user -> !user.getUserUUID().equals(userUUID))
                .map(UserMapper::from)
                .toList();
    }

    @Override
    public UserResponse getCurrentUserInfo() {
        String userUUID = SecurityContextHolder.getContext().getAuthentication().getName();

        User user = userRepository
                .findUserWithAllDetails(userUUID)
                .orElseThrow(() -> new ApplicationException(ErrorConstant.USER_NOT_FOUND));
        if (user.hasRole(RoleEnum.CHOREOGRAPHY)) {
            UserResponse userResponse =
                    UserMapper.buildUserResponseWithChoreographerProfile(user, user.getChoreography() == null);
            userResponse.setChoreography(ChoreographerMapper.buildChoreographerDetailResponse(user.getChoreography()));
            return userResponse;
        } else if (user.hasRole(RoleEnum.DANCER)) {
            UserResponse userResponse = UserMapper.buildUserResponseWithDancerProfile(user, user.getDancer() == null);
            userResponse.setDancer(DancerMapper.buildDancerResponse(user.getDancer()));
            return userResponse;
        }
        return UserMapper.buildUserResponse(user);
    }

    //    @Override
//    public Page<UserResponse> getAllChoreographerOrDancer(
//            RoleEnum roleEnum, UserFilterRequest filter, Pageable pageable) {
//
//        // Lấy phân trang IDs
//        Page<Long> idPage = userRepository.findUserIdsByRole(roleEnum, pageable);
//        if (idPage.isEmpty()) {
//            return new PageImpl<>(List.of(), pageable, 0);
//        }
//
//        // Lấy full data theo IDs
//        List<User> users = userRepository.findAllByIdsWithRelations(idPage.getContent());
//
//        // Map theo ID để giữ thứ tự pagination
//        Map<Long, User> userMap = users.stream().collect(Collectors.toMap(User::getId, Function.identity()));
//
//        List<User> sortedUsers = idPage.getContent().stream()
//                .map(userMap::get)
//                .filter(Objects::nonNull)
//                .toList();
//
//        List<UserResponse> responses = sortedUsers.stream()
//                .sorted((userA, userB) -> {
//                    // Lấy permission boost
//                    Set<String> permissionsA = userA.getCurrentUserSubscriptionsPermissions();
//                    Set<String> permissionsB = userB.getCurrentUserSubscriptionsPermissions();
//
//                    int priorityA = permissionsA.contains(StatusConstant.Subscription.VIP_PUSH_DURATION)
//                            ? 2
//                            : permissionsA.contains(StatusConstant.Subscription.BASE_PUSH_DURATION) ? 1 : 0;
//                    int priorityB = permissionsB.contains(StatusConstant.Subscription.VIP_PUSH_DURATION)
//                            ? 2
//                            : permissionsB.contains(StatusConstant.Subscription.BASE_PUSH_DURATION) ? 1 : 0;
//
//                    if (priorityA != priorityB) {
//                        return Integer.compare(priorityB, priorityA); // VIP > Base > none
//                    }
//
//                    // Cùng loại boost → mới mua lên đầu
//                    Instant boostCreatedA = userA.getUserSubscriptions().stream()
//                            .filter(us -> us.getStatus() != null
//                                    && StatusEnum.USER_SUBSCRIPTION_ACTIVE
//                                            .getName()
//                                            .equals(us.getStatus().getStatusName()))
//                            .filter(us -> us.getSubscription().getPermissions().stream()
//                                    .map(SubscriptionPermission::getPermission)
//                                    .anyMatch(User.PUSH_DURATION_KEYS::contains))
//                            .map(UserSubscription::getCreatedAt)
//                            .max(Instant::compareTo)
//                            .orElse(Instant.MIN);
//
//                    Instant boostCreatedB = userB.getUserSubscriptions().stream()
//                            .filter(us -> us.getStatus() != null
//                                    && StatusEnum.USER_SUBSCRIPTION_ACTIVE
//                                            .getName()
//                                            .equals(us.getStatus().getStatusName()))
//                            .filter(us -> us.getSubscription().getPermissions().stream()
//                                    .map(SubscriptionPermission::getPermission)
//                                    .anyMatch(User.PUSH_DURATION_KEYS::contains))
//                            .map(UserSubscription::getCreatedAt)
//                            .max(Instant::compareTo)
//                            .orElse(Instant.MIN);
//
//                    return boostCreatedB.compareTo(boostCreatedA);
//                })
//                .map(user -> {
//                    UserResponse response = UserMapper.buildUserResponse(user);
//
//                    // null-safe mapping dancer/choreography
//                    if (roleEnum == RoleEnum.DANCER && user.getDancer() != null) {
//                        response.setDancer(DancerMapper.buildDancerResponse(user.getDancer()));
//                    } else if (roleEnum == RoleEnum.CHOREOGRAPHY && user.getChoreography() != null) {
//                        response.setChoreography(
//                                ChoreographerMapper.buildChoreographerDetailResponse(user.getChoreography()));
//                    }
//                    return response;
//                })
//                .toList();
//        return new PageImpl<>(responses, pageable, idPage.getTotalElements());
//    }
    public Page<UserResponse> getAllChoreographerOrDancer(
            RoleEnum roleEnum,
            UserFilterRequest filter,
            Pageable pageable) {

        // 1. Lấy IDs đã được sort trong DB (NHANH!)
        Page<Long> idPage = userRepository.findUserIdsByRoleWithPriority(
                roleEnum,
                ACTIVE_STATUS,
                VIP_PERMISSIONS,
                BASE_PERMISSIONS,
                ALL_BOOST_PERMISSIONS,
                pageable
        );

        if (idPage.isEmpty()) {
            return new PageImpl<>(List.of(), pageable, 0);
        }

        // 2. Lấy full data theo IDs (với EntityGraph)
        List<User> users = userRepository.findAllByIdsWithRelations(idPage.getContent());

        // 3. Map theo ID để giữ thứ tự từ DB
        Map<Long, User> userMap = users.stream()
                .collect(Collectors.toMap(User::getId, Function.identity()));

        // 4. Sắp xếp theo thứ tự IDs từ pagination (đã sort từ DB)
        List<User> sortedUsers = idPage.getContent().stream()
                .map(userMap::get)
                .filter(Objects::nonNull)
                .toList();

        List<UserResponse> responses = sortedUsers.stream()
                .map(user -> {
                    UserResponse response = UserMapper.buildUserResponse(user);

                    // Null-safe mapping dancer/choreography
                    if (roleEnum == RoleEnum.DANCER && user.getDancer() != null) {
                        response.setDancer(DancerMapper.buildDancerResponse(user.getDancer()));
                    } else if (roleEnum == RoleEnum.CHOREOGRAPHY && user.getChoreography() != null) {
                        response.setChoreography(
                                ChoreographerMapper.buildChoreographerDetailResponse(user.getChoreography())
                        );
                    }
                    return response;
                })
                .toList();

        return new PageImpl<>(responses, pageable, idPage.getTotalElements());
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
        applicationEventPublisher.publishEvent(
                new UserProfileUpdateEvent(this, user.getUserUUID(), user.getAvatar(), user.getName()));
    }

    @Override
    public User getUserById(Long id) {
        return userRepository.findById(id).orElseThrow(() -> new ApplicationException(ErrorConstant.USER_NOT_FOUND));
    }
}
