package capstone.dhop.site.service.implement;

import static capstone.dhop.site.constant.StatusConstant.Subscription.*;
import static capstone.dhop.site.mapper.SubscriptionMapper.buildSubscriptionPermission;
import static org.springframework.data.domain.Sort.Direction;

import capstone.dhop.site.dto.PageResponse;
import capstone.dhop.site.dto.request.subscription.SubscriptionPermissionRequest;
import capstone.dhop.site.dto.request.subscription.SubscriptionRequest;
import capstone.dhop.site.dto.response.subscription.BoostedPerformerResponse;
import capstone.dhop.site.dto.response.subscription.StaffUserSubscriptionResponse;
import capstone.dhop.site.dto.response.subscription.SubscriptionResponse;
import capstone.dhop.site.exception.ApplicationException;
import capstone.dhop.site.exception.ErrorConstant;
import capstone.dhop.site.mapper.SubscriptionMapper;
import capstone.dhop.site.model.*;
import capstone.dhop.site.model.enums.RoleEnum;
import capstone.dhop.site.model.enums.StatusEnum;
import capstone.dhop.site.repository.BookingFeedbackRepository;
import capstone.dhop.site.repository.SubscriptionRepository;
import capstone.dhop.site.repository.UserSubscriptionRepository;
import capstone.dhop.site.service.interfaces.PaginationService;
import capstone.dhop.site.service.interfaces.StatusHelperService;
import capstone.dhop.site.service.interfaces.SubscriptionService;
import java.math.BigDecimal;
import java.util.*;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Slf4j(topic = "Subscription Service")
class SubscriptionServiceImpl implements SubscriptionService {

    private final SubscriptionRepository subscriptionRepository;
    private final StatusHelperService statusHelperService;
    private final UserSubscriptionRepository userSubscriptionRepository;
    private final BookingFeedbackRepository bookingFeedbackRepository;
    private final PaginationService paginationService;

    private static final List<String> VIP_SUBSCRIPTION_CODES = List.of(DANCER_VIP, CHOREOGRAPHER_VIP);
    private static final List<String> BOOST_SUBSCRIPTION_CODES = List.of(BASE_BOOST, VIP_BOOST);

    @Transactional
    public SubscriptionResponse createSubscription(SubscriptionRequest request) {
        if (subscriptionRepository.existsByName(request.getName())) {
            throw new ApplicationException(ErrorConstant.SUBSCRIPTION_EXIST);
        }

        Subscription subscription = SubscriptionMapper.build(request);
        Status status = statusHelperService.get(StatusEnum.SUBSCRIPTION_ACTIVE);
        subscription.setStatus(status);
        subscription.addPermissions(request.getPermissions());

        return SubscriptionMapper.build(subscriptionRepository.save(subscription));
    }

    @Override
    @Transactional
    public List<SubscriptionResponse> getAllSubscriptions() {
        return subscriptionRepository.getAllByStatus(statusHelperService.get(StatusEnum.SUBSCRIPTION_ACTIVE)).stream()
                .map(SubscriptionMapper::build)
                .toList();
    }

    @Override
    @Transactional
    public Optional<Subscription> getSubscription(Long id) {
        return subscriptionRepository.findBySubscriptionId(id);
    }

    @Override
    @Transactional
    public SubscriptionResponse updateSubscription(Long id, SubscriptionRequest request) {
        Subscription subscription = subscriptionRepository
                .findBySubscriptionId(id)
                .orElseThrow(() -> new ApplicationException(ErrorConstant.SUBSCRIPTION_NOT_FOUND));

        subscription.setContent(request.getContent());
        subscription.setDuration(request.getDuration());
        subscription.setName(request.getName());
        subscription.setPrice(request.getPrice());

        subscription.clearPermissions();

        subscription.addPermissions(request.getPermissions());

        return SubscriptionMapper.build(subscriptionRepository.save(subscription));
    }

    @Override
    @Transactional
    public void deleteSubscription(Long id) {
        Subscription subscription = subscriptionRepository
                .findBySubscriptionId(id)
                .orElseThrow(() -> new ApplicationException(ErrorConstant.SUBSCRIPTION_NOT_FOUND));
        // Ngừng bán gói: chuyển sang INACTIVE nhưng giữ lại permissions
        // để các user đã mua vẫn tiếp tục sử dụng quyền lợi cho tới khi hết hạn.
        subscription.setStatus(statusHelperService.get(StatusEnum.SUBSCRIPTION_INACTIVE));
        subscriptionRepository.save(subscription);
    }

    @Override
    @Transactional
    public SubscriptionResponse addPermissionToExistSubscription(Long id, Set<SubscriptionPermissionRequest> requests) {
        Subscription subscription = subscriptionRepository
                .findBySubscriptionId(id)
                .orElseThrow(() -> new ApplicationException(ErrorConstant.SUBSCRIPTION_NOT_FOUND));
        subscription.addPermissions(requests);
        return SubscriptionMapper.build(subscriptionRepository.save(subscription));
    }

