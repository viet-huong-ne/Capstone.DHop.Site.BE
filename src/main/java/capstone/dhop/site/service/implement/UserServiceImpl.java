package capstone.dhop.site.service.implement;

import static capstone.dhop.site.constant.StatusConstant.Subscription.BASE_PUSH_DURATION;
import static capstone.dhop.site.constant.StatusConstant.Subscription.VIP_PUSH_DURATION;
import static capstone.dhop.site.model.enums.StatusEnum.USER_SUBSCRIPTION_ACTIVE;

import capstone.dhop.site.dto.request.chat.SearchUserRequest;
import capstone.dhop.site.dto.request.user.UserFilterRequest;
import capstone.dhop.site.dto.request.user.UserUpdateRequest;
import capstone.dhop.site.dto.response.choreographer.ChoreographerDetailResponse;
import capstone.dhop.site.dto.response.dancer.DancerDetailResponse;
import capstone.dhop.site.dto.response.staff.StaffDetailResponse;
import capstone.dhop.site.dto.response.user.CurrentUserInfoResponse;
import capstone.dhop.site.dto.response.user.UserDetailResponse;
import capstone.dhop.site.dto.response.user.UserResponse;
import capstone.dhop.site.event.UserProfileUpdateEvent;
import capstone.dhop.site.exception.ApplicationException;
import capstone.dhop.site.exception.ErrorConstant;
import capstone.dhop.site.mapper.*;
import capstone.dhop.site.model.*;
import capstone.dhop.site.model.enums.RoleEnum;
import capstone.dhop.site.model.enums.StatusEnum;
import capstone.dhop.site.repository.BookingFeedbackRepository;
import capstone.dhop.site.repository.ChoreographyRepository;
import capstone.dhop.site.repository.DancerRepository;
import capstone.dhop.site.repository.UserRepository;
import capstone.dhop.site.service.interfaces.BookingLimitService;
import capstone.dhop.site.service.interfaces.UserService;
import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.hibernate.Hibernate;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Slf4j(topic = "User Service")
class UserServiceImpl implements UserService {

    private final UserRepository userRepository;
    private final ChoreographyRepository choreographyRepository;
    private final DancerRepository dancerRepository;
    private final BookingFeedbackRepository bookingFeedbackRepository;
    private final ApplicationEventPublisher applicationEventPublisher;
    private final BookingLimitService bookingLimitService;

    private static final String USER_SUBSCRIPTION_ACTIVE_NAME = USER_SUBSCRIPTION_ACTIVE.getName();
    private static final List<String> VIP_PERMISSIONS = List.of(VIP_PUSH_DURATION);
    private static final List<String> BASE_PERMISSIONS = List.of(BASE_PUSH_DURATION);
    private static final List<String> ALL_BOOST_PERMISSIONS = List.of(VIP_PUSH_DURATION, BASE_PUSH_DURATION);
    private static final String DANCER_STATUS_ACTIVE = "DANCER_ACTIVE";
    private static final String CHOREOGRAPHER_STATUS_ACTIVE = "CHOREOGRAPHER_ACTIVE";

    @Override
    public Page<UserDetailResponse> getAllUser() {
        List<User> users = userRepository.findAllUsers();
        return new PageImpl<>(users.stream()
                .filter(user -> !user.hasRole(RoleEnum.STAFF))
                .filter(user -> !user.hasRole(RoleEnum.ADMIN))
                .map(UserMapper::from)
                .toList());
    }

    @Override
    public List<UserDetailResponse> searchUser(SearchUserRequest request) {
        String userUUID = SecurityContextHolder.getContext().getAuthentication().getName();
        return userRepository.findUsersByName("%" + request.getKeyword() + "%").stream()
                .filter(user -> !user.getUserUUID().equals(userUUID))
                .filter(user -> user.getStatus() == null
                        || !StatusEnum.USER_BANNED
                                .getName()
                                .equals(user.getStatus().getStatusName()))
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

        CurrentUserInfoResponse response = UserMapper.buildCurrentUserInfoResponse(user);

        if (user.hasRole(RoleEnum.CHOREOGRAPHY)) {
            return buildChoreographerResponse(user);
        }

        if (user.hasRole(RoleEnum.DANCER)) {
            return buildDancerResponse(user);
        }

        // USER role
        response.setProfileEmpty(false);
        response.setPerformanceEmpty(false);
        response.setProfileCompleted(true);
        return response;
    }

