package capstone.dhop.site.service.implement;

import capstone.dhop.site.constant.SubscriptionPlan;
import capstone.dhop.site.dto.request.subscription.SubscriptionRequest;
import capstone.dhop.site.dto.request.subscription.UpdateSubscriptionRequest;
import capstone.dhop.site.dto.request.subscription.UserSubscriptionRequest;
import capstone.dhop.site.dto.response.subscription.SubscriptionResponse;
import capstone.dhop.site.dto.response.user.UserSubscriptionResponse;
import capstone.dhop.site.exception.ApplicationException;
import capstone.dhop.site.exception.ErrorConstant;
import capstone.dhop.site.model.Status;
import capstone.dhop.site.model.Subscription;
import capstone.dhop.site.model.User;
import capstone.dhop.site.model.UserSubscription;
import capstone.dhop.site.model.enums.RoleEnum;
import capstone.dhop.site.model.enums.StatusEnum;
import capstone.dhop.site.repository.StatusRepository;
import capstone.dhop.site.repository.SubscriptionRepository;
import capstone.dhop.site.repository.UserRepository;
import capstone.dhop.site.repository.UserSubscriptionRepository;
import capstone.dhop.site.service.interfaces.AuthService;
import capstone.dhop.site.service.interfaces.StatusHelperService;
import capstone.dhop.site.service.interfaces.SubscriptionService;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.modelmapper.ModelMapper;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
@Slf4j(topic = "Subscription Service")
public class SubscriptionServiceImpl implements SubscriptionService {
    private final SubscriptionRepository subscriptionRepository;
    private final AuthService authService;
    private final UserRepository userRepository;
    private final StatusRepository statusRepository;
    private final ModelMapper mapper;
    private final UserSubscriptionRepository userSubscriptionRepository;
    private final StatusHelperService statusHelperService;

    @Override
    public ArrayList<SubscriptionResponse> getAllSubscription() {
        try {
            List<Subscription> subscriptions = subscriptionRepository.findAll();

            ArrayList<SubscriptionResponse> responses = new ArrayList<>();
            for (Subscription sub : subscriptions) {
                SubscriptionResponse response = mapper.map(sub, SubscriptionResponse.class);
                responses.add(response);
            }

            return responses;
        } catch (Exception e) {
            log.error("Error get subscription", e);
            throw new RuntimeException("Failed to get subscription", e);
        }
    }

    @Override
    public SubscriptionResponse addSubscription(SubscriptionRequest model) {
        if (subscriptionRepository.findByName(model.getName()).isPresent()) {
            throw new ApplicationException(ErrorConstant.SUBSCRIPTION_EXIST);
        }
        try {
            Subscription subscription = mapper.map(model, Subscription.class);

            subscription.setStatus(statusHelperService.get(StatusEnum.SUBSCRIPTION_ACTIVE));
            subscription = subscriptionRepository.save(subscription);
            SubscriptionResponse result = mapper.map(subscription, SubscriptionResponse.class);
            return result;
        } catch (Exception e) {
            log.error("Error adding subscription", e);
            throw new ApplicationException(ErrorConstant.ADD_SUBSCRIPTION_FAILED);
        }
    }

    @Override
    public SubscriptionResponse updateSubscription(UpdateSubscriptionRequest model) {
        try {
            // Tìm subscription theo ID
            Subscription sub = subscriptionRepository
                    .findById(model.getId())
                    .orElseThrow(() -> new ApplicationException(ErrorConstant.SUBSCRIPTION_NOT_FOUND));

            // Tìm status nếu có truyền
            if (model.getStatus() != null) {
                Status status = statusRepository
                        .findById(model.getStatus())
                        .orElseThrow(() -> new ApplicationException(ErrorConstant.STATUS_NOT_FOUND));
                sub.setStatus(status);
            }

            if (model.getContent() != null && !model.getContent().isBlank()) {
                sub.setContent(model.getContent());
            }

            if (model.getName() != null && !model.getName().isBlank()) {
                sub.setName(model.getName());
            }

            if (model.getDuration() != null) {
                sub.setDuration(model.getDuration());
            }

            if (model.getPrice() != null) {
                sub.setPrice(model.getPrice());
            }

            sub = subscriptionRepository.save(sub);

            // Map sang response
            return mapper.map(sub, SubscriptionResponse.class);

        } catch (Exception e) {
            log.error("Error updating subscription", e);
            throw new ApplicationException(ErrorConstant.UPDATE_SUBSCRIPTION_FAILE);
        }
    }

