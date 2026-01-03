package capstone.dhop.site.model.enums;

import capstone.dhop.site.constant.StatusConstant.*;
import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum StatusEnum {
    // ================= USER =================
    USER_ACTIVE(User.TYPE, User.ACTIVE, "Người dùng đang hoạt động"),
    USER_INACTIVE(User.TYPE, User.INACTIVE, "Người dùng không hoạt động"),
    USER_BANNED(User.TYPE, User.BANNED, "Người dùng bị cấm"),

    // ================= DANCER =================
    DANCER_ACTIVE(Dancer.TYPE, Dancer.ACTIVE, "Nhóm nhảy đang hoạt động"),
    DANCER_INACTIVE(Dancer.TYPE, Dancer.INACTIVE, "Nhóm nhảy  không hoạt động"),
    DANCER_PENDING_APPROVAL(Dancer.TYPE, Dancer.PENDING_APPROVAL, "Nhóm nhảy chờ duyệt"),
    DANCER_DENY_APPROVAL(Dancer.TYPE, Dancer.DENY_APPROVAL, "Nhóm nhảy bị từ chối"),

    // ================= Dance Crew =================
    // Legacy status (deprecated, giữ lại cho backward compatibility)
    DANCE_CREW_ACTIVE(DancerCrew.TYPE, DancerCrew.CREW_ACTIVE, "Thành viên đang hoạt động "),
    DANCE_CREW_INACTIVE(DancerCrew.TYPE, DancerCrew.CREW_INACTIVE, "Thành viên không hoạt động"),
    DANCE_CREW_WORK(DancerCrew.TYPE, DancerCrew.CREW_WORK, "Thành viên đang làm việc"),
    
    // ✅ NEW: Activation Status (2 values)
    DANCE_CREW_ACTIVATED(DancerCrew.TYPE, DancerCrew.CREW_ACTIVATED, "Đã kích hoạt - Có thể tham gia booking"),
    DANCE_CREW_DEACTIVATED(DancerCrew.TYPE, DancerCrew.CREW_DEACTIVATED, "Chưa kích hoạt - Không tham gia booking"),
    
    // ✅ NEW: Work Status (3 values)
    DANCE_CREW_AVAILABLE(DancerCrew.TYPE, DancerCrew.CREW_AVAILABLE, "Đang rảnh (0 booking)"),
    DANCE_CREW_BUSY(DancerCrew.TYPE, DancerCrew.CREW_BUSY, "Đang bận (1-2 booking)"),
    DANCE_CREW_FULL(DancerCrew.TYPE, DancerCrew.CREW_FULL, "Đầy tải (>= 3 booking)"),

    // ================= CHOREOGRAPHER =================
    CHOREOGRAPHER_ACTIVE(Choreographer.TYPE, Choreographer.ACTIVE, "Biên đạo đang hoạt động"),
    CHOREOGRAPHER_INACTIVE(Choreographer.TYPE, Choreographer.INACTIVE, "Biên đạo không hoạt động"),
    CHOREOGRAPHER_PENDING_APPROVAL(Choreographer.TYPE, Choreographer.PENDING_APPROVAL, "Biên đạo chờ duyệt"),
    CHOREOGRAPHER_DENY_APPROVAL(Choreographer.TYPE, Choreographer.DENY_APPROVAL, "Biên đạo bị từ chối"),

    // ================= AREA =================
    AREA_ACTIVE(Area.TYPE, Area.AREA_ACTIVE, "Khu vực đang hoạt động"),
    AREA_INACTIVE(Area.TYPE, Area.AREA_INACTIVE, "Khu vực không hoạt động"),

    // ================= BOOKING =================
    BOOKING_PENDING(Booking.TYPE, Booking.PENDING, "Đơn đặt chờ xác nhận"),
    BOOKING_ACTIVATE(Booking.TYPE, Booking.ACTIVATE, "Đơn đặt đã kích hoạt"),
    BOOKING_INACTIVATE(Booking.TYPE, Booking.INACTIVATE, "Đơn đặt không kích hoạt"),
    BOOKING_IN_PROGRESS(Booking.TYPE, Booking.IN_PROGRESS, "Đơn đặt đang tiến hành"),
    BOOKING_WORK_DONE(Booking.TYPE, Booking.WORK_DONE, "Đơn đặt đã hoàn thành công việc"),
    BOOKING_COMPLETE(Booking.TYPE, Booking.COMPLETE, "Đơn đặt hoàn tất"),
    BOOKING_INCOMPLETE(Booking.TYPE, Booking.INCOMPLETE, "Đơn đặt chưa hoàn tất"),
    BOOKING_CANCELLED(Booking.TYPE, Booking.CANCELLED, "Đơn đặt đã hủy"),
    BOOKING_OUT_SLOT(Booking.TYPE, Booking.OUT_SLOT, "Đơn đặt hết chỗ"),
    BOOKING_COMPLAIN(Booking.TYPE, Booking.COMPLAIN, "Đơn trong trạng thái khiếu nại"),
    BOOKING_DISPUTED(Booking.TYPE, Booking.DISPUTED, "Đơn đặt có tranh chấp"),
    BOOKING_FINISH_WITH_COMPLAIN_REFUND(
            Booking.TYPE, Booking.FINISH_WITH_COMPLAIN_REFUND, "Đơn đặt đã kết thúc do khiếu nại và hoàn tiền"),

    // ================= BOOKING FEEDBACK =================
    BOOKING_FEEDBACK_VISIBLE(BookingFeedback.TYPE, BookingFeedback.VISIBLE, "Feedback hiển thị"),
    BOOKING_FEEDBACK_HIDDEN(BookingFeedback.TYPE, BookingFeedback.HIDDEN, "Feedback bị ẩn"),
    BOOKING_FEEDBACK_REPORTED(BookingFeedback.TYPE, BookingFeedback.REPORTED, "Feedback bị báo cáo"),

    // ================= BOOKING TRANSACTION =================
    BOOKING_TRANSACTION_PENDING(BookingTransaction.TYPE, BookingTransaction.PENDING, "Giao dịch booking đang chờ"),
    BOOKING_TRANSACTION_SUCCESS(BookingTransaction.TYPE, BookingTransaction.SUCCESS, "Giao dịch booking thành công"),
    BOOKING_TRANSACTION_FAILED(BookingTransaction.TYPE, BookingTransaction.FAILED, "Giao dịch booking thất bại"),
    BOOKING_TRANSACTION_REFUNDED(BookingTransaction.TYPE, BookingTransaction.REFUNDED, "Giao dịch booking hoàn tiền"),

    // ================= Complain =================
    COMPLAIN_NEW(Complain.TYPE, Complain.COMPLAIN_NEW, "Khiếu nại mới được tạo"),
    COMPLAIN_REVIEW_PROGRESS(Complain.TYPE, Complain.COMPLAIN_REVIEW_PROGRESS, "Đơn đang được hệ thống xét duyệt"),
    COMPLAIN_APPROVED(Complain.TYPE, Complain.COMPLAIN_APPROVED, "Khiếu nại về đơn đã được chấp nhận"),
    COMPLAIN_DENY(Complain.TYPE, Complain.COMPLAIN_DENY, "Khiếu nại về đơn bị từ chối"),
    COMPLAIN_CANCELLED(Complain.TYPE, Complain.COMPLAIN_CANCELLED, "Khiếu nại đã được người dùng hủy"),
    COMPLAIN_COMPLETED(Complain.TYPE, Complain.COMPLAIN_COMPLETED, "Xử lý khiếu nại cho dịch vụ thành công"),

    // ================= PERFORMANCE =================
    PERFORMANCE_ACTIVE(Performance.TYPE, Performance.ACTIVE, "Buổi biểu diễn đang hoạt động"),
    PERFORMANCE_INACTIVE(Performance.TYPE, Performance.INACTIVE, "Buổi biểu diễn không hoạt động"),
    PERFORMANCE_FLAGGED(Performance.TYPE, Performance.FLAGGED, "Buổi biểu diễn bị gắn cờ vi phạm"),
    PERFORMANCE_PENDING(Performance.TYPE, Performance.PENDING, "Buổi biểu diễn chưa được duyệt"),

    // ================= SUBSCRIPTION =================
    SUBSCRIPTION_ACTIVE(Subscription.TYPE, Subscription.ACTIVE, "Gói đăng ký đang hoạt động"),
    SUBSCRIPTION_INACTIVE(Subscription.TYPE, Subscription.INACTIVE, "Gói đăng ký không hoạt động"),

    // ================= USER SUBSCRIPTION =================
    USER_SUBSCRIPTION_ACTIVE(UserSubscription.TYPE, UserSubscription.ACTIVE, "User Subscription đang hoạt động"),
    USER_SUBSCRIPTION_EXPIRED(UserSubscription.TYPE, UserSubscription.EXPIRED, "User Subscription hết hạn"),
    USER_SUBSCRIPTION_FREE_TRIAL(UserSubscription.TYPE, UserSubscription.FREE_TRIAL, "User Subscription dùng thử"),
    USER_SUBSCRIPTION_PENDING(UserSubscription.TYPE, UserSubscription.PENDING, "User Subscription đang chờ"),
    USER_SUBSCRIPTION_INACTIVE(
            UserSubscription.TYPE, UserSubscription.INACTIVE, "User Subscription đang ngừng hoạt động"),
    USER_SUBSCRIPTION_RENEWING(UserSubscription.TYPE, UserSubscription.RENEWING, "User Subscription đang gia hạn"),
    USER_SUBSCRIPTION_VALID(UserSubscription.TYPE, UserSubscription.VALID, "User Subscription hợp lệ"),

    // ================= DANCE TYPE =================
    DANCE_TYPE_ACTIVE(DanceType.TYPE, DanceType.ACTIVE, "Thể loại nhảy đang hoạt động"),
    DANCE_TYPE_INACTIVE(DanceType.TYPE, DanceType.INACTIVE, "Thể loại nhảy không hoạt động"),
    // ================= GENERAL STATUS =============
    ACTIVE(GeneralStatus.TYPE, GeneralStatus.ACTIVE, "Kích hoạt"),
    INACTIVE(GeneralStatus.TYPE, GeneralStatus.INACTIVE, GeneralStatus.INACTIVE),
    // ================= WALLET =================
    WALLET_STATUS_IN_WALLET(Wallet.TYPE, Wallet.IN_WALLET, "Tiền đang ở trong ví"),
    WALLET_STATUS_BOOKING_HOLDING(Wallet.TYPE, Wallet.BOOKING_HOLDING, "Đang được hold trong booking."),
    WALLET_STATUS_BOOKING_PAYED(Wallet.TYPE, Wallet.BOOKING_PAYED, "Đã thanh toán tiền cho booking."),
    WALLET_STATUS_BOOKING_RECEIVE(Wallet.TYPE, Wallet.BOOKING_RECEIVE, "Đã nhận tiền booking."),
    WALLET_STATUS_WITHDRAW_REQUEST(Wallet.TYPE, Wallet.WITHDRAW_REQUEST, "Yêu cầu rút tiền."),
    WALLET_STATUS_WITHDRAW_FINISH(Wallet.TYPE, Wallet.WITHDRAW_FINISH, "Yêu cầu rút tiền thành công."),
    WALLET_STATUS_WITHDRAW_FAIL(Wallet.TYPE, Wallet.WITHDRAW_FAIL, "Yêu cầu rút tiền không thành công"),
    WALLET_STATUS_REFUND_REQUEST(Wallet.TYPE, Wallet.REFUND_REQUEST, "Yêu cầu hoàn tiền."),
    WALLET_STATUS_REFUND_FINISH(Wallet.TYPE, Wallet.REFUND_FINISH, "Yêu cầu hoàn tiền thành công"),
    WALLET_STATUS_REFUND_FAILED(Wallet.TYPE, Wallet.REFUND_FAILED, "Yêu cầu hoàn tiền không thành công"),
    // ================= TRANSACTION =================
    TRANSACTION_NOT_PAID(Transaction.TYPE, Transaction.NOT_PAID, "Yêu cầu nộp tiền vào ví chưa được thanh toán."),
    TRANSACTION_PAID(Transaction.TYPE, Transaction.PAID, "Đơn đã được thanh toán"),
    // ================= FEED BACK =================
    FEED_BACK_ACTIVE(FeedBack.TYPE, FeedBack.ACTIVE, "Đánh giá được kích hoạt"),
    FEED_BACK_INACTIVE(FeedBack.TYPE, FeedBack.INACTIVE, "Đánh giá không được kích hoạt"),
    // ================= PAYMENT =================
    PAYMENT_PAID(Payment.TYPE, Payment.PAID, "Đơn hàng đã thanh toán"),
    PAYMENT_NOT_PAID(Payment.TYPE, Payment.NOT_PAID, "Đơn hàng chưa được thanh toán"),

    // ================= WITHDRAW =================
    WITHDRAW_SUCCESS(WithdrawalStatus.TYPE, WithdrawalStatus.SUCCESS, "Rút tiền thành công"),
    WITHDRAW_FAIL(WithdrawalStatus.TYPE, WithdrawalStatus.FAIL, "Rút tiền không thàn công"),
    WITHDRAW_REQUEST(WithdrawalStatus.TYPE, WithdrawalStatus.REQUEST, "Yêu cầu rút tiền"),

    // ================== TRAINING SESSION ===================
    SESSION_NOT_STARTED(TrainingSession.TYPE, TrainingSession.NOT_STARTED, "Buổi tập chưa bắt đầu"),
    SESSION_STARTED(TrainingSession.TYPE, TrainingSession.STARTED, "Buổi tập đã bắt đầu"),
    SESSION_ABSENT(TrainingSession.TYPE, TrainingSession.ABSENT, "Buổi tập không hoàn thành"),
    SESSION_SUCCESSFUL(TrainingSession.TYPE, TrainingSession.SUSSECCFUL, "Buổi tập hoàn thành"),
    SESSION_CANCELLED(TrainingSession.TYPE, TrainingSession.CANCELLED, "Buổi tập đã hủy");
    private final String type;
    private final String name;
    private final String description;
}
