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
    EMAIL_ALREADY_EXISTS(400, "Email đã tồn tại, vui lòng sử dụng email khác", HttpStatus.BAD_REQUEST),
    PASSWORD_LENGTH(400, "Mật khẩu phải có độ dài tối thiểu {min} ký tự", HttpStatus.BAD_REQUEST),
    PASSWORD_NOT_BLANK(400, "Mật khẩu không được để trống", HttpStatus.BAD_REQUEST),
    USER_NOT_ACTIVE(401, "Tài khoản chưa được kích hoạt", HttpStatus.UNAUTHORIZED),
    INVALID_OTP(403, "Mã OTP không hợp lệ", HttpStatus.FORBIDDEN),
    EXPIRED_OTP(403, "Mã OTP đã hết hạn", HttpStatus.FORBIDDEN),
    EXPIRED_OTP_GENERATE_NEW(
            403, "Mã OTP đã hết hạn, vui lòng nhập mã OTP mới được gửi qua email", HttpStatus.FORBIDDEN),
    SENT_EMAIL_ERROR(400, "Gửi email thất bại", HttpStatus.BAD_REQUEST),
    OTP_NOT_MATCHES(403, "Mã OTP không đúng", HttpStatus.FORBIDDEN),
    CONVERSATION_NOT_FOUND(404, "Không tìm thấy hội thoại", HttpStatus.NOT_FOUND),
    UPDATE_SUBSCRIPTION_FAILE(403, "Cập nhật gói đăng ký thất bại", HttpStatus.FORBIDDEN),
    SUBSCRIPTION_NOT_FOUND(404, "Không tìm thấy gói đăng ký", HttpStatus.NOT_FOUND),
    STATUS_NOT_FOUND(404, "Không tìm thấy trạng thái", HttpStatus.NOT_FOUND),
    INVALID_DATE_RANGE(400, "Ngày bắt đầu phải trước ngày kết thúc", HttpStatus.BAD_REQUEST),
    OVERLAPPING_SUBSCRIPTION(400, "Người dùng đã có gói đăng ký trong khoảng thời gian này", HttpStatus.BAD_REQUEST),
    USER_ALREADY_HAS_ACTIVE_SUBSCRIPTION(400, "Người dùng đã có gói đăng ký đang hoạt động", HttpStatus.BAD_REQUEST),
    SUBSCRIPTION_TYPE_CONFLICT(400, "Trùng loại gói đăng ký", HttpStatus.CONFLICT),
    SUBSCRIPTION_EXIST(400, "Gói đăng ký đã tồn tại", HttpStatus.BAD_REQUEST),
    ADD_SUBSCRIPTION_FAILED(400, "Thêm gói đăng ký thất bại", HttpStatus.BAD_REQUEST),
    CONTENT_SUBSCRIPTION_NOT_BLANK(400, "Nội dung gói đăng ký không được để trống", HttpStatus.BAD_REQUEST),
    DURATION_MIN_VALUE(400, "Thời lượng phải lớn hơn {value} và không được để trống", HttpStatus.BAD_REQUEST),
    NAME_SUBSCRIPTION_IS_REQUIRED(400, "Tên gói đăng ký là bắt buộc", HttpStatus.BAD_REQUEST),
    PRICE_VALUE(400, "Giá phải lớn hơn {value} và không được để trống", HttpStatus.BAD_REQUEST),
    OTP_ALREADY_USED(400, "Mã OTP đã được sử dụng", HttpStatus.BAD_REQUEST),
    BOOKING_NOT_FOUND(404, "Không tìm thấy đơn hàng", HttpStatus.NOT_FOUND),
    BOOKING_NOT_PAID(
            400, "Booking chưa được thanh toán. Vui lòng thanh toán trước khi accept.", HttpStatus.BAD_REQUEST),
    NO_RIGHT_COMMENT(403, "Bạn không có quyền đánh giá đơn hàng này", HttpStatus.FORBIDDEN),
    RATING_VALUE(400, "Giá trị đánh giá phải lớn hơn 0", HttpStatus.BAD_REQUEST),
    BOOKING_FEEDBACK(400, "bookingId, fromUserId và toUserId không được để trống", HttpStatus.BAD_REQUEST),
    COMMENT_NOT_BLANK(400, "Bình luận không được để trống", HttpStatus.BAD_REQUEST),
    ID_NOT_NULL(400, "Id không được để trống", HttpStatus.BAD_REQUEST),
    ACCOUNT_NOT_ACTIVE(400, "Tài khoản chưa được kích hoạt, vui lòng xác nhận mã OTP", HttpStatus.RESET_CONTENT),
    ACCOUNT_ALREADY_ACTIVE(403, "Tài khoản đã được kích hoạt", HttpStatus.FORBIDDEN),
    EXTRA_SERVICE_NOT_FOUND(404, "Không tìm thấy dịch vụ bổ sung", HttpStatus.NOT_FOUND),
    EMAIL_NOT_NULL(403, "Email không được để trống", HttpStatus.FORBIDDEN),
    DANCER_PHONE_PATTERN_NOT_CORRECT(400, "Số điện thoại không hợp lệ", HttpStatus.BAD_REQUEST),
    DANCER_PHONE_NOT_BLANK(400, "Số điện thoại không được để trống", HttpStatus.BAD_REQUEST),
    DANCER_DANCE_CREW_NAME_NOT_EMPTY(400, "Tên nhóm nhảy không được để trống", HttpStatus.BAD_REQUEST),
    PAYMENT_MIN_VALUE_ERROR(400, "Mệnh giá tối thiểu để nạp vào ví là {value} VND", HttpStatus.BAD_REQUEST),
    REFUND_AMOUNT_INVALID(400, "Số tiền hoàn không hợp lệ", HttpStatus.BAD_REQUEST),
    PAYMENT_NOT_FOUND(404, "Không tìm thấy thông tin thanh toán", HttpStatus.NOT_FOUND),
    PAYMENT_NOT_LINK_TO_AN_USER(400, "Giao dịch thanh toán không liên kết với người dùng nào", HttpStatus.BAD_REQUEST),
    DANCER_AREA_SIZE_VALUE(400, "Dancer phải chọn ít nhất {min} khu vực để làm việc", HttpStatus.BAD_REQUEST),
    ACCESS_DENIED_(403, "Bạn không có quyền thực hiện hành động này", HttpStatus.FORBIDDEN),
    DANCER_AREA_NOT_EMPTY(400, "Khu vực hoạt động của dancer không được để trống", HttpStatus.BAD_REQUEST),
    DANCER_NOT_FOUND(404, "Không tìm thấy dancer", HttpStatus.NOT_FOUND),
    CHOREOGRAPHER_NOT_FOUND(404, "Không tìm thấy biên đạo", HttpStatus.NOT_FOUND),
    TOKEN_GENERATION_FAILED(403, "Tạo token thất bại", HttpStatus.FORBIDDEN),
    GENERATE_QR_FAILED(404, "Tạo mã QR thất bại", HttpStatus.NOT_FOUND),
    SESSION_NOT_FOUND(404, "Không tìm thấy buổi tập", HttpStatus.NOT_FOUND),
    CUSTOMER_CHECKED_IN(400, "Khách hàng đã check-in", HttpStatus.BAD_REQUEST),
    CHOREOGRAPHER_CHECKED_IN(400, "Biên đạo đã check-in", HttpStatus.BAD_REQUEST),
    DANCER_NOT_REGISTER(403, "Dancer chưa đăng ký", HttpStatus.BAD_REQUEST),
    CHOREOGRAPHER_NOT_REGISTER(400, "Biên đạo chưa đăng ký", HttpStatus.BAD_REQUEST),
    ROLE_NOT_FOUND(400, "Không tìm thấy vai trò", HttpStatus.BAD_REQUEST),
    BOOKING_CANT_NOT_FEEDBACK(400, "Dịch vụ này không thể đánh giá", HttpStatus.BAD_REQUEST),
    BOOKING_FEEDBACK_NOT_FOUND(400, "Không tìm thấy đánh giá của dịch vụ", HttpStatus.NOT_FOUND),
    DANCER_MEMBER_NAME_NOT_EMPTY(400, "Tên thành viên không được để trống", HttpStatus.BAD_REQUEST),
    CAN_NOT_COMPLAIN(400, "Không đủ điều kiện để khiếu nại", HttpStatus.FORBIDDEN),
    COMPLAIN_LIMIT_EXCEEDED(
            400, "Bạn đã khiếu nại 2 lần cho booking này. Không thể khiếu nại thêm", HttpStatus.BAD_REQUEST),
    WITHDRAWAL_REQUEST_MIN_VALUE(400, "Số tiền rút tối thiểu là {value}", HttpStatus.BAD_REQUEST),
    WITHDRAWAL_NOT_FOUND(404, "Không tìm thấy yêu cầu rút tiền", HttpStatus.NOT_FOUND),
    WITHDRAWAL_NOT_NOT_NULL(400, "Ghi chú rút tiền không được để trống", HttpStatus.BAD_REQUEST),
    CURRENT_BALANCE_NOT_ENOUGH(
            400, "Số dư hiện tại không đủ để rút, tối thiểu phải còn 300.000 VND", HttpStatus.BAD_REQUEST),
    AREA_NOT_FOUND(404, "Không tìm thấy khu vực", HttpStatus.NOT_FOUND),
    COMPLAIN_NOT_FOUND(404, "Không tìm thấy khiếu nại", HttpStatus.NOT_FOUND),
    COMPLAIN_CANNOT_BE_CANCELLED(400, "Chỉ có thể hủy khiếu nại khi đang ở trạng thái mới tạo", HttpStatus.BAD_REQUEST),
    INSUFFICIENT_BALLANCE(400, "Số dư không đủ để đặt đơn", HttpStatus.BAD_REQUEST),
    TRAINING_SESSION_UNAVAILABLE(400, "Buổi tập đã có người đặt", HttpStatus.BAD_REQUEST),
    TRAINING_SESSION_NOT_NULL(400, "Buổi tập không được để trống", HttpStatus.BAD_REQUEST),
    TRAINING_SESSION_NOT_FOUND(400, "Không tìm thấy buổi tập", HttpStatus.BAD_REQUEST),
    DANCE_TYPE_NOT_FOUND(404, "Không tìm thấy thể loại nhảy", HttpStatus.NOT_FOUND),
    STUDENT_LEVEL_NOT_FOUND(404, "Không tìm thấy trình độ học viên", HttpStatus.NOT_FOUND),
    STAFF_ALREADY_EXIST(400, "Email nhân viên này đã tồn tại", HttpStatus.BAD_REQUEST),
    WALLET_TRANSACTION_NOT_FOUND(404, "Không tìm thấy giao dịch ví", HttpStatus.NOT_FOUND),
    STAFF_WALLET_NOT_FOUND(404, "Không tìm thấy ví của staff", HttpStatus.NOT_FOUND),
    ADMIN_WALLET_NOT_FOUND(404, "Không tìm thấy ví của admin", HttpStatus.NOT_FOUND),
    PLATFORM_WALLET_NOT_FOUND(404, "Không tìm thấy ví của nền tảng", HttpStatus.NOT_FOUND),
    WALLET_NOT_FOUND(404, "Không tìm thấy ví", HttpStatus.NOT_FOUND),
    INVALID_REFUND_DISTRIBUTION(400, "Tổng phần trăm hoàn tiền phải bằng 100%", HttpStatus.BAD_REQUEST),
    DATE_REQUIRED(400, "thời gian không được trống", HttpStatus.BAD_REQUEST),
    START_BEFORE_END(400, "Ngày bắt đầu phải trước ngày kết thúc", HttpStatus.BAD_REQUEST),
    CHECK_IN_BEFORE_FEEDBACK(400, "Bạn cần phải check in trước khi feedback buổi tập", HttpStatus.BAD_REQUEST),
    CHECK_IN_TIME_INVALID(
            400,
            "Chỉ có thể check-in trong khoảng -30 phút trước giờ bắt đầu và +30 phút sau giờ kết thúc",
            HttpStatus.BAD_REQUEST),
    TRAINING_SESSION_TOO_SOON(
            400, "Buổi tập phải diễn ra sau ít nhất 48 giờ kể từ thời điểm đặt đơn.", HttpStatus.BAD_REQUEST),
    CAN_NOT_MODIFIED_DATE(400, "Bạn không thể cập nhật giờ tập vì đơn hàng đã được xác nhận", HttpStatus.BAD_REQUEST),
    PERFORMANCE_NOT_FOUND(404, "không tìm thấy", HttpStatus.NOT_FOUND),
    AREA_IN_USE(409, "Khu vực đang được sử dụng", HttpStatus.CONFLICT),
    DANCE_TYPE_EXISTS(409, "Thể loại nhảy đã tồn tại", HttpStatus.CONFLICT),
    CREW_MEMBER_NOT_NULL(400, "Thành viên không được để trống", HttpStatus.BAD_REQUEST),
    INSUFFICIENT_CREW_MEMBERS(400, "Nhóm nhảy không đủ số lượng thành viên cần thiết", HttpStatus.BAD_REQUEST),
    INSUFFICIENT_AVAILABLE_CREW_MEMBERS(
            400, "Không đủ thành viên rảnh trùng khớp với thời gian bạn chọn", HttpStatus.BAD_REQUEST),
    DUPLICATE_CREW_MEMBER_SELECTION(
            400, "Không thể chọn trùng một thành viên nhiều lần trong cùng một booking", HttpStatus.BAD_REQUEST),
    CREW_MEMBER_NOT_FOUND(404, "Không tìm thấy thành viên", HttpStatus.NOT_FOUND),
    CREW_MEMBER_IN_USE(409, "Thành viên đang được sử dụng", HttpStatus.CONFLICT),
    BOOKING_DATE_IN_PAST(400, "Ngày đặt không được trong quá khứ", HttpStatus.BAD_REQUEST),
    INVALID_TIME_RANGE(400, "Giờ bắt đầu phải trước giờ kết thúc", HttpStatus.BAD_REQUEST),
    INVALID_QR_CODE(400, "QR code không hợp lệ", HttpStatus.BAD_REQUEST),
    RATING_REQUIRED(400, "Rating là bắt buộc", HttpStatus.BAD_REQUEST),
    BOOKING_STATUS_INVALID(400, "Trạng thái của đơn đang không hợp lệ", HttpStatus.BAD_REQUEST),
    CREW_SCHEDULE_CONFLICT(409, "Thành viên crew đã có lịch diễn trùng thời gian", HttpStatus.CONFLICT),
    NOTIFICATION_NOT_FOUND(404, "Không tìm thấy thông báo", HttpStatus.NOT_FOUND),
    NOT_LOGIN(401, "Tài khoản chưa đăng nhập vào hệ thống", HttpStatus.UNAUTHORIZED),
    NAME_NOT_NULL(403, "Tên không được để trống", HttpStatus.FORBIDDEN),
    INAPPROPRIATE_CONTENT(400, "Nội dung không phù hợp", HttpStatus.BAD_REQUEST),
    MIN_WITHDRAW_AMOUNT(400, "Số tiền rút tối thiểu là 300.000", HttpStatus.BAD_REQUEST),
    WITHDRAW_EXCEED_BALANCE(400, "Số tiền rút vượt quá số dư khả dụng", HttpStatus.BAD_REQUEST),
    BANK_ACCOUNT_REQUIRED(400, "Vui lòng cung cấp số tài khoản ngân hàng", HttpStatus.BAD_REQUEST),
    BOOKING_LIMIT_EXCEEDED(
            400,
            "Bạn đã đạt giới hạn số lượng booking cho phép. Vui lòng hoàn thành các booking hiện tại trước khi nhận booking mới",
            HttpStatus.BAD_REQUEST),
    PROVIDER_BOOKING_LIMIT_EXCEEDED(
            400,
            "Nhóm nhảy/biên đạo này đã đạt giới hạn số lượng booking. Vui lòng thử lại sau hoặc chọn nhóm nhảy/biên đạo khác",
            HttpStatus.BAD_REQUEST),
    ALREADY_DEACTIVATED(400, "Tài khoản đã được vô hiệu hóa", HttpStatus.BAD_REQUEST),
    INVALID_DATE(400, "Ngày không hợp lệ", HttpStatus.BAD_REQUEST),
    CONFLICTING_BOOKINGS(400, "Có booking trùng với ngày đã chọn", HttpStatus.BAD_REQUEST),
    CONFLICTING_SESSIONS(400, "Có buổi tập trùng với ngày đã chọn", HttpStatus.BAD_REQUEST),
    OVERLAPPING_UNAVAILABLE_PERIOD(400, "Kỳ vô hiệu hóa bị trùng lặp", HttpStatus.BAD_REQUEST),
    UNAVAILABLE_PERIOD_NOT_FOUND(404, "Không tìm thấy kỳ vô hiệu hóa", HttpStatus.NOT_FOUND),
    CANNOT_REACTIVATE_YET(
            400, "Chưa thể kích hoạt lại tài khoản. Phải đợi 14 ngày kể từ ngày vô hiệu hóa", HttpStatus.BAD_REQUEST),
    INVALID_STATUS(400, "Trạng thái không hợp lệ", HttpStatus.BAD_REQUEST),
    USER_UNAVAILABLE_ON_DATE(400, "Người dùng không khả dụng vào ngày này", HttpStatus.BAD_REQUEST),
    EXTRA_SERVICE_LOCATION(
            400, "Bạn đã chọn gói tập tại phòng của biên đạo, không cần nhập địa chỉ.", HttpStatus.BAD_REQUEST),
    LOCATION_IS_NOT_NULL(400, "Vui lòng nhập địa chỉ buổi tập.", HttpStatus.BAD_REQUEST),
    BOOKING_ACTIVATION_EXPIRED(
            400, "Đã quá 48 tiếng kể từ khi booking được kích hoạt. Booking đã bị hủy", HttpStatus.BAD_REQUEST),
    SYSTEM_VALUE_NOT_FOUND(404, "Không tìm thấy cài đặt", HttpStatus.NOT_FOUND),
    DANCE_TYPE_IN_USE(400, "Thể loại nhảy đang được sử dụng", HttpStatus.BAD_REQUEST),
    YEAR_EXPERIENCE(400, "Số năm kinh nghiệm không được trống và lớn hơn bằng 0", HttpStatus.BAD_REQUEST),
    TEAM_SIZE_NOT_EMPTY(400, "Thành viên trong nhóm phải có ít nhất một thành viên", HttpStatus.BAD_REQUEST),
    DANCE_TYPE_NOT_EMPTY(400, "Thể loại nhảy không được để trống và có ít nhất một thể loại", HttpStatus.BAD_REQUEST),
    PERMISSION_DENIED(
            403, "Bạn chưa mua gói dịch vụ VIP, nên không được phép sử dụng tính năng này", HttpStatus.FORBIDDEN),
    CREW_MEMBER_LIMIT_REQUIRES_SUBSCRIPTION(
            403,
            "Bạn cần mua gói đăng ký để tạo thêm thành viên. Gói cơ bản cho phép tối đa 15 thành viên, gói VIP cho phép tối đa 999 thành viên",
            HttpStatus.FORBIDDEN),
    CREW_MEMBER_LIMIT_EXCEEDED(
            400,
            "Bạn đã đạt giới hạn số lượng thành viên cho phép. Vui lòng nâng cấp gói đăng ký để tạo thêm thành viên",
            HttpStatus.BAD_REQUEST),
    PERFORMANCE_NOT_BLANK(400, "Mô tả không được trống", HttpStatus.BAD_REQUEST),
    PERFORMANCE_IMAGE_SIZE(400, "Yêu cầu ít nhất một bức ảnh", HttpStatus.BAD_REQUEST),
    PERFORMANCE_VIDEOS_SIZE(400, "Yêu cầu ít nhất một video", HttpStatus.BAD_REQUEST),
    PERFORMANCE_UNAUTHORIZED(401, "Bạn không có quyền chỉnh sửa nội dung của người khác", HttpStatus.UNAUTHORIZED),
    USER_BAN(401, "Bạn đã bị cấm sử dụng nền tảng", HttpStatus.UNAUTHORIZED),

    // ===== Job Posting Errors =====
    JOB_POST_NOT_FOUND(404, "Không tìm thấy công việc", HttpStatus.NOT_FOUND),
    JOB_POST_NOT_OPEN(400, "Công việc không còn mở để ứng tuyển", HttpStatus.BAD_REQUEST),
    JOB_POST_EXPIRED(400, "Công việc đã hết hạn", HttpStatus.BAD_REQUEST),
    JOB_POST_ALREADY_CLOSED(400, "Công việc đã đóng", HttpStatus.BAD_REQUEST),
    JOB_POST_CANNOT_EDIT(400, "Chỉ có thể chỉnh sửa công việc khi đang mở", HttpStatus.BAD_REQUEST),
    JOB_POST_CANNOT_DELETE(400, "Không thể xóa công việc vì đã có ứng viên được chọn", HttpStatus.BAD_REQUEST),
    JOB_POST_NOT_OWNER(403, "Bạn không có quyền thao tác với công việc này", HttpStatus.FORBIDDEN),
    JOB_POST_EVENT_TOO_SOON(400, "Sự kiện diễn ra trong vòng 48 giờ tới. Không thể đăng tin.", HttpStatus.BAD_REQUEST),
    JOB_APPLICATION_NOT_FOUND(404, "Không tìm thấy đơn ứng tuyển", HttpStatus.NOT_FOUND),
    JOB_APPLICATION_ALREADY_EXISTS(400, "Bạn đã ứng tuyển công việc này rồi", HttpStatus.BAD_REQUEST),
    JOB_APPLICATION_SCHEDULE_CONFLICT(
            400,
            "Bạn đã có booking/buổi tập trong thời gian này, không thể ứng tuyển. Chi tiết: {conflictDetail}",
            HttpStatus.BAD_REQUEST),
    JOB_APPLICATION_NOT_OWNER(403, "Bạn không có quyền thao tác với đơn ứng tuyển này", HttpStatus.FORBIDDEN),
    JOB_APPLICATION_ALREADY_ACCEPTED(400, "Đã có ứng viên được chọn cho công việc này", HttpStatus.BAD_REQUEST),
    JOB_APPLICATION_INVALID_STATUS(400, "Trạng thái đơn ứng tuyển không hợp lệ", HttpStatus.BAD_REQUEST),
    PROVIDER_TYPE_MISMATCH(400, "Loại provider không phù hợp với công việc này", HttpStatus.BAD_REQUEST),
    STUDENT_LEVEL_DONT_MATCH_CHOREO(400, "Biên đạo không biên cho người có trình độ này", HttpStatus.BAD_REQUEST),
    STUDENT_LEVEL_INVALID(400, "Biên đạo không còn biên cho trình độ này nữa", HttpStatus.BAD_REQUEST),
    EVENT_TYPE_NOT_FOUND(400, "Không tìm thấy loại sự kiện", HttpStatus.NOT_FOUND),
    FCM_TOKEN_IS_NULL(400, "FCM token không được trống", HttpStatus.BAD_REQUEST),
    AGE_MIN_SIZE(400, "Tuổi không hợp lệ. Vui lòng nhập tuổi hợp lệ.", HttpStatus.BAD_REQUEST),
    AGE_NOT_BLANK(400, "Tuổi không được để trống.", HttpStatus.BAD_REQUEST),
    GENDER_NOT_BLANK(400, "Giới tính không được để trống.", HttpStatus.BAD_REQUEST),
    AVATAR_NOT_NULL(400, "Vui lòng tải lên ảnh đại diện.", HttpStatus.BAD_REQUEST),
    BUSINESS_LICENSE_NOT_BLANK(400, "Vui lòng cung cấp giấy phép kinh doanh.", HttpStatus.BAD_REQUEST),
    IDENTIFICATION_DOCUMENT_NOT_BLANK(400, "Vui lòng cung cấp giấy tờ định danh.", HttpStatus.BAD_REQUEST),
    IDENTIFICATION_CODE_NOT_BLANK(400, "Vui lòng nhập số CCCD.", HttpStatus.BAD_REQUEST),
    IDENTIFICATION_CODE_SIZE_NOT_RIGHT(400, "Số CCCD phải đủ 12 chữ số.", HttpStatus.BAD_REQUEST),
    ADDRESS_NOT_BLANK(400, "Vui lòng nhập địa chỉ.", HttpStatus.BAD_REQUEST),
    NICK_NAME_NOT_NULL(400, "Vui lòng nhập biệt danh.", HttpStatus.BAD_REQUEST),
    IDENTIFICATION_CODE_MUST_BE_NUMBER(400, "Vui lòng nhập CCCD chỉ gồm chữ số.", HttpStatus.BAD_REQUEST),
    TRAINING_SESSION_TOO_SOON_STANDARD(
            400,
            "Buổi tập phải diễn ra sau ít nhất 1 tuần kể từ thời điểm đặt đơn với đặt lịch tiêu chuẩn.",
            HttpStatus.BAD_REQUEST),
    TRAINING_SESSION_URGENT_MIN(400, "Buổi tập gần nhất phải bắt đầu sau ít nhất 16 tiếng", HttpStatus.BAD_REQUEST),
    TRAINING_SESSION_URGENT_MAX(
            400, "Buôit tập không được đặt bắt đầu quá 48 tiếng khi đặt lịch khẩn cấp", HttpStatus.BAD_REQUEST),
    SHOW_URGENT_MIN(400, "Buổi biểu diễn phải bắt đầu sau ít nhất 16 tiếng", HttpStatus.BAD_REQUEST),
    SHOW_STANDARD_MIN(
            400, "Buổi biểu diễn phải bắt đầu sau ít nhất 1 tuần với đặt lịch tiêu chuẩn", HttpStatus.BAD_REQUEST),
    SHOW_URGENT_MAX(
            400, "Buôi biểu diễn không đuọc đặt sau quá 48 tiếng khi đặt lịch khẩn cấp", HttpStatus.BAD_REQUEST),
    CALL_TIME_AFTER_START(400, "Thời gian tập trung không được sau giờ bắt đầu biểu diễn", HttpStatus.BAD_REQUEST),
    CALL_TIME_TOO_EARLY(
            400,
            "Thời gian tập trung tại địa điểm diễn ra trước ít nhất 30 phút trước giờ bắt đầu",
            HttpStatus.BAD_REQUEST),
    PERFORMANCE_NOT_FLAGGED(400, "Performance không ở trạng thái bị đánh dấu", HttpStatus.BAD_REQUEST),
    INVALID_ACTION(400, "Hành động không hợp lệ", HttpStatus.BAD_REQUEST),
    CREW_MEMBERS_IS_NOT_EQUAL_WITH_BOOKING(
            400, "Bạn cần gán đủ thành viên nhóm theo đơn khách hàng đã đặt", HttpStatus.BAD_REQUEST),
    CREW_MEMBERS_NOT_READY_TO_RECIVE_BOOKING(400, "thành viên này không sẵn sàng để nhận đơn", HttpStatus.BAD_REQUEST),
    CREW_SCHEDULE_WAS_FULL_BOOKING(400, "có thành viên đang tham gia 3 đơn cùng lúc", HttpStatus.BAD_REQUEST),
    CREW_MEMBERS_INSUFFICIENT_WITH_USER_DEMAND(
            400, "Nhóm nhảy không đủ số lượng theo nhu cầu của khách hàng", HttpStatus.BAD_REQUEST),
    TIME_RANGE_BETWEEN_TWO_SESSION(400, "Hai buổi tập không được cách xa nhau quá 1 tuần", HttpStatus.BAD_REQUEST),
    CANNOT_BAN_USER_WITH_ACTIVE_BOOKING(
            400,
            "Không thể cấm người dùng này vì họ đang có booking đang trong quá trình thực hiện (ACTIVATE, IN_PROGRESS, WORK_DONE). Vui lòng đợi booking hoàn thành hoặc hủy booking trước khi cấm.",
            HttpStatus.BAD_REQUEST),
    CANNOT_REFUND_COMPLETED_BOOKING(
            400, "Không thể hoàn tiền cho booking đã hoàn thành. Vui lòng xử lý thủ công.", HttpStatus.BAD_REQUEST),
    HOLDING_TRANSACTION_NOT_FOUND(404, "Không tìm thấy giao dịch HOLDING của booking này.", HttpStatus.NOT_FOUND),
    HOLDING_TRANSACTION_ALREADY_PROCESSED(
            400, "Giao dịch HOLDING đã được xử lý, không thể hoàn tiền lại.", HttpStatus.BAD_REQUEST),
    INVALID_HOLDING_AMOUNT(400, "Số tiền HOLDING không hợp lệ.", HttpStatus.BAD_REQUEST),
    REFUND_AMOUNT_MISMATCH(400, "Tổng tiền hoàn không khớp với số tiền HOLDING.", HttpStatus.BAD_REQUEST),
    INVALID_BOOKING_STATUS_AFTER_REFUND(
            400, "Trạng thái booking sau khi hoàn tiền không hợp lệ.", HttpStatus.BAD_REQUEST),
    OTP_NOT_NULL(400, "OTP không được trống", HttpStatus.BAD_REQUEST),
    AREA_CITY_NOT_BLANK(400, "Thành phố không được để trống", HttpStatus.BAD_REQUEST),
    AREA_WARD_NOT_BLANK(400, "Quận không được để trống", HttpStatus.BAD_REQUEST),
    GOAL_INVALID(400, "Mục tiêu đang không hợp lệ", HttpStatus.BAD_REQUEST),
    DANCE_TYPE_INVALID(400, "Thể loại nhảy đang không hợp lệ", HttpStatus.BAD_REQUEST),
    BOOKING_NATURE_INVALID(400, "Loại booking không hợp lệ", HttpStatus.BAD_REQUEST),

    // ================= USER UNAVAILABLE =================
    CANNOT_RESUBMIT(400, "Chỉ có thể gửi lại đơn khi bị từ chối hoặc không hoạt động", HttpStatus.BAD_REQUEST),

    // Date validation errors
    UNAVAILABLE_START_DATE_IN_PAST(400, "Ngày bắt đầu vô hiệu hóa không được trong quá khứ", HttpStatus.BAD_REQUEST),
    UNAVAILABLE_DATE_IN_PAST(400, "Các ngày vô hiệu hóa không được trong quá khứ", HttpStatus.BAD_REQUEST),

    // Conflict errors with details
    UNAVAILABLE_HAS_CONFLICTS(
            400, "Không thể vô hiệu hóa vì có lịch trình conflict trong khoảng thời gian này", HttpStatus.BAD_REQUEST),
    UNAVAILABLE_HAS_ACTIVE_BOOKINGS(
            400,
            "Không thể vô hiệu hóa vì có booking đang hoạt động trong khoảng thời gian này",
            HttpStatus.BAD_REQUEST),
    UNAVAILABLE_HAS_ACTIVE_SESSIONS(
            400,
            "Không thể vô hiệu hóa vì có buổi tập đang hoạt động trong khoảng thời gian này",
            HttpStatus.BAD_REQUEST),
    UNAVAILABLE_HAS_PENDING_APPLICATIONS(
            400,
            "Không thể vô hiệu hóa vì có đơn ứng tuyển đang chờ duyệt trong khoảng thời gian này",
            HttpStatus.BAD_REQUEST),

    // Period status errors
    UNAVAILABLE_PERIOD_NOT_ACTIVE(
            400,
            "Kỳ vô hiệu hóa này không ở trạng thái ACTIVE. Chỉ có thể thao tác với period đang ACTIVE",
            HttpStatus.BAD_REQUEST),
    UNAVAILABLE_PERIOD_ALREADY_CANCELLED(400, "Kỳ vô hiệu hóa này đã bị hủy trước đó", HttpStatus.BAD_REQUEST),
    UNAVAILABLE_PERIOD_ALREADY_COMPLETED(400, "Kỳ vô hiệu hóa này đã hoàn thành", HttpStatus.BAD_REQUEST),

    // Ownership errors
    UNAVAILABLE_PERIOD_ACCESS_DENIED(
            403,
            "Bạn không có quyền truy cập kỳ vô hiệu hóa này. Chỉ chủ sở hữu mới có thể thao tác",
            HttpStatus.FORBIDDEN),

    // Reactivation errors
    UNAVAILABLE_REACTIVATION_TOO_EARLY(
            400,
            "Chưa thể kích hoạt lại. Với vô hiệu hóa dài hạn, bạn phải đợi đủ 14 ngày kể từ ngày bắt đầu",
            HttpStatus.BAD_REQUEST),
    UNAVAILABLE_LONG_TERM_ALREADY_EXISTS(
            400,
            "Bạn đã có kỳ vô hiệu hóa dài hạn đang hoạt động. Chỉ được phép có 1 LONG_TERM period cùng lúc",
            HttpStatus.BAD_REQUEST),

    // ================= JOB POST =================
    // Validation errors
    JOB_POST_INVALID_PROVIDER_TYPE(
            400, "Loại provider không hợp lệ. Chỉ chấp nhận DANCER hoặc CHOREOGRAPHER", HttpStatus.BAD_REQUEST),
    JOB_POST_STUDENT_LEVEL_INACTIVE(
            400, "Trình độ học viên này hiện không khả dụng. Vui lòng chọn trình độ khác", HttpStatus.BAD_REQUEST),
    JOB_POST_DANCE_TYPE_INACTIVE(
            400, "Thể loại nhảy này hiện không khả dụng. Vui lòng chọn thể loại khác", HttpStatus.BAD_REQUEST),
    JOB_POST_GOAL_INACTIVE(
            400, "Mục tiêu này hiện không khả dụng. Vui lòng chọn mục tiêu khác", HttpStatus.BAD_REQUEST),
    JOB_POST_BOOKING_NATURE_INVALID(
            400, "Loại booking không hợp lệ. Chỉ chấp nhận STANDARD hoặc URGENT", HttpStatus.BAD_REQUEST),
    JOB_POST_INVALID_APPLIED_PRICE(400, "Giá áp dụng phải lớn hơn 0", HttpStatus.BAD_REQUEST),

    // Status and ownership errors
    JOB_POST_STATUS_NOT_OPEN(
            400,
            "Job post này không ở trạng thái OPEN. Chỉ có thể thao tác với job post đang mở",
            HttpStatus.BAD_REQUEST),
    JOB_APPLICATION_NOT_POSTER(
            403,
            "Bạn không phải người đăng job post này. Chỉ người đăng mới có thể accept/reject applications",
            HttpStatus.FORBIDDEN),
    JOB_POST_ACCESS_DENIED_NOT_CHOREOGRAPHER(
            403, "Bạn cần có tài khoản Choreographer để thực hiện hành động này", HttpStatus.FORBIDDEN),
    JOB_POST_ACCESS_DENIED_NOT_DANCER(
            403, "Bạn cần có tài khoản Dancer để thực hiện hành động này", HttpStatus.FORBIDDEN),

    // ================= BOOKING =================
    // Status validation errors
    BOOKING_INVALID_STATUS_TRANSITION(
            400, "Không thể chuyển sang trạng thái này từ trạng thái hiện tại", HttpStatus.BAD_REQUEST),
    BOOKING_DANCE_TYPE_INACTIVE(400, "Thể loại nhảy này hiện không khả dụng", HttpStatus.BAD_REQUEST),
    BOOKING_GOAL_INACTIVE(400, "Mục tiêu này hiện không khả dụng", HttpStatus.BAD_REQUEST),
    BOOKING_NATURE_NOT_VALID(
            400, "Loại booking không hợp lệ. Chỉ chấp nhận STANDARD hoặc URGENT", HttpStatus.BAD_REQUEST),

    // Permission errors
    BOOKING_NOT_OWNER(403, "Bạn không phải chủ sở hữu của booking này", HttpStatus.FORBIDDEN),
    BOOKING_NOT_PROVIDER(403, "Bạn không phải provider được chỉ định cho booking này", HttpStatus.FORBIDDEN),

    // Crew-related errors
    BOOKING_CREW_NOT_BELONGS_TO_DANCER(403, "Crew member này không thuộc nhóm nhảy của bạn", HttpStatus.FORBIDDEN),
    BOOKING_CREW_DUPLICATE_SELECTION(
            400, "Không được chọn trùng crew member. Mỗi crew chỉ chọn 1 lần", HttpStatus.BAD_REQUEST),
    BOOKING_CREW_COUNT_MISMATCH(
            400, "Số lượng crew members được chọn không khớp với yêu cầu của booking", HttpStatus.BAD_REQUEST),
    DESIRED_PRICE_MORE_THAN_ZERO(400, "Số tiền mong muốn phải lớn hơn không hoặc có thể bỏ trống", HttpStatus.BAD_REQUEST),
    BOOKING_NOT_DANCER_BOOKING(400, "Đơn hàng này không phải là đơn hàng nhóm nhảy", HttpStatus.BAD_REQUEST),
    BOOKING_NOT_CHOREOGRAPHY_BOOKING(400, "Đơn hàng này không phải là đơn hàng của biên đạo", HttpStatus.BAD_REQUEST),
    BOOKING_ALREADY_PAID(400, "Đơn hàng đã được thanh toán, không thể cập nhật booking", HttpStatus.BAD_REQUEST),
    STUDENT_COUNT_MISMATCH(400, "Tổng số học sinh nam và nữ không khớp với tổng số học sinh", HttpStatus.BAD_REQUEST),
    STUDENT_COUNT_INVALID(400, "Số lượng học sinh không hợp lệ. Số lượng phải lớn hơn hoặc bằng 0", HttpStatus.BAD_REQUEST),
    CUSTOMER_PRICE_NULL(400, "Giá khách hàng không được để trống", HttpStatus.BAD_REQUEST),;

    private final int code;
    private final String message;
    private final HttpStatus status;
}
