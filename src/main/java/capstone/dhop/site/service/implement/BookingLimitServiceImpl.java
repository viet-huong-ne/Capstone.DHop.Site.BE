package capstone.dhop.site.service.implement;

import capstone.dhop.site.constant.StatusConstant;
import capstone.dhop.site.model.SubscriptionPermission;
import capstone.dhop.site.model.User;
import capstone.dhop.site.model.UserSubscription;
import capstone.dhop.site.model.enums.StatusEnum;
import capstone.dhop.site.repository.BookingRepository;
import capstone.dhop.site.repository.UserSubscriptionRepository;
import capstone.dhop.site.service.interfaces.BookingLimitService;
import java.util.*;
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
        // ✅ OPTIMIZED: Dùng COUNT query thay vì load tất cả bookings
        Long userId = user.getId();
        long dancerBookingCount = 0;
        long choreographerBookingCount = 0;

        // Đếm booking của dancer bằng COUNT query (nhanh hơn nhiều)
        if (user.getDancer() != null) {
            Long count = bookingRepository.countActiveDancerBookingsByUserId(userId, ACTIVE_BOOKING_STATUSES);
            dancerBookingCount = count != null ? count : 0;
        }

        // Đếm booking của choreographer bằng COUNT query (nhanh hơn nhiều)
        if (user.getChoreography() != null) {
            Long count = bookingRepository.countActiveChoreographerBookingsByUserId(userId, ACTIVE_BOOKING_STATUSES);
            choreographerBookingCount = count != null ? count : 0;
        }

        return dancerBookingCount + choreographerBookingCount;
    }

    @Override
    public Integer getBookingLimit(User user) {
        Set<UserSubscription> activeSubscriptions = userSubscriptionRepository.getByUserId(user.getId());

        if (activeSubscriptions == null || activeSubscriptions.isEmpty()) {
            return null;
        }

        // ✅ FIX: Lọc subscription còn trong thời gian hiệu lực (kiểm tra fromDate/toDate)
        // Tránh sử dụng subscription đã hết hạn nhưng status chưa được cập nhật
        Set<UserSubscription> validSubscriptions = activeSubscriptions.stream()
                .filter(UserSubscription::getIsActive)
                .collect(java.util.stream.Collectors.toSet());

        if (validSubscriptions.isEmpty()) {
            return null;
        }

        // Tìm MAX_BOOKING permission từ subscription active
        // Ưu tiên VIP_MAX_BOOKING, nếu không có thì lấy BASE_MAX_BOOKING
        Integer maxBooking = null;

        for (UserSubscription userSub : validSubscriptions) {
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

        // ✅ FIX: Lọc subscription còn trong thời gian hiệu lực (kiểm tra fromDate/toDate)
        // Tránh sử dụng subscription đã hết hạn nhưng status chưa được cập nhật
        Set<UserSubscription> validSubscriptions = activeSubscriptions.stream()
                .filter(UserSubscription::getIsActive)
                .collect(java.util.stream.Collectors.toSet());

        if (validSubscriptions.isEmpty()) {
            return null;
        }

        // Tìm MAX_TEAM_SIZE permission từ subscription active
        // Ưu tiên VIP_MAX_TEAM_SIZE, nếu không có thì lấy BASE_MAX_TEAM_SIZE
        Integer maxTeamSize = null;

        for (UserSubscription userSub : validSubscriptions) {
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
                    .filter(UserSubscription::getIsActive) // ✅ FIX: Chỉ lấy subscription còn hiệu lực
                    .filter(us -> us.getSubscription() != null)
                    .map(us -> us.getSubscription().getName())
                    .findFirst()
                    .orElse("N/A");
        }

        return new BookingLimitInfo(currentCount, limit, canAccept, subscriptionName);
    }

    @Override
    public Map<Long, Boolean> canAcceptNewBookingBatch(List<User> users) {
        if (users == null || users.isEmpty()) {
            return Collections.emptyMap();
        }

        List<Long> userIds = users.stream().map(User::getId).toList();

        // 1. Lấy booking counts cho dancer và choreographer trong 2 queries
        List<Object[]> dancerBookingCounts =
                bookingRepository.countDancerBookingsByUserIds(userIds, ACTIVE_BOOKING_STATUSES);
        List<Object[]> choreographerBookingCounts =
                bookingRepository.countChoreographerBookingsByUserIds(userIds, ACTIVE_BOOKING_STATUSES);

        // Convert to Map: userId -> booking count
        Map<Long, Long> bookingCountMap = new HashMap<>();
        for (Object[] row : dancerBookingCounts) {
            Long userId = ((Number) row[0]).longValue();
            Long count = ((Number) row[1]).longValue();
            bookingCountMap.put(userId, bookingCountMap.getOrDefault(userId, 0L) + count);
        }
        for (Object[] row : choreographerBookingCounts) {
            Long userId = ((Number) row[0]).longValue();
            Long count = ((Number) row[1]).longValue();
            bookingCountMap.put(userId, bookingCountMap.getOrDefault(userId, 0L) + count);
        }

        // 2. Lấy booking limits trong 1 query (✅ FIX: thêm kiểm tra date range)
        List<Object[]> bookingLimitRows = userSubscriptionRepository.getBookingLimitsByUserIds(
                userIds,
                StatusConstant.UserSubscription.ACTIVE,
                StatusConstant.Subscription.VIP_MAX_BOOKING,
                StatusConstant.Subscription.BASE_MAX_BOOKING,
                java.time.Instant.now());

        // Convert to Map: userId -> booking limit (ưu tiên VIP_MAX_BOOKING)
        Map<Long, Integer> bookingLimitMap = new HashMap<>();
        for (Object[] row : bookingLimitRows) {
            Long userId = ((Number) row[0]).longValue();
            Integer vipLimit = row[1] != null ? ((Number) row[1]).intValue() : null;
            Integer baseLimit = row[2] != null ? ((Number) row[2]).intValue() : null;

            // Ưu tiên VIP_MAX_BOOKING, nếu không có thì lấy BASE_MAX_BOOKING
            Integer limit = vipLimit != null ? vipLimit : baseLimit;
            if (limit != null) {
                bookingLimitMap.put(userId, limit);
            }
        }

        // 3. Tính toán canAccept cho tất cả users
        Map<Long, Boolean> result = new HashMap<>();
        for (User user : users) {
            Long userId = user.getId();
            long activeCount = bookingCountMap.getOrDefault(userId, 0L);
            Integer limit = bookingLimitMap.get(userId);

            if (limit == null) {
                result.put(userId, false);
            } else {
                result.put(userId, (activeCount + 1) <= limit);
            }
        }

        return result;
    }
}
