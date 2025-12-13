package capstone.dhop.site.service.implement;

import capstone.dhop.site.constant.StatusConstant;
import capstone.dhop.site.model.SubscriptionPermission;
import capstone.dhop.site.model.User;
import capstone.dhop.site.model.UserSubscription;
import capstone.dhop.site.model.enums.StatusEnum;
import capstone.dhop.site.repository.BookingRepository;
import capstone.dhop.site.repository.UserSubscriptionRepository;
import capstone.dhop.site.service.interfaces.BookingLimitService;
import java.util.Set;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Slf4j(topic = "Booking Limit Service")
@Transactional(readOnly = true)
public class BookingLimitServiceImpl implements BookingLimitService {

    private final BookingRepository bookingRepository;
    private final UserSubscriptionRepository userSubscriptionRepository;

    // Các trạng thái booking được coi là "đang làm việc"
    // CHỈ tính các đơn đã được ACCEPT và đang trong quá trình thực hiện
    // KHÔNG tính PENDING (chưa accept), COMPLETE (đã xong), CANCELLED (đã hủy)
    private static final Set<String> ACTIVE_BOOKING_STATUSES = Set.of(
            StatusEnum.BOOKING_ACTIVATE.getName(), // Đã accept
            StatusEnum.BOOKING_IN_PROGRESS.getName(), // Đang làm việc
            StatusEnum.BOOKING_WORK_DONE.getName()); // Đã hoàn thành công việc

    @Override
    public boolean canAcceptNewBooking(User user) {
        long activeCount = getActiveBookingCount(user);
        Integer limit = getBookingLimit(user);

        if (limit == null) {
            // Nếu không có subscription, không cho phép nhận booking
            log.warn("User {} không có subscription active", user.getId());
            return false;
        }

        return (activeCount + 1) <= limit;
    }

    @Override
    public long getActiveBookingCount(User user) {
        // Lấy tất cả booking của user (dancer hoặc choreographer)
        Long userId = user.getId();
        long dancerBookingCount = 0;
        long choreographerBookingCount = 0;

        // Đếm booking của dancer
        if (user.getDancer() != null) {
            dancerBookingCount = bookingRepository.findByDancerUserId(userId).stream()
                    .filter(booking ->
                            ACTIVE_BOOKING_STATUSES.contains(booking.getStatus().getStatusName()))
                    .count();
        }

        // Đếm booking của choreographer
        if (user.getChoreography() != null) {
            choreographerBookingCount = bookingRepository.findByUserId(userId).stream()
                    .filter(booking -> booking.getChoreography() != null)
                    .filter(booking ->
                            ACTIVE_BOOKING_STATUSES.contains(booking.getStatus().getStatusName()))
                    .count();
        }

        return dancerBookingCount + choreographerBookingCount;
    }

    @Override
    public Integer getBookingLimit(User user) {
        Set<UserSubscription> activeSubscriptions = userSubscriptionRepository.getByUserId(user.getId());

        if (activeSubscriptions == null || activeSubscriptions.isEmpty()) {
            return null;
        }

        // Tìm MAX_BOOKING permission từ subscription active
        // Ưu tiên VIP_MAX_BOOKING, nếu không có thì lấy BASE_MAX_BOOKING
        Integer maxBooking = null;

        for (UserSubscription userSub : activeSubscriptions) {
            if (userSub.getSubscription() == null || userSub.getSubscription().getPermissions() == null) {
                continue;
            }

            for (SubscriptionPermission permission : userSub.getSubscription().getPermissions()) {
                String permissionName = permission.getPermission();

                // Ưu tiên VIP_MAX_BOOKING
                if (StatusConstant.Subscription.VIP_MAX_BOOKING.equals(permissionName)) {
                    maxBooking = permission.getValue();
                    break;
                }
                // Nếu chưa có VIP, lấy BASE_MAX_BOOKING
                else if (StatusConstant.Subscription.BASE_MAX_BOOKING.equals(permissionName)) {
                    if (maxBooking == null) {
                        maxBooking = permission.getValue();
                    }
                }
            }
        }

        return maxBooking;
    }

    @Override
    public Integer getMaxTeamSize(User user) {
        Set<UserSubscription> activeSubscriptions = userSubscriptionRepository.getByUserId(user.getId());

        if (activeSubscriptions == null || activeSubscriptions.isEmpty()) {
            return null;
        }

        // Tìm MAX_TEAM_SIZE permission từ subscription active
        // Ưu tiên VIP_MAX_TEAM_SIZE, nếu không có thì lấy BASE_MAX_TEAM_SIZE
        Integer maxTeamSize = null;

        for (UserSubscription userSub : activeSubscriptions) {
            if (userSub.getSubscription() == null || userSub.getSubscription().getPermissions() == null) {
                continue;
            }

            for (SubscriptionPermission permission : userSub.getSubscription().getPermissions()) {
                String permissionName = permission.getPermission();

                // Ưu tiên VIP_MAX_TEAM_SIZE
                if (StatusConstant.Subscription.VIP_MAX_TEAM_SIZE.equals(permissionName)) {
                    maxTeamSize = permission.getValue();
                    break;
                }
                // Nếu chưa có VIP, lấy BASE_MAX_TEAM_SIZE
                else if (StatusConstant.Subscription.BASE_MAX_TEAM_SIZE.equals(permissionName)) {
                    if (maxTeamSize == null) {
                        maxTeamSize = permission.getValue();
                    }
                }
            }
        }

        return maxTeamSize;
    }

    @Override
    public BookingLimitInfo getBookingLimitInfo(User user) {
        long currentCount = getActiveBookingCount(user);
        Integer limit = getBookingLimit(user);
        boolean canAccept = canAcceptNewBooking(user);

        // Lấy tên subscription
        String subscriptionName = "N/A";
        Set<UserSubscription> activeSubs = userSubscriptionRepository.getByUserId(user.getId());
        if (activeSubs != null && !activeSubs.isEmpty()) {
            subscriptionName = activeSubs.stream()
                    .filter(us -> us.getSubscription() != null)
                    .map(us -> us.getSubscription().getName())
                    .findFirst()
                    .orElse("N/A");
        }

        return new BookingLimitInfo(currentCount, limit, canAccept, subscriptionName);
    }
}