    @Override
    public void deleteSubscription(Long id) {
        try {
            // Tìm subscription theo id
            Subscription sub = subscriptionRepository
                    .findById(id)
                    .orElseThrow(() -> new ApplicationException(ErrorConstant.SUBSCRIPTION_NOT_FOUND));
            subscriptionRepository.delete(sub);
        } catch (Exception e) {
            log.error("Error deleting subscription", e);
            throw new RuntimeException("Failed to delete subscription", e);
        }
    }

    @Override
    public UserSubscriptionResponse subcribeMembership(UserSubscriptionRequest request) {

        // 1. Load user
        User user = userRepository
                .findById(request.getUserId())
                .orElseThrow(() -> new ApplicationException(ErrorConstant.USER_NOT_FOUND));

        // 2. Load subscription (gói muốn đăng ký)
        Subscription subscription = subscriptionRepository
                .findById(request.getSubscriptionId())
                .orElseThrow(() -> new ApplicationException(ErrorConstant.SUBSCRIPTION_NOT_FOUND));

        // 3. Check role
        boolean isDancer = user.getRoles().contains(RoleEnum.DANCER);
        boolean isChoreography = user.getRoles().contains(RoleEnum.CHOREOGRAPHY);
        if (!isDancer && isChoreography) {
            log.info("[subcribeMembership] - Chỉ dancer hoặc choreography được phép mua gói [{}]", user.getName());
            throw new ApplicationException(ErrorConstant.UNAUTHENTICATED);
        }

        // 4. Tính from/to date
        Instant now = Instant.now();
        Instant toDate = now.plus(subscription.getDuration(), ChronoUnit.DAYS);

        // 5. Xác định loại gói đang muốn đăng ký
        String currentType = SubscriptionPlan.VIP.equalsIgnoreCase(subscription.getName())
                ? SubscriptionPlan.VIP
                : SubscriptionPlan.STANDARD;

        // 6. Tìm gói active hiện tại của user
        Status status = statusHelperService.get(StatusEnum.USER_SUBSCRIPTION_VALID);

        String validSubscriptionStatus = status.getStatusName();

        Optional<Subscription> activeSubOpt =
                userSubscriptionRepository.findActiveSubscriptionByUserId(request.getUserId(), validSubscriptionStatus);

        if (activeSubOpt.isPresent()) {
            Subscription activeSub = activeSubOpt.get();

            String activeType = SubscriptionPlan.VIP.equalsIgnoreCase(activeSub.getName())
                    ? SubscriptionPlan.VIP
                    : SubscriptionPlan.STANDARD;

            if (SubscriptionPlan.VIP.equals(activeType)) {
                if (!SubscriptionPlan.VIP.equals(currentType)) {
                    log.info(
                            "[subcribeMembership] - Người dùng {} đã có gói VIP, không thể đăng ký gói STANDARD",
                            user.getName());
                    throw new ApplicationException(ErrorConstant.SUBSCRIPTION_TYPE_CONFLICT);
                }
            }
        }

        // 7. Kiểm tra trùng thời gian (với bất kỳ gói nào)
        boolean overlap = userSubscriptionRepository.existsByUserIdAndOverlapping(request.getUserId(), now, toDate);

        if (overlap) {
            throw new ApplicationException(ErrorConstant.OVERLAPPING_SUBSCRIPTION);
        }

        // 8. Kiểm tra đã có gói active chưa
        boolean hasActive =
                userSubscriptionRepository.existsByUserIdAndStatus_Code(request.getUserId(), validSubscriptionStatus);
        if (hasActive) {
            log.warn("[subcribeMembership] - Người dùng {} đã có gói VALID", user.getName());
            throw new ApplicationException(ErrorConstant.USER_ALREADY_HAS_ACTIVE_SUBSCRIPTION);
        }

        // 9. Tạo subscription mới
        UserSubscription userSubscription = new UserSubscription();
        userSubscription.setUser(user);
        userSubscription.setSubscription(subscription);
        userSubscription.setStatus(statusHelperService.get(StatusEnum.USER_SUBSCRIPTION_VALID));
        userSubscription.setFromDate(now);
        userSubscription.setToDate(toDate);

        UserSubscription saved = userSubscriptionRepository.save(userSubscription);

        return mapper.map(saved, UserSubscriptionResponse.class);
    }

    @Override
    public SubscriptionResponse getSubscription(Long id) {
        Subscription subscription = subscriptionRepository
                .findById(id)
                .orElseThrow(() -> new ApplicationException(ErrorConstant.SUBSCRIPTION_NOT_FOUND));
        return mapper.map(subscription, SubscriptionResponse.class);
    }
}
