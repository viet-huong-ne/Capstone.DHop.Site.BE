package capstone.dhop.site.service.implement;

import capstone.dhop.site.constant.StatusConstant;
import capstone.dhop.site.dto.request.chat.SearchUserRequest;
import capstone.dhop.site.dto.request.user.UserFilterRequest;
import capstone.dhop.site.dto.request.user.UserUpdateRequest;
import capstone.dhop.site.dto.response.choreographer.ChoreographerDetailResponse;
import capstone.dhop.site.dto.response.dancer.DancerDetailResponse;
import capstone.dhop.site.dto.response.subscription.SubscriptionResponse;
import capstone.dhop.site.dto.response.user.CurrentUserInfoResponse;
import capstone.dhop.site.dto.response.user.UserDetailResponse;
import capstone.dhop.site.dto.response.user.UserResponse;
import capstone.dhop.site.event.UserProfileUpdateEvent;
import capstone.dhop.site.exception.ApplicationException;
import capstone.dhop.site.exception.ErrorConstant;
import capstone.dhop.site.mapper.*;
import capstone.dhop.site.model.Choreography;
import capstone.dhop.site.model.Dancer;
import capstone.dhop.site.model.User;
import capstone.dhop.site.model.UserSubscription;
import capstone.dhop.site.model.enums.RoleEnum;
import capstone.dhop.site.model.enums.StatusEnum;
import capstone.dhop.site.repository.*;
import capstone.dhop.site.service.interfaces.UserService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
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
    private final ChoreographyRepository choreographyRepository;
    private final DancerRepository dancerRepository;
    private final BookingFeedbackRepository bookingFeedbackRepository;
    private final UserSubscriptionRepository userSubscriptionRepository;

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
    @Transactional
    public CurrentUserInfoResponse getCurrentUserInfo() {
        String userUUID = SecurityContextHolder.getContext().getAuthentication().getName();
        User user = userRepository
                .findByUserUUID(userUUID)
                .orElseThrow(() -> new ApplicationException(ErrorConstant.USER_NOT_FOUND));

        UserSubscription userSubscription = userSubscriptionRepository.getByUserId(user.getId())
                .orElse(null);

        Set<SubscriptionResponse> subscriptionResponses = null;

        if (userSubscription != null) {
            var subscriptionEntity = userSubscription.getSubscription();

            SubscriptionResponse subDto = SubscriptionMapper.build(subscriptionEntity);

            subscriptionResponses = Set.of(subDto);
        }

        if (user.hasRole(RoleEnum.CHOREOGRAPHY)) {
            Optional<Choreography> optionalChoreographer = choreographyRepository.findByUserIdWithProfiles(user.getId());
            CurrentUserInfoResponse userResponse = UserMapper.buildCurrentUserInfoResponseWithChoreographerProfile(user, optionalChoreographer.isEmpty());

            userResponse.setSubscriptions(subscriptionResponses);

            boolean performanceEmpty = optionalChoreographer
                    .map(ch -> ch.getPerformances() == null || ch.getPerformances().isEmpty())
                    .orElse(true);
            userResponse.setPerformanceEmpty(performanceEmpty);

            optionalChoreographer.ifPresent(choreography -> {
                ChoreographerDetailResponse detail = ChoreographerMapper.buildChoreographerDetailResponse(choreography);
                detail.setProfiles(choreography.getProfiles().stream().map(ChoreographerProfileMapper::build).toList());
                userResponse.setChoreography(detail);
            });
            return userResponse;
        }

        if (user.hasRole(RoleEnum.DANCER)) {
            Optional<Dancer> optionalDancer = dancerRepository.findDancerByUserId(user.getId());
            CurrentUserInfoResponse userResponse = UserMapper.buildCurrentUserInfoResponseWithDancerProfile(user, optionalDancer.isEmpty());

            userResponse.setSubscriptions(subscriptionResponses);

            boolean performanceEmpty = optionalDancer
                    .map(d -> d.getPerformances() == null || d.getPerformances().isEmpty())
                    .orElse(true);
            userResponse.setPerformanceEmpty(performanceEmpty);

            optionalDancer.ifPresent(dancer -> {
                DancerDetailResponse detailResponse = DancerMapper.buildDancerResponse(dancer);
                detailResponse.setProfiles(dancer.getProfiles().stream().map(DancerProfileMapper::build).toList());
                userResponse.setDancer(detailResponse);
            });
            return userResponse;
        }

        return UserMapper.buildCurrentUserInfoResponse(user);
    }

    @Override
    public Page<UserResponse> getAllChoreographerOrDancer(
            RoleEnum roleEnum,
            UserFilterRequest filter,
            Pageable pageable) {

        String nameFilter = (filter.getName() != null && !filter.getName().trim().isEmpty())
                ? filter.getName().trim()
                : null;

        List<Long> filterAreas = (filter.getAreas() != null && !filter.getAreas().isEmpty())
                ? filter.getAreas()
                : null;

        Page<Long> idPage = userRepository.findUserIdsByRoleWithPriority(
                roleEnum,
                ACTIVE_STATUS,
                VIP_PERMISSIONS,
                BASE_PERMISSIONS,
                ALL_BOOST_PERMISSIONS,
                nameFilter,
                filterAreas,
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

                    // Calculate average rating
                    Double averageRating = bookingFeedbackRepository.calculateAverageRatingByUserId(user.getId());
                    Double roundedRating = averageRating != null ? Math.round(averageRating * 10.0) / 10.0 : 0.0;
                    response.setAverageRating(roundedRating);

                    // Null-safe mapping dancer/choreography
                    if (roleEnum == RoleEnum.DANCER && user.getDancer() != null) {
                        Optional<Dancer> optionalDancer = dancerRepository.findDancerByUserId(user.getId());
                        UserResponse userResponse = UserMapper.buildUserResponseWithDancerProfile(user, optionalDancer.isEmpty());
                        userResponse.setAverageRating(roundedRating);
                        optionalDancer.ifPresent(dancer -> {
                            DancerDetailResponse detailResponse = DancerMapper.buildDancerResponse(dancer);
                            detailResponse.setProfiles(dancer.getProfiles().stream().map(DancerProfileMapper::build).toList());
                            detailResponse.setAverageRating(roundedRating);
                            userResponse.setDancer(detailResponse);
                        });
                        return userResponse;
                    } else if (roleEnum == RoleEnum.CHOREOGRAPHY && user.getChoreography() != null) {
                        Optional<Choreography> maybeChoreo = choreographyRepository.findByUserIdWithProfiles(user.getId());
                        UserResponse userResponse = UserMapper.buildUserResponseWithChoreographerProfile(user, maybeChoreo.isEmpty());
                        userResponse.setAverageRating(roundedRating);
                        maybeChoreo.ifPresent(choreography -> {
                            ChoreographerDetailResponse detail = ChoreographerMapper.buildChoreographerDetailResponse(choreography);
                            detail.setProfiles(choreography.getProfiles().stream().map(ChoreographerProfileMapper::build).toList());
                            detail.setAverageRating(roundedRating);
                            userResponse.setChoreography(detail);
                        });
                        return userResponse;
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
