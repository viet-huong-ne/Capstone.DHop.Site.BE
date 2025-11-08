package capstone.dhop.site.service.implement;

import capstone.dhop.site.dto.request.subscription.SubscriptionRequest;
import capstone.dhop.site.dto.response.subscription.SubscriptionResponse;
import capstone.dhop.site.exception.ApplicationException;
import capstone.dhop.site.exception.ErrorConstant;
import capstone.dhop.site.model.Status;
import capstone.dhop.site.model.Subscription;
import capstone.dhop.site.model.enums.StatusEnum;
import capstone.dhop.site.repository.SubscriptionRepository;
import capstone.dhop.site.service.interfaces.StatusHelperService;
import capstone.dhop.site.service.interfaces.SubscriptionService;
import java.util.List;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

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
        Status status = statusHelperService.get(StatusEnum.SUBSCRIPTION_ACTIVE);
        subscription.setStatus(status);
        return SubscriptionResponse.toDto(subscriptionRepository.save(subscription));
    }

    @Override
    public List<SubscriptionResponse> getAllSubscriptions() {
        return subscriptionRepository.getAllByStatus(statusHelperService.get(StatusEnum.SUBSCRIPTION_ACTIVE)).stream()
                .map(SubscriptionResponse::toDto)
                .toList();
    }

    @Override
    public SubscriptionResponse getSubscription(Long id) {
        return subscriptionRepository
                .findById(id)
                .map(SubscriptionResponse::toDto)
                .orElseThrow(() -> new ApplicationException(ErrorConstant.SUBSCRIPTION_NOT_FOUND));
    }

    @Override
    public SubscriptionResponse updateSubscription(Long id, SubscriptionRequest request) {
        Subscription subscription = subscriptionRepository
                .findById(id)
                .orElseThrow(() -> new ApplicationException(ErrorConstant.SUBSCRIPTION_NOT_FOUND));
        subscription.setName(request.getName());
        subscription.setContent(request.getContent());
        subscription.setPrice(request.getPrice());
        subscription.setDuration(request.getDuration());
        return SubscriptionResponse.toDto(subscriptionRepository.save(subscription));
    }

    @Override
    public void deleteSubscription(Long id) {
        Subscription subscription = subscriptionRepository
                .findById(id)
                .orElseThrow(() -> new ApplicationException(ErrorConstant.SUBSCRIPTION_NOT_FOUND));
        subscription.setStatus(statusHelperService.get(StatusEnum.SUBSCRIPTION_INACTIVE));
        subscriptionRepository.save(subscription);
    }
}
