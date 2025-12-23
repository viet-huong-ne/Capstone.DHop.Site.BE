package capstone.dhop.site.service.interfaces;

import capstone.dhop.site.model.User;

public interface BookingLimitService {
    /**
     * Kiểm tra xem user có thể nhận booking mới không
     * @param user User cần kiểm tra
     * @return true nếu có thể nhận booking mới, false nếu đã đạt limit
     */
    boolean canAcceptNewBooking(User user);

    /**
     * Lấy số lượng booking đang làm việc của user
     * @param user User cần kiểm tra
     * @return Số lượng booking đang làm việc
     */
    long getActiveBookingCount(User user);

    /**
     * Lấy giới hạn booking từ subscription hiện tại của user
     * @param user User cần kiểm tra
     * @return Giới hạn booking (MAX_BOOKING permission value)
     */
    Integer getBookingLimit(User user);
    /**
     * Láº¥y giá»›i háº¡n sá»‘ lÆ°á»£ng thÃ nh viÃªn (team size) tá»« subscription hiá»‡n táº¡i cá»§a user
     * @param user User cáº§n kiá»ƒm tra
     * @return Giá»›i háº¡n sá»‘ lÆ°á»£ng thÃ nh viÃªn (MAX_TEAM_SIZE permission value), null náº¿u chÆ°a mua subscription
     */
    Integer getMaxTeamSize(User user);

    /**
     * Lấy thông tin booking limit chi tiết
     * @param user User cần kiểm tra
     * @return BookingLimitInfo chứa current count, limit, và canAccept
     */
    BookingLimitInfo getBookingLimitInfo(User user);

    /**
     * Kiểm tra batch xem nhiều users có thể nhận booking mới không (tối ưu N+1 queries)
     * @param users Danh sách users cần kiểm tra
     * @return Map với key là userId, value là true nếu có thể nhận booking mới
     */
    java.util.Map<Long, Boolean> canAcceptNewBookingBatch(java.util.List<User> users);

    /**
     * DTO chứa thông tin booking limit
     */
    record BookingLimitInfo(
            long currentActiveBookings, Integer bookingLimit, boolean canAcceptNewBooking, String subscriptionName) {}
}