    private CurrentUserInfoResponse buildChoreographerResponse(User user) {
        Optional<Choreography> optionalChoreography = choreographyRepository.findByUserIdWithProfiles(user.getId());

        CurrentUserInfoResponse response =
                UserMapper.buildCurrentUserInfoResponseWithChoreographerProfile(user, optionalChoreography.isEmpty());

        boolean performanceEmpty = optionalChoreography
                .map(ch -> ch.getPerformances() == null || ch.getPerformances().isEmpty())
                .orElse(true);
        response.setPerformanceEmpty(performanceEmpty);

        boolean profileEmpty = !validateProfileOfChoreographer(optionalChoreography);
        response.setProfileEmpty(profileEmpty);

        boolean profileCompleted = optionalChoreography
                .map(ch -> !profileEmpty && !performanceEmpty)
                .orElse(false);
        response.setProfileCompleted(profileCompleted);

        optionalChoreography.ifPresent(ch -> {
            ChoreographerDetailResponse detail = ChoreographerMapper.buildChoreographerDetailResponse(ch);
            detail.setProfiles(ch.getProfiles().stream()
                    .map(ChoreographerProfileMapper::build)
                    .toList());
            response.setChoreography(detail);
        });

        return response;
    }

    private CurrentUserInfoResponse buildDancerResponse(User user) {
        Optional<Dancer> optionalDancer = dancerRepository.findDancerByUserId(user.getId());

        CurrentUserInfoResponse response =
                UserMapper.buildCurrentUserInfoResponseWithDancerProfile(user, optionalDancer.isEmpty());

        boolean performanceEmpty = optionalDancer
                .map(d -> d.getPerformances() == null || d.getPerformances().isEmpty())
                .orElse(true);
        response.setPerformanceEmpty(performanceEmpty);

        boolean profileEmpty = !validateProfileOfDancer(optionalDancer);
        response.setProfileEmpty(profileEmpty);

        boolean profileCompleted =
                optionalDancer.map(d -> !profileEmpty && !performanceEmpty).orElse(false);
        response.setProfileCompleted(profileCompleted);

        optionalDancer.ifPresent(d -> {
            DancerDetailResponse detail = DancerMapper.buildDancerResponse(d);
            detail.setProfiles(
                    d.getProfiles().stream().map(DancerProfileMapper::build).toList());
            response.setDancer(detail);
        });

        return response;
    }

