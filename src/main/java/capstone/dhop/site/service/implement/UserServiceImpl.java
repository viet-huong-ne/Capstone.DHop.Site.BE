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
import capstone.dhop.site.model.SubscriptionPermission;
import capstone.dhop.site.model.User;
import capstone.dhop.site.model.UserSubscription;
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

import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;

import static capstone.dhop.site.constant.StatusConstant.Subscription.BASE_PUSH_DURATION;
import static capstone.dhop.site.constant.StatusConstant.Subscription.VIP_PUSH_DURATION;

@Service
@RequiredArgsConstructor
@Slf4j(topic = "User Service")
class UserServiceImpl implements UserService {

    private final UserRepository userRepository;
    private final ApplicationEventPublisher applicationEventPublisher;

    private static final Set<String> PUSH_DURATION_KEYS =
            Set.of(BASE_PUSH_DURATION, StatusConstant.Subscription.VIP_PUSH_DURATION);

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

    @Override
    public Page<UserResponse> getAllChoreographerOrDancer(
            RoleEnum roleEnum, UserFilterRequest filter, Pageable pageable) {

        // Lấy phân trang IDs
        Page<Long> idPage = userRepository.findUserIdsByRole(roleEnum, pageable);

        if (idPage.isEmpty()) {
            return new PageImpl<>(List.of(), pageable, 0);
        }

        // Lấy full data theo IDs
        List<User> users = userRepository.findAllByIdsWithRelations(idPage.getContent());

        // Sắp xếp theo thứ tự ID gốc (giữ nguyên thứ tự phân trang)
        Map<Long, User> userMap = users.stream().collect(Collectors.toMap(User::getId, Function.identity()));

        List<User> sortedUsers = idPage.getContent().stream()
                .map(userMap::get)
                .filter(Objects::nonNull)
                .toList();

        List<UserResponse> responses = sortedUsers.stream()
                .sorted((firstUser, secondUser) -> {
                    Set<String> firstUserSubscriptionsPermissions = firstUser.getCurrentUserSubscriptionsPermissions();
                    Set<String> secondUserSubscriptionsPermissions =
                            secondUser.getCurrentUserSubscriptionsPermissions();

                    int firstUserPriority = firstUserSubscriptionsPermissions.contains(VIP_PUSH_DURATION)
                            ? 2
                            : firstUserSubscriptionsPermissions.contains(BASE_PUSH_DURATION) ? 1 : 0;
                    int secondUserPriority = secondUserSubscriptionsPermissions.contains(VIP_PUSH_DURATION)
                            ? 2
                            : secondUserSubscriptionsPermissions.contains(BASE_PUSH_DURATION) ? 1 : 0;

                    if (firstUserPriority != secondUserPriority) {
                        return Integer.compare(secondUserPriority, firstUserPriority);
                    }

                    Instant firstUserBoostCreatedAt = firstUser.getUserSubscriptions().stream()
                            .filter(userSubscription -> userSubscription.getStatus() != null
                                    && StatusEnum.USER_SUBSCRIPTION_ACTIVE
                                    .getName()
                                    .equals(userSubscription.getStatus().getStatusName()))
                            .filter(userSubscription -> userSubscription.getSubscription().getPermissions().stream()
                                    .map(SubscriptionPermission::getPermission)
                                    .anyMatch(PUSH_DURATION_KEYS::contains))
                            .map(UserSubscription::getCreatedAt)
                            .max(Instant::compareTo)
                            .orElse(Instant.MIN);

                    Instant secondUserBoostCreatedAt = secondUser.getUserSubscriptions().stream()
                            .filter(userSubscription -> userSubscription.getStatus() != null
                                    && StatusEnum.USER_SUBSCRIPTION_ACTIVE
                                    .getName()
                                    .equals(userSubscription.getStatus().getStatusName()))
                            .filter(userSubscription -> userSubscription.getSubscription().getPermissions().stream()
                                    .map(SubscriptionPermission::getPermission)
                                    .anyMatch(PUSH_DURATION_KEYS::contains))
                            .map(UserSubscription::getCreatedAt)
                            .max(Instant::compareTo)
                            .orElse(Instant.MIN);

                    return secondUserBoostCreatedAt.compareTo(firstUserBoostCreatedAt);
                })
                .map(user -> {
                    UserResponse userResponse = UserMapper.buildUserResponse(user);
                    switch (roleEnum) {
                        case DANCER -> userResponse.setDancer(DancerMapper.buildDancerResponse(user.getDancer()));
                        case CHOREOGRAPHY -> userResponse.setChoreography(
                                ChoreographerMapper.buildChoreographerDetailResponse(user.getChoreography()));
                        default -> {
                        }
                    }
                    return userResponse;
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
