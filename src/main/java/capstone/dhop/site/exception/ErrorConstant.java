package capstone.dhop.site.exception;

import lombok.AllArgsConstructor;
import lombok.Getter;
import org.springframework.http.HttpStatus;

@Getter
@AllArgsConstructor
public enum ErrorConstant {
    INVALID_KEY(1, "Khoá không hợp lệ", HttpStatus.FORBIDDEN),
    EMAIL_NOT_FOUND(2, "Không tìm thấy email", HttpStatus.NOT_FOUND),
    UNAUTHENTICATED(3, "Chưa xác thực", HttpStatus.FORBIDDEN),
    PASSWORD_NOT_MATCH(4, "Email hoặc mật khẩu không đúng", HttpStatus.FORBIDDEN),
    INVALID_TOKEN(5, "Token không hợp lệ", HttpStatus.UNAUTHORIZED),
    UNAUTHORIZED(6, "Không có quyền truy cập", HttpStatus.FORBIDDEN),
    USER_NOT_FOUND(7, "Không tìm thấy người dùng", HttpStatus.NOT_FOUND),
    VERIFY_TOKEN_FAILED(8, "Xác thực token thất bại", HttpStatus.FORBIDDEN),
    TOKEN_TYPE_MISMATCH(9, "Loại token không khớp", HttpStatus.CONFLICT),
    TOKEN_EXPIRED(10, "Token đã hết hạn", HttpStatus.FORBIDDEN),
    TOKEN_REVOKED(11, "Token đã bị thu hồi", HttpStatus.FORBIDDEN),
    ALREADY_LOGGED_OUT(12, "Tài khoản đã đăng xuất", HttpStatus.FORBIDDEN),
    EMAIL_ALREADY_EXISTS(13, "Email đã tồn tại, vui lòng dùng email khác", HttpStatus.FORBIDDEN),
    PASSWORD_LENGTH(14, "Mật khẩu phải có độ dài tối thiểu {min}", HttpStatus.FORBIDDEN),
    USER_NOT_ACTIVE(15, "Tài khoản người dùng chưa được kích hoạt", HttpStatus.UNAUTHORIZED),
    INVALID_OTP(16, "Mã OTP không chính xác", HttpStatus.FORBIDDEN),
    EXPIRED_OTP(17, "Mã OTP đã hết hạn", HttpStatus.FORBIDDEN),
    SENT_EMAIL_ERROR(18, "Gửi email lỗi", HttpStatus.FORBIDDEN),
    OTP_NOT_MATCHES(19, "Mã OTP không đúng", HttpStatus.FORBIDDEN),
    CONVERSATION_NOT_FOUND(20, "Không tìm thấy hội thoại", HttpStatus.NOT_FOUND);

    private final int code;
    private final String message;
    private final HttpStatus status;
}
