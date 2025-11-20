package capstone.dhop.site.service.implement;

import capstone.dhop.site.dto.request.subscription.SubscriptionPermissionRequest;
import capstone.dhop.site.dto.request.subscription.SubscriptionRequest;
import capstone.dhop.site.dto.response.subscription.SubscriptionResponse;
import capstone.dhop.site.exception.ApplicationException;
import capstone.dhop.site.exception.ErrorConstant;
import capstone.dhop.site.mapper.SubscriptionMapper;
import capstone.dhop.site.model.Status;
import capstone.dhop.site.model.Subscription;
import capstone.dhop.site.model.enums.StatusEnum;
import capstone.dhop.site.repository.SubscriptionRepository;
import capstone.dhop.site.service.interfaces.StatusHelperService;
import capstone.dhop.site.service.interfaces.SubscriptionService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import java.util.Set;

import static capstone.dhop.site.constant.StatusConstant.Subscription.*;
import static capstone.dhop.site.mapper.SubscriptionMapper.buildSubscriptionPermission;

@Service
@RequiredArgsConstructor
@Slf4j(topic = "Subscription Service")
class SubscriptionServiceImpl implements SubscriptionService {

    private final SubscriptionRepository subscriptionRepository;
    private final StatusHelperService statusHelperService;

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
        subscription.setStatus(statusHelperService.get(StatusEnum.SUBSCRIPTION_INACTIVE));
        subscription.clearPermissions();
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
}
