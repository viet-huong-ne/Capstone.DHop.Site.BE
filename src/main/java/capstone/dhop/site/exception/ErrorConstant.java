package capstone.dhop.site.exception;

import lombok.AllArgsConstructor;
import lombok.Getter;
import org.springframework.http.HttpStatus;

@Getter
@AllArgsConstructor
public enum ErrorConstant {
    INVALID_KEY(403, "Khóa không hợp lệ", HttpStatus.FORBIDDEN),
    EMAIL_NOT_FOUND(404, "Không tìm thấy email", HttpStatus.NOT_FOUND),
    UNAUTHENTICATED(401, "Chưa xác thực", HttpStatus.UNAUTHORIZED),
    PASSWORD_NOT_MATCH(401, "Email hoặc mật khẩu không đúng", HttpStatus.UNAUTHORIZED),
    INVALID_TOKEN(403, "Token không hợp lệ", HttpStatus.FORBIDDEN),
    UNAUTHORIZED(401, "Không có quyền truy cập", HttpStatus.UNAUTHORIZED),
    USER_NOT_FOUND(404, "Không tìm thấy người dùng", HttpStatus.NOT_FOUND),
    VERIFY_TOKEN_FAILED(403, "Xác thực token thất bại", HttpStatus.FORBIDDEN),
    TOKEN_TYPE_MISMATCH(403, "Loại token không khớp", HttpStatus.FORBIDDEN),
    TOKEN_EXPIRED(403, "Token đã hết hạn", HttpStatus.FORBIDDEN),
    TOKEN_REVOKED(403, "Token đã bị thu hồi", HttpStatus.FORBIDDEN),
    ALREADY_LOGGED_OUT(403, "Tài khoản đã đăng xuất", HttpStatus.FORBIDDEN),
    EMAIL_ALREADY_EXISTS(400, "Email đã tồn tại, vui lòng dùng email khác", HttpStatus.BAD_REQUEST),
    PASSWORD_LENGTH(400, "Mật khẩu phải có độ dài tối thiểu {min}", HttpStatus.BAD_REQUEST),
    PASSWORD_NOT_BLANK(400, "Mật khẩu không được để trống", HttpStatus.BAD_REQUEST),
    USER_NOT_ACTIVE(401, "Tài khoản người dùng chưa được kích hoạt", HttpStatus.UNAUTHORIZED),
    INVALID_OTP(403, "Mã OTP không chính xác", HttpStatus.FORBIDDEN),
    EXPIRED_OTP(403, "Mã OTP đã hết hạn", HttpStatus.FORBIDDEN),
    EXPIRED_OTP_GENERATE_NEW(403, "Mã OTP đã hết hạn, vui lòng nhập OTP mới được gửi từ email", HttpStatus.FORBIDDEN),
    SENT_EMAIL_ERROR(400, "Gửi email thất bại", HttpStatus.BAD_REQUEST),
    OTP_NOT_MATCHES(403, "Mã OTP không đúng", HttpStatus.FORBIDDEN),
    CONVERSATION_NOT_FOUND(404, "Không tìm thấy hội thoại", HttpStatus.NOT_FOUND),
    UPDATE_SUBSCRIPTION_FAILE(403, "Cập nhật không thành công", HttpStatus.FORBIDDEN),
    SUBSCRIPTION_NOT_FOUND(404, "Không tìm thấy subscription", HttpStatus.NOT_FOUND),
    STATUS_NOT_FOUND(404, "Không tìm thấy trạng thái", HttpStatus.NOT_FOUND),
    INVALID_DATE_RANGE(400, "Ngày bắt đầu phải trước ngày kết thúc", HttpStatus.BAD_REQUEST),
    OVERLAPPING_SUBSCRIPTION(400, "Người dùng đã có subscription trong khoảng thời gian này", HttpStatus.BAD_REQUEST),
    USER_ALREADY_HAS_ACTIVE_SUBSCRIPTION(400, "Người dùng đã có subscription đang hoạt động", HttpStatus.BAD_REQUEST),
    SUBSCRIPTION_TYPE_CONFLICT(400, "Trùng loại subscription", HttpStatus.CONFLICT),
    SUBSCRIPTION_EXIST(400, "Subscription đã tồn tại", HttpStatus.BAD_REQUEST),
    ADD_SUBSCRIPTION_FAILED(400, "Thêm subscription thất bại", HttpStatus.BAD_REQUEST),
    CONTENT_SUBSCRIPTION_NOT_BLANK(400, "Nội dung subscription không được để trống", HttpStatus.BAD_REQUEST),
    DURATION_MIN_VALUE(400, "Thời lượng phải lớn hơn {value} và không được trống", HttpStatus.BAD_REQUEST),
    NAME_SUBSCRIPTION_IS_REQUIRED(400, "Tên subscription là bắt buộc", HttpStatus.BAD_REQUEST),
    PRICE_VALUE(400, "Giá phải lớn hơn {value} và không được trống", HttpStatus.BAD_REQUEST),
    OTP_ALREADY_USED(400, "Mã OTP đã được sử dụng", HttpStatus.BAD_REQUEST),
    BOOKING_NOT_FOUND(404, "booking not found", HttpStatus.NOT_FOUND),
    NO_RIGHT_COMMENT(403, "Bạn không có quyền feedback booking này", HttpStatus.FORBIDDEN),
    RATING_VALUE(400, "Rating value must be greater than 0", HttpStatus.BAD_REQUEST),
    BOOKING_FEEDBACK(400, "bookingId, fromUserId và toUserId không được null", HttpStatus.BAD_REQUEST),
    COMMENT_NOT_BLANK(400, "Comment not blank", HttpStatus.BAD_REQUEST),
    ID_NOT_NULL(400, "Id not null", HttpStatus.BAD_REQUEST),
    ACCOUNT_NOT_ACTIVE(400, "Tài khoản chưa được kích hoạt, vui lòng xác nhận OTP", HttpStatus.RESET_CONTENT),
    ACCOUNT_ALREADY_ACTIVE(403, "Tài khoản đã được kích hoạt", HttpStatus.FORBIDDEN),
    EXTRA_SERVICE_NOT_FOUND(404, "Không tìm thấy dịch vụ", HttpStatus.NOT_FOUND),
    EMAIL_NOT_NULL(403, "Email không được trống", HttpStatus.FORBIDDEN),
    DANCER_PHONE_PATTERN_NOT_CORRECT(400, "Dancer phone not valid pattern", HttpStatus.BAD_REQUEST),
    DANCER_PHONE_NOT_BLANK(400, "Dancer phone can not be empty", HttpStatus.BAD_REQUEST),
    DANCER_DANCE_CREW_NAME_NOT_EMPTY(400, "Dance crew name can not be empty", HttpStatus.BAD_REQUEST),
    PAYMENT_MIN_VALUE_ERROR(400, "Mệnh giá tối thiểu của tiền nạp vào ví là {value} VND", HttpStatus.BAD_REQUEST),
    PAYMENT_NOT_FOUND(404, "Payment not found", HttpStatus.NOT_FOUND),
    PAYMENT_NOT_LINK_TO_AN_USER(400, "Payment not linked to any user", HttpStatus.BAD_REQUEST),
    DANCER_AREA_SIZE_VALUE(400, "Dancer must choose at least {min} area to working", HttpStatus.BAD_REQUEST),
    ACCESS_DENIED_(403, "Bạn không có quyền thực hiện hành động này", HttpStatus.FORBIDDEN),
    DANCER_AREA_NOT_EMPTY(400, "Dancer area can not empty", HttpStatus.BAD_REQUEST),
    DANCER_NOT_FOUND(404, "Dancer not found", HttpStatus.NOT_FOUND),
    CHOREOGRAPHER_NOT_FOUND(404, "Choreographer not found", HttpStatus.NOT_FOUND),
    TOKEN_GENERATION_FAILED(403, "Generated token failed", HttpStatus.FORBIDDEN),
    DANCER_NOT_REGISTER(403, "Dancer not register", HttpStatus.BAD_REQUEST),
    CHOREOGRAPHER_NOT_REGISTER(400, "Choreographer not register", HttpStatus.BAD_REQUEST),
    ROLE_NOT_FOUND(400, "Role not found", HttpStatus.BAD_REQUEST),
    BOOKING_CANT_NOT_FEEDBACK(400, "Dịch vụ không thể đánh giá", HttpStatus.BAD_REQUEST),
    BOOKING_FEEDBACK_NOT_FOUND(400, "Không tìm thây đánh giá của dịch vụ", HttpStatus.NOT_FOUND),
    DANCER_MEMBER_NAME_NOT_EMPTY(400, "Tên thành viên không được để trống", HttpStatus.BAD_REQUEST),
    CAN_NOT_COMPLAIN(400, "Không đủ điều kiện để khiếu nại", HttpStatus.FORBIDDEN),
    WITHDRAWAL_REQUEST_MIN_VALUE(400, "Withdrawal request at least {value}", HttpStatus.BAD_REQUEST),
    WITHDRAWAL_NOT_FOUND(400, "Withdrawal not found", HttpStatus.BAD_REQUEST),
    WITHDRAWAL_NOT_NOT_NULL(400, "Withdrawal note can't not be null", HttpStatus.BAD_REQUEST),
    CURRENT_BALANCE_NOT_ENOUGH(
            400, "Current balance not enough to withdraw, must at least 300000VND", HttpStatus.BAD_REQUEST);

    private final int code;
    private final String message;
    private final HttpStatus status;
}