    @Override
    @Transactional
    public SubscriptionResponse removePermissionToExistsSubscription(Long id, String permission) {
        Subscription subscription = subscriptionRepository
                .findBySubscriptionId(id)
                .orElseThrow(() -> new ApplicationException(ErrorConstant.SUBSCRIPTION_NOT_FOUND));
        subscription.removePermission(permission);
        return SubscriptionMapper.build(subscriptionRepository.save(subscription));
    }

    @Override
    public void defaultSubscriptionPack() {
        boolean existsBaseSubscription = subscriptionRepository.existsByName(BASE);
        if (!existsBaseSubscription) {
            createSubscription(
                    BASE,
                    BigDecimal.ZERO,
                    30,
                    "Gói cơ bản",
                    Set.of(
                            buildSubscriptionPermission(BASE_MAX_TEAM_SIZE, 15),
                            buildSubscriptionPermission(BASE_MAX_BOOKING, 4)));
        }

        boolean existDancerVipSubscription = subscriptionRepository.existsByName(DANCER_VIP);
        if (!existDancerVipSubscription) {
            createSubscription(
                    DANCER_VIP,
                    BigDecimal.valueOf(50000),
                    30,
                    "Gói cao cấp dành cho nhóm nhảy",
                    Set.of(
                            buildSubscriptionPermission(VIP_MAX_TEAM_SIZE, 999),
                            buildSubscriptionPermission(VIP_MAX_BOOKING, 999),
                            buildSubscriptionPermission(URGENT_BOOKING, 1),
                            buildSubscriptionPermission(VIEW_STATISTICS, 1)));
        }

        boolean existsBaseBoost = subscriptionRepository.existsByName(BASE_BOOST);
        if (!existsBaseBoost) {
            createSubscription(
                    BASE_BOOST,
                    BigDecimal.valueOf(19000),
                    1,
                    "Gói đẩy tin cơ bản",
                    Set.of(buildSubscriptionPermission(BASE_PUSH_DURATION, 1)));
        }
        boolean existsVipBoost = subscriptionRepository.existsByName(VIP_BOOST);
        if (!existsVipBoost) {
            createSubscription(
                    VIP_BOOST,
                    BigDecimal.valueOf(59000),
                    3,
                    "Gói đẩy tin cao cấp",
                    Set.of(buildSubscriptionPermission(VIP_PUSH_DURATION, 3)));
        }
        boolean existsChoreographerSubscription = subscriptionRepository.existsByName(CHOREOGRAPHER_VIP);
        if (!existsChoreographerSubscription) {
            createSubscription(
                    CHOREOGRAPHER_VIP,
                    BigDecimal.valueOf(35000),
                    30,
                    "Gói cao cấp dành cho biên đạo",
                    Set.of(
                            buildSubscriptionPermission(VIP_MAX_BOOKING, 999),
                            buildSubscriptionPermission(URGENT_BOOKING, 1),
                            buildSubscriptionPermission(VIEW_STATISTICS, 1)));
            ;
        }
    }

    @Override
    public Subscription getBaseSubscription(String name) {
        return subscriptionRepository
                .findByName(name)
                .orElseGet(() -> createSubscription(
                        BASE,
                        BigDecimal.ZERO,
                        30,
                        "Gói cơ bản",
                        Set.of(
                                buildSubscriptionPermission(BASE_MAX_BOOKING, 4),
                                buildSubscriptionPermission(BASE_MAX_TEAM_SIZE, 15))));
    }

    @Override
    public PageResponse<List<StaffUserSubscriptionResponse>> getVipMembershipSubscribers(
            int pageNo, int pageSize, RoleEnum role, String sortBy) {
        validateRoleFilter(role);
        return buildSubscriptionResponse(pageNo, pageSize, sortBy, VIP_SUBSCRIPTION_CODES, role);
    }

    @Override
    public PageResponse<List<StaffUserSubscriptionResponse>> getBoostSubscribers(
            int pageNo, int pageSize, RoleEnum role, String sortBy) {
        validateRoleFilter(role);
        return buildSubscriptionResponse(pageNo, pageSize, sortBy, BOOST_SUBSCRIPTION_CODES, role);
    }

