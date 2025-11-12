package capstone.dhop.site.service.implement;

import capstone.dhop.site.constant.PermissionFactory;
import capstone.dhop.site.dto.ResponseData;
import capstone.dhop.site.dto.request.payment.PaymentRequest;
import capstone.dhop.site.dto.request.subscription.SubscriptionRequest;
import capstone.dhop.site.dto.response.subscription.SubscriptionResponse;
import capstone.dhop.site.exception.ApplicationException;
import capstone.dhop.site.exception.ErrorConstant;
import capstone.dhop.site.model.Status;
import capstone.dhop.site.model.Subscription;
import capstone.dhop.site.model.enums.StatusEnum;
import capstone.dhop.site.repository.SubscriptionRepository;
import capstone.dhop.site.service.interfaces.PaymentService;
import capstone.dhop.site.service.interfaces.StatusHelperService;
import capstone.dhop.site.service.interfaces.SubscriptionService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import java.util.Set;

@Service
@RequiredArgsConstructor
@Slf4j(topic = "Subscription Service")
class SubscriptionServiceImpl implements SubscriptionService {

    private final SubscriptionRepository subscriptionRepository;
    private final StatusHelperService statusHelperService;

    @Override
    @Transactional
    public SubscriptionResponse createSubscription(SubscriptionRequest request) {
        boolean exists = subscriptionRepository.existsByName(request.getName());
        if (exists) {
            throw new ApplicationException(ErrorConstant.SUBSCRIPTION_EXIST);
        }

        Subscription subscription = SubscriptionRequest.toEntity(request);
        subscription.addPermissions(request.getSubscriptionPermission());
        Status status = statusHelperService.get(StatusEnum.SUBSCRIPTION_ACTIVE);
        subscription.setStatus(status);
        return SubscriptionResponse.toDto(subscriptionRepository.save(subscription));
    }

    @Override
    @Transactional
    public List<SubscriptionResponse> getAllSubscriptions() {
        return subscriptionRepository.getAllByStatus(statusHelperService.get(StatusEnum.SUBSCRIPTION_ACTIVE)).stream()
                .map(SubscriptionResponse::toDto)
                .toList();
    }

    @Override
    @Transactional
    public Optional<Subscription> getSubscription(Long id) {
        return subscriptionRepository
                .findBySubscriptionId(id);
    }

    @Override
    @Transactional
    public SubscriptionResponse updateSubscription(Long id, SubscriptionRequest request) {
        Subscription subscription = subscriptionRepository
                .findBySubscriptionId(id)
                .orElseThrow(() -> new ApplicationException(ErrorConstant.SUBSCRIPTION_NOT_FOUND));
        subscription.setName(request.getName());
        subscription.setContent(request.getContent());
        subscription.setPrice(request.getPrice());
        subscription.setDuration(request.getDuration());
        subscription.clearPermissions();
        subscription.addPermissions(request.getSubscriptionPermission());
        return SubscriptionResponse.toDto(subscriptionRepository.save(subscription));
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
    public SubscriptionResponse addPermissionToExistSubscription(Long id, Set<String> permissions) {
        Subscription subscription = subscriptionRepository
                .findBySubscriptionId(id)
                .orElseThrow(() -> new ApplicationException(ErrorConstant.SUBSCRIPTION_NOT_FOUND));
        subscription.addPermissions(permissions);
        return SubscriptionResponse.toDto(subscriptionRepository.save(subscription));
    }

    @Override
    @Transactional
    public SubscriptionResponse removePermissionToExistsSubscription(Long id, String permission) {
        Subscription subscription = subscriptionRepository
                .findBySubscriptionId(id)
                .orElseThrow(() -> new ApplicationException(ErrorConstant.SUBSCRIPTION_NOT_FOUND));
        subscription.removePermission(permission);
        return SubscriptionResponse.toDto(subscriptionRepository.save(subscription));
    }

    @Override
    public void defaultSubscriptionPack() {
        boolean existsBaseSubscription = subscriptionRepository.existsByName(PermissionFactory.BASE);
        if (!existsBaseSubscription) {
            Subscription subscription = Subscription.builder()
                    .content("Base subscription")
                    .duration(30)
                    .name(PermissionFactory.BASE)
                    .price(BigDecimal.ZERO)
                    .status(statusHelperService.get(StatusEnum.SUBSCRIPTION_ACTIVE))
                    .build();
            subscription.addPermissions(PermissionFactory.keysFor(PermissionFactory.BASE));
            subscriptionRepository.save(subscription);
        }

        boolean existsVipSubscription = subscriptionRepository.existsByName(PermissionFactory.VIP);
        if (!existsVipSubscription) {
            Subscription subscription = Subscription.builder()
                    .content("Vip subscription")
                    .duration(30)
                    .name(PermissionFactory.VIP)
                    .price(BigDecimal.valueOf(50000))
                    .status(statusHelperService.get(StatusEnum.SUBSCRIPTION_ACTIVE))
                    .build();
            subscription.addPermissions(PermissionFactory.keysFor(PermissionFactory.VIP));
            subscriptionRepository.save(subscription);
        }

        boolean existsBaseBoost = subscriptionRepository.existsByName(PermissionFactory.BASE_BOOST);
        if (!existsBaseBoost) {
            Subscription subscription = Subscription.builder()
                    .content("Base Boost")
                    .duration(1)
                    .name(PermissionFactory.BASE_BOOST)
                    .price(BigDecimal.valueOf(19000))
                    .status(statusHelperService.get(StatusEnum.SUBSCRIPTION_ACTIVE))
                    .build();
            subscription.addPermissions(PermissionFactory.keysFor(PermissionFactory.BASE_BOOST));
            subscriptionRepository.save(subscription);
        }
        boolean existsVipBoost = subscriptionRepository.existsByName(PermissionFactory.VIP_BOOST);
        if (!existsVipBoost) {
            Subscription subscription = Subscription.builder()
                    .content("VIP Boost")
                    .duration(3)
                    .name(PermissionFactory.VIP_BOOST)
                    .price(BigDecimal.valueOf(69000))
                    .status(statusHelperService.get(StatusEnum.SUBSCRIPTION_ACTIVE))
                    .build();
            subscription.addPermissions(PermissionFactory.keysFor(PermissionFactory.VIP_BOOST));
            subscriptionRepository.save(subscription);
        }
    }

    @Override
    public Subscription getBaseSubscription(String name) {
        Subscription subscription = subscriptionRepository
                .findByName(name)
                .orElse(null);
        if (subscription == null) {
            subscription = Subscription.builder()
                    .content("Base subscription")
                    .duration(30)
                    .name(PermissionFactory.BASE)
                    .price(BigDecimal.ZERO)
                    .status(statusHelperService.get(StatusEnum.SUBSCRIPTION_ACTIVE))
                    .build();
            subscription.addPermissions(PermissionFactory.keysFor(PermissionFactory.BASE));
            subscriptionRepository.save(subscription);
        }
        return subscription;
    }


// PermissionRule teamSize = PermissionFactory.get(BASE, TEAM_SIZE_LIMIT);
    // int limit = teamSize.asInt(); // 15
    //
    // PermissionRule urgent = PermissionFactory.get(VIP, URGENT_BOOKING);
    // boolean allowed = urgent.asBoolean(); // true
}