    @Override
    @Transactional(readOnly = true)
    public Page<UserResponse> getAllChoreographerOrDancer(
            RoleEnum roleEnum, UserFilterRequest filter, Pageable pageable) {

        String nameFilter =
                (filter.getName() != null && !filter.getName().trim().isEmpty())
                        ? filter.getName().trim()
                        : null;
        List<Long> filterAreas =
                (filter.getAreas() != null && !filter.getAreas().isEmpty()) ? filter.getAreas() : null;
        List<Long> filterDanceType =
                (filter.getDanceTypes() != null && !filter.getDanceTypes().isEmpty()) ? filter.getDanceTypes() : null;

        Page<Long> idPage = userRepository.findUserIdsByRoleWithPriority(
                roleEnum,
                USER_SUBSCRIPTION_ACTIVE_NAME,
                VIP_PERMISSIONS,
                BASE_PERMISSIONS,
                ALL_BOOST_PERMISSIONS,
                CHOREOGRAPHER_STATUS_ACTIVE,
                DANCER_STATUS_ACTIVE,
                nameFilter,
                filterAreas,
                filterDanceType,
                pageable);

        if (idPage.isEmpty()) {
            return new PageImpl<>(List.of(), pageable, 0);
        }

        List<Long> userIds = idPage.getContent();

        List<Object[]> avgRows = bookingFeedbackRepository.findAverageRatingByUserIds(userIds);
        Map<Long, Double> avgMap = avgRows.stream()
                .collect(Collectors.toMap(
                        r -> ((Number) r[0]).longValue(), r -> r[1] == null ? 0.0 : ((Number) r[1]).doubleValue()));

        List<User> users = userRepository.findBasicUsersByIds(userIds).stream()
                .filter(user -> user.getStatus() == null
                        || !StatusEnum.USER_BANNED
                                .getName()
                                .equals(user.getStatus().getStatusName()))
                .toList();

        final Map<Long, Dancer> dancerMap;
        final Map<Long, Choreography> choreographyMap;

        if (roleEnum == RoleEnum.DANCER) {
            List<Dancer> dancers = dancerRepository.findByUserIdsWithBasicInfo(userIds);
            dancerRepository.fetchFullProfilesByUserIds(userIds);

            // Initialize ElementCollections for profiles to avoid lazy initialization exception
            for (Dancer dancer : dancers) {
                initializeDancerProfileElementCollections(dancer);
            }

            dancerMap =
                    dancers.stream().collect(Collectors.toMap(d -> d.getUser().getId(), Function.identity()));
            choreographyMap = Collections.emptyMap();

        } else if (roleEnum == RoleEnum.CHOREOGRAPHY) {
            List<Choreography> chs = choreographyRepository.findByUserIdsWithBasicInfo(userIds);
            choreographyRepository.fetchFullProfilesByUserIds(userIds);

            // Initialize ElementCollections for profiles to avoid lazy initialization exception
            for (Choreography choreography : chs) {
                initializeChoreographyProfileElementCollections(choreography);
            }

            choreographyMap =
                    chs.stream().collect(Collectors.toMap(c -> c.getUser().getId(), Function.identity()));
            dancerMap = Collections.emptyMap();
        } else {
            dancerMap = Collections.emptyMap();
            choreographyMap = Collections.emptyMap();
        }

        Map<Long, User> userMap = users.stream().collect(Collectors.toMap(User::getId, Function.identity()));

        // Batch check booking limits để tránh N+1 queries
        Map<Long, Boolean> bookingLimitMap = bookingLimitService.canAcceptNewBookingBatch(users);

        List<UserResponse> responses = userIds.stream()
                .map(userId -> {
                    User user = userMap.get(userId);
                    if (user == null) return null;

                    Double rounded = Math.round(avgMap.getOrDefault(userId, 0.0) * 10.0) / 10.0;
                    boolean canAccept = bookingLimitMap.getOrDefault(userId, false);

                    if (roleEnum == RoleEnum.DANCER) {
                        Dancer dancer = dancerMap.get(userId);
                        UserResponse userResponse = UserMapper.buildUserResponseWithDancerProfile(user, dancer == null);
                        userResponse.setAverageRating(rounded);
                        userResponse.setCanAcceptNewBooking(canAccept);

                        if (dancer != null) {
                            DancerDetailResponse detailResponse = DancerMapper.buildDancerResponse(dancer);
                            detailResponse.setProfiles(dancer.getProfiles().stream()
                                    .map(DancerProfileMapper::build)
                                    .toList());
                            detailResponse.setAverageRating(rounded);
                            detailResponse.setCanAcceptNewBooking(canAccept);
                            userResponse.setDancer(detailResponse);
                        }
                        return userResponse;

                    } else if (roleEnum == RoleEnum.CHOREOGRAPHY) {
                        Choreography choreography = choreographyMap.get(userId);
                        UserResponse userResponse =
                                UserMapper.buildUserResponseWithChoreographerProfile(user, choreography == null);
                        userResponse.setAverageRating(rounded);
                        userResponse.setCanAcceptNewBooking(canAccept);

                        if (choreography != null) {
                            ChoreographerDetailResponse detail =
                                    ChoreographerMapper.buildChoreographerDetailResponse(choreography);
                            detail.setProfiles(choreography.getProfiles().stream()
                                    .map(ChoreographerProfileMapper::build)
                                    .toList());
                            detail.setAverageRating(rounded);
                            detail.setCanAcceptNewBooking(canAccept);
                            userResponse.setChoreography(detail);
                        }
                        return userResponse;
                    }

                    UserResponse response = UserMapper.buildUserResponse(user);
                    response.setAverageRating(rounded);
                    return response;
                })
                .filter(Objects::nonNull)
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

    @Override
    public Page<StaffDetailResponse> getAllStaff() {
        List<User> users = userRepository.findAllUsers().stream()
                .filter(x -> x.hasRole(RoleEnum.STAFF))
                .toList();
        return new PageImpl<>(users.stream().map(StaffMapper::from).toList());
    }

    @Override
    public User getUserByUUID(String uuid) {
        User user = userRepository
                .findByUserUUID(uuid)
                .orElseThrow(() -> new ApplicationException(ErrorConstant.USER_NOT_FOUND));
        return user;
    }

    private Boolean validateProfileOfChoreographer(Optional<Choreography> optionalChoreographer) {
        return optionalChoreographer
                .map(ch -> isNotBlank(ch.getNickName())
                        && ch.getUser() != null
                        && isNotBlank(ch.getUser().getPhone())
                        && ch.getAreas() != null
                        && !ch.getAreas().isEmpty()
                        && ch.getUser() != null
                        && isNotBlank(ch.getUser().getAvatar())
                        && isNotBlank(ch.getAbout())
                        && ch.getDanceTypes() != null
                        && !ch.getDanceTypes().isEmpty()
                        && ch.getPrice() != null
                        && isNotBlank(ch.getBusinessLicense())
                        && isNotBlank(ch.getIdentificationDocument())
                        && isNotBlank(ch.getBankAccount())
                        && ch.getYearExperience() != null)
                .orElse(false);
    }

    private Boolean validateProfileOfDancer(Optional<Dancer> optionalDancer) {
        return optionalDancer
                .map(dancer -> isNotBlank(dancer.getDanceCrewName())
                        && dancer.getUser() != null
                        && isNotBlank(dancer.getUser().getPhone())
                        && dancer.getAreas() != null
                        && !dancer.getAreas().isEmpty()
                        && dancer.getUser() != null
                        && isNotBlank(dancer.getUser().getAvatar())
                        && isNotBlank(dancer.getAbout())
                        && dancer.getDanceTypes() != null
                        && !dancer.getDanceTypes().isEmpty()
                        && dancer.getPrice() != null
                        && dancer.getTeamSize() != null
                        && isNotBlank(dancer.getBusinessLicense())
                        && isNotBlank(dancer.getIdentificationDocument())
                        && isNotBlank(dancer.getBankAccount())
                        && dancer.getYearExperience() != null)
                .orElse(false);
    }

    private boolean isNotBlank(String str) {
        return str != null && !str.trim().isEmpty();
    }

    /**
     * Initialize ElementCollections for Dancer profiles to avoid lazy initialization exception
     */
    private void initializeDancerProfileElementCollections(Dancer dancer) {
        if (dancer == null) {
            return;
        }
        Hibernate.initialize(dancer.getProfiles());
        if (dancer.getProfiles() != null && !dancer.getProfiles().isEmpty()) {
            for (DancerProfile profile : dancer.getProfiles()) {
                // Force initialize ElementCollections
                Hibernate.initialize(profile.getVideos());
                Hibernate.initialize(profile.getImages());
                Hibernate.initialize(profile.getAchievements());
                Hibernate.initialize(profile.getExperiences());
            }
        }
    }

    /**
     * Initialize ElementCollections for Choreography profiles to avoid lazy initialization exception
     */
    private void initializeChoreographyProfileElementCollections(Choreography choreography) {
        if (choreography == null) {
            return;
        }
        Hibernate.initialize(choreography.getProfiles());
        if (choreography.getProfiles() != null && !choreography.getProfiles().isEmpty()) {
            for (ChoreographerProfile profile : choreography.getProfiles()) {
                // Force initialize ElementCollections
                Hibernate.initialize(profile.getVideos());
                Hibernate.initialize(profile.getImages());
                Hibernate.initialize(profile.getAchievements());
                Hibernate.initialize(profile.getExperiences());
            }
        }
    }
}