    @Override
    @Transactional(readOnly = true)
    public List<BoostedPerformerResponse> getBoostHighlightPerformers(RoleEnum role, int limit) {
        validateRoleFilter(role);
        int effectiveLimit = limit <= 0 ? 8 : Math.min(limit, 50);

        String statusName = StatusEnum.USER_SUBSCRIPTION_ACTIVE.getName();
        List<String> vipNames = List.of(VIP_BOOST);
        List<String> baseNames = List.of(BASE_BOOST);
        String roleStr = role != null ? role.name() : null;
        // Fetch VIP subscriptions first, ordered by createdAt DESC
        Pageable vipPageable = PageRequest.of(0, effectiveLimit, Sort.by(Direction.DESC, "createdAt"));
        Page<UserSubscription> vipPage = userSubscriptionRepository.findActiveSubscriptionsByNamesAndRole(
                vipNames, statusName, roleStr, vipPageable);
        List<UserSubscription> vipList = vipPage.getContent();

        Set<Long> boostedUserIds =
                vipList.stream().map(us -> us.getUser().getId()).collect(Collectors.toSet());

        List<UserSubscription> selectedSubs = new ArrayList<>(vipList);

        int remaining = effectiveLimit - vipList.size();
        if (remaining > 0) {
            int baseFetchSize = remaining * 10;
            Pageable basePageable = PageRequest.of(0, baseFetchSize, Sort.by(Direction.DESC, "createdAt"));
            Page<UserSubscription> basePage = userSubscriptionRepository.findActiveSubscriptionsByNamesAndRole(
                    baseNames, statusName, roleStr, basePageable);

            List<UserSubscription> baseList = basePage.getContent().stream()
                    .filter(us -> !boostedUserIds.contains(us.getUser().getId()))
                    .limit(remaining)
                    .toList();
            selectedSubs.addAll(baseList);
        }

        if (selectedSubs.isEmpty()) {
            return List.of();
        }

        List<Long> userIds =
                selectedSubs.stream().map(us -> us.getUser().getId()).distinct().toList();

        var ratingMap = fetchAverageRatings(userIds);

        return selectedSubs.stream()
                .map(us -> {
                    RoleEnum effectiveRole = role;
                    if (effectiveRole == null) {
                        effectiveRole = us.getUser().getDancer() != null ? RoleEnum.DANCER : RoleEnum.CHOREOGRAPHY;
                    }
                    return toBoostedPerformerResponse(us, effectiveRole, ratingMap);
                })
                .toList();
    }

    private Subscription createSubscription(
            String name,
            BigDecimal price,
            Integer duration,
            String content,
            Set<SubscriptionPermissionRequest> permissions) {
        Subscription subscription = Subscription.builder()
                .content(content)
                .duration(duration)
                .name(name)
                .price(price)
                .status(statusHelperService.get(StatusEnum.SUBSCRIPTION_ACTIVE))
                .build();
        subscription.addPermissions(permissions);
        return subscriptionRepository.save(subscription);
    }

    private PageResponse<List<StaffUserSubscriptionResponse>> buildSubscriptionResponse(
            int pageNo, int pageSize, String sortBy, List<String> subscriptionCodes, RoleEnum role) {
        String effectiveSort = (sortBy == null || sortBy.isBlank()) ? "fromDate,DESC" : sortBy;
        String roleStr = role != null ? role.name() : null;
        return paginationService.getPaginatedResponse(
                pageNo, pageSize, effectiveSort, pageable -> userSubscriptionRepository
                        .findActiveSubscriptionsByNamesAndRole(
                                subscriptionCodes, StatusEnum.USER_SUBSCRIPTION_ACTIVE.getName(), roleStr, pageable)
                        .map(us -> toStaffUserSubscriptionResponse(us, role)));
    }

    private StaffUserSubscriptionResponse toStaffUserSubscriptionResponse(UserSubscription us, RoleEnum roleFilter) {
        User user = us.getUser();
        Subscription subscription = us.getSubscription();
        Dancer dancer = user.getDancer();
        Choreography choreography = user.getChoreography();
        RoleEnum resolvedRole = roleFilter != null ? roleFilter : inferRole(dancer, choreography);
        BigDecimal subscriptionPrice = subscription.getPrice();
        boolean isActive = StatusEnum.USER_SUBSCRIPTION_ACTIVE
                .getName()
                .equals(us.getStatus().getStatusName());

        return StaffUserSubscriptionResponse.builder()
                .userSubscriptionId(us.getId())
                .purchasedAt(us.getCreatedAt())
                .activatedAt(us.getFromDate())
                .expiredAt(us.getToDate())
                .active(isActive)
                .statusName(us.getStatus().getStatusName())
                .subscriptionId(subscription.getId())
                .subscriptionCode(subscription.getName())
                .subscriptionDisplayName(subscription.getContent())
                .subscriptionDescription(subscription.getContent())
                .subscriptionDurationDays(subscription.getDuration())
                .subscriptionPrice(subscriptionPrice)
                .transactionAmount(subscriptionPrice)
                .transactionNote("Mua gói đăng ký qua ví nội bộ")
                .userId(user.getId())
                .userUuid(user.getUserUUID())
                .userName(user.getName())
                .email(user.getEmail())
                .phone(user.getPhone())
                .avatar(user.getAvatar())
                .role(resolvedRole)
                .danceCrewName(dancer != null ? dancer.getDanceCrewName() : null)
                .dancerTeamSize(dancer != null ? dancer.getTeamSize() : null)
                .dancerYearExperience(dancer != null ? dancer.getYearExperience() : null)
                .dancerServicePrice(dancer != null ? dancer.getPrice() : null)
                .choreographerNickName(choreography != null ? choreography.getNickName() : null)
                .choreographerYearExperience(choreography != null ? choreography.getYearExperience() : null)
                .choreographerServicePrice(choreography != null ? choreography.getPrice() : null)
                .build();
    }

    private BoostedPerformerResponse toBoostedPerformerResponse(
            UserSubscription us, RoleEnum roleFilter, Map<Long, Double> ratingMap) {
        User user = us.getUser();
        Dancer dancer = user.getDancer();
        Choreography choreography = user.getChoreography();
        RoleEnum resolvedRole = roleFilter != null ? roleFilter : inferRole(dancer, choreography);
        Long performerId = dancer != null ? dancer.getId() : choreography != null ? choreography.getId() : null;
        String displayName = dancer != null
                ? dancer.getDanceCrewName()
                : choreography != null && choreography.getNickName() != null
                        ? choreography.getNickName()
                        : user.getName();

        List<String> performanceImages = collectPerformanceImages(dancer, choreography);
        Double averageRating = ratingMap.getOrDefault(user.getId(), 0.0);
        BigDecimal servicePrice =
                dancer != null ? dancer.getPrice() : choreography != null ? choreography.getPrice() : null;
        String description = dancer != null ? dancer.getAbout() : choreography != null ? choreography.getAbout() : null;
        Integer yearExperience = dancer != null
                ? dancer.getYearExperience()
                : choreography != null ? choreography.getYearExperience() : null;

        // Chỉ trả về ID tương ứng với role đã mua gói đẩy tin
        Long danceId = resolvedRole == RoleEnum.DANCER && dancer != null ? dancer.getId() : null;
        Long choreographerId =
                resolvedRole == RoleEnum.CHOREOGRAPHY && choreography != null ? choreography.getId() : null;

        return BoostedPerformerResponse.builder()
                .userId(user.getId())
                .userUuid(user.getUserUUID())
                .performerId(performerId)
                .danceId(danceId)
                .choreographerId(choreographerId)
                .role(resolvedRole)
                .displayName(displayName)
                .avatarUrl(user.getAvatar())
                .teamSize(dancer != null ? dancer.getTeamSize() : null)
                .averageRating(averageRating)
                .performanceImages(performanceImages)
                .servicePrice(servicePrice)
                .description(description)
                .yearExperience(yearExperience)
                .build();
    }

    private RoleEnum inferRole(Dancer dancer, Choreography choreography) {
        if (dancer != null) {
            return RoleEnum.DANCER;
        }
        if (choreography != null) {
            return RoleEnum.CHOREOGRAPHY;
        }
        return RoleEnum.USER;
    }

    private void validateRoleFilter(RoleEnum role) {
        if (role == null) {
            return;
        }
        if (role != RoleEnum.DANCER && role != RoleEnum.CHOREOGRAPHY) {
            throw new ApplicationException(ErrorConstant.ROLE_NOT_FOUND);
        }
    }

    private Map<Long, Double> fetchAverageRatings(List<Long> userIds) {
        if (userIds == null || userIds.isEmpty()) {
            return java.util.Collections.emptyMap();
        }
        return bookingFeedbackRepository.findAverageRatingByUserIds(userIds).stream()
                .filter(row -> row.length >= 2)
                .collect(java.util.stream.Collectors.toMap(row -> (Long) row[0], row -> {
                    Double value = row[1] != null ? ((Number) row[1]).doubleValue() : 0.0;
                    return value != null ? Math.round(value * 10.0) / 10.0 : 0.0;
                }));
    }

    private List<String> collectPerformanceImages(Dancer dancer, Choreography choreography) {
        java.util.List<String> images = new java.util.ArrayList<>();
        if (dancer != null && dancer.getPerformances() != null) {
            dancer.getPerformances().forEach(performance -> {
                if (performance.getImages() != null) {
                    images.addAll(performance.getImages());
                }
            });
        }
        if (choreography != null && choreography.getPerformances() != null) {
            choreography.getPerformances().forEach(performance -> {
                if (performance.getImages() != null) {
                    images.addAll(performance.getImages());
                }
            });
        }
        // Tránh trả về quá nhiều ảnh
        return images.stream().filter(java.util.Objects::nonNull).limit(10).toList();
    }
}
