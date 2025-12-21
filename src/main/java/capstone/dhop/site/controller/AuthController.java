package capstone.dhop.site.controller;

import capstone.dhop.site.dto.ResponseData;
import capstone.dhop.site.dto.request.auth.*;
import capstone.dhop.site.dto.response.auth.AuthResponse;
import capstone.dhop.site.dto.response.auth.ForgotPasswordResponse;
import capstone.dhop.site.service.interfaces.AuthService;
import com.nimbusds.jose.JOSEException;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import java.text.ParseException;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Controller quản lý Authentication và Authorization.
 *
 * <h3>Mục đích:</h3>
 * <p>
 * Cung cấp các API để người dùng:
 * </p>
 * <ul>
 *   <li><b>Đăng ký:</b> Tạo tài khoản mới với xác thực OTP</li>
 *   <li><b>Đăng nhập:</b> Xác thực và nhận access token</li>
 *   <li><b>Quản lý mật khẩu:</b> Quên mật khẩu, reset mật khẩu</li>
 *   <li><b>Refresh token:</b> Làm mới access token</li>
 *   <li><b>Hoàn thiện thông tin:</b> Điền thông tin cho DANCER/CHOREOGRAPHER sau khi đăng ký</li>
 * </ul>
 *
 * <h3>Luồng đăng ký:</h3>
 * <ol>
 *   <li>User đăng ký với email/phone → Nhận OTP qua email/SMS</li>
 *   <li>User verify OTP → Tài khoản được kích hoạt và nhận token</li>
 *   <li>Nếu là Provider (DANCER/CHOREOGRAPHER), điền thông tin bổ sung</li>
 * </ol>
 *
 * <h3>Luồng quên mật khẩu:</h3>
 * <ol>
 *   <li>User yêu cầu reset password → Nhận OTP</li>
 *   <li>User verify OTP → Nhận reset token</li>
 *   <li>User reset password với token → Đăng nhập lại</li>
 * </ol>
 */
@RestController
@RequiredArgsConstructor
@RequestMapping("/auth")
@Tag(name = "Auth Controller", description = "API xác thực và quản lý tài khoản người dùng")
class AuthController {

    private final AuthService authService;

    @PostMapping("/login")
    @Operation(
            summary = "Đăng nhập vào hệ thống",
            description =
                    """
            **Roles:** Public (Không cần đăng nhập)
            
            Người dùng đăng nhập vào hệ thống bằng email/phone và mật khẩu.
            
            **Request Body:**
            Gửi `AuthRequest` với:
            - `email`: Email đăng nhập (bắt buộc)
            - `password`: Mật khẩu (bắt buộc)
            
            **Validation:**
            - Email phải tồn tại trong hệ thống
            - Mật khẩu phải đúng
            - Tài khoản phải đã được kích hoạt (đã verify OTP)
            
            **Response:**
            Trả về `AuthResponse` với:
            - `accessToken`: JWT access token (dùng để authenticate các request sau)
            - `refreshToken`: Refresh token (dùng để làm mới access token)
            - `tokenType`: Loại token (thường là "Bearer")
            - `expiresIn`: Thời gian hết hạn của access token (giây)
            - `user`: Thông tin user đã đăng nhập
            
            **Lưu trữ token:**
            - Lưu `accessToken` vào localStorage/sessionStorage hoặc memory
            - Lưu `refreshToken` vào secure storage (httpOnly cookie nếu có thể)
            - Gửi `accessToken` trong header: `Authorization: Bearer {accessToken}`
            
            **Lưu ý:**
            - Access token có thời gian hết hạn ngắn (thường 15-30 phút)
            - Khi access token hết hạn, dùng refresh token để lấy token mới
            - Nếu đăng nhập thất bại, kiểm tra email/password và trạng thái tài khoản
            
            **Error Responses:**
            - `401 UNAUTHORIZED`: Email hoặc mật khẩu sai
            - `403 FORBIDDEN`: Tài khoản chưa được kích hoạt (chưa verify OTP)
            - `400 BAD_REQUEST`: Dữ liệu không hợp lệ
            """)
    ResponseEntity<AuthResponse> login(@Valid @RequestBody AuthRequest request) {
        return ResponseEntity.ok(authService.login(request));
    }

    @PostMapping("/refresh")
    @Operation(
            summary = "Làm mới access token",
            description =
                    """
            **Roles:** Public (Chỉ cần refresh token hợp lệ)
            
            Làm mới access token khi token hiện tại đã hết hạn hoặc sắp hết hạn.
            
            **Request Body:**
            Gửi `TokenRequest` với:
            - `refreshToken`: Refresh token đã nhận từ lần đăng nhập trước
            
            **Response:**
            Trả về `AuthResponse` với:
            - `accessToken`: Access token mới
            - `refreshToken`: Refresh token mới (có thể giữ nguyên hoặc được cấp mới)
            - `tokenType`: "Bearer"
            - `expiresIn`: Thời gian hết hạn của access token mới
            - `user`: Thông tin user (có thể được refresh)
            
            **Khi nào cần refresh:**
            - Access token đã hết hạn (nhận 401 Unauthorized)
            - Access token sắp hết hạn (refresh trước khi hết hạn để tránh gián đoạn)
            - User mở lại app sau một thời gian dài
            
            **Luồng xử lý:**
            1. Gửi refresh token lên server
            2. Server validate refresh token
            3. Nếu hợp lệ, trả về access token mới
            4. Nếu không hợp lệ, yêu cầu user đăng nhập lại
            
            **Lưu ý:**
            - Refresh token cũng có thời gian hết hạn (thường dài hơn access token)
            - Nếu refresh token hết hạn, user phải đăng nhập lại
            - Luôn cập nhật token mới vào storage sau khi refresh thành công
            
            **Error Responses:**
            - `401 UNAUTHORIZED`: Refresh token không hợp lệ hoặc đã hết hạn
            - `400 BAD_REQUEST`: Refresh token không được gửi hoặc format sai
            """)
    ResponseEntity<AuthResponse> refresh(@RequestBody TokenRequest request) throws ParseException, JOSEException {
        return ResponseEntity.ok(authService.refreshToken(request));
    }

    @PostMapping("/register")
    @Operation(
            summary = "Đăng ký tài khoản mới",
            description =
                    """
            **Roles:** Public (Không cần đăng nhập)
            
            Người dùng đăng ký tài khoản mới trong hệ thống. Sau khi đăng ký, cần verify OTP để kích hoạt tài khoản.
            
            **Request Body:**
            Gửi `RegisterRequest` với:
            - `email`: Email đăng ký (bắt buộc, phải unique)
            - `password`: Mật khẩu (bắt buộc, phải đủ mạnh)
            - `phone`: Số điện thoại (bắt buộc, phải unique)
            - `name`: Tên người dùng (bắt buộc)
            - Các field khác tùy theo yêu cầu
            
            **Validation:**
            - Email phải hợp lệ và chưa được sử dụng
            - Phone phải hợp lệ và chưa được sử dụng
            - Password phải đủ mạnh (theo policy của hệ thống)
            
            **Response:**
            Trả về `ResponseData` với:
            - `code`: 201 (Created)
            - `message`: Thông báo đăng ký thành công và hướng dẫn verify OTP
            - `result`: Thông tin user vừa tạo (chưa được kích hoạt)
            
            **Luồng sau khi đăng ký:**
            1. Tài khoản được tạo với status INACTIVE
            2. OTP được gửi đến email/phone của user
            3. User cần gọi API `/auth/verify-otp` để verify và kích hoạt tài khoản
            4. Sau khi verify, user có thể đăng nhập
            
            **Lưu ý:**
            - Tài khoản chưa được kích hoạt không thể đăng nhập
            - OTP có thời gian hết hạn (thường 5-10 phút)
            - Nếu không nhận được OTP, có thể gọi `/auth/resend-otp`
            - Sau khi đăng ký, nếu là Provider (DANCER/CHOREOGRAPHER), cần điền thông tin bổ sung
            
            **Error Responses:**
            - `400 BAD_REQUEST`: Email/phone đã tồn tại hoặc dữ liệu không hợp lệ
            - `500 INTERNAL_SERVER_ERROR`: Lỗi gửi OTP
            """)
    ResponseEntity<ResponseData> register(@Valid @RequestBody RegisterRequest request) {
        return ResponseEntity.status(201).body(authService.register(request));
    }

    @PostMapping("/verify-otp")
    @Operation(
            summary = "Xác thực OTP và kích hoạt tài khoản",
            description =
                    """
            **Roles:** Public (Chỉ cần OTP hợp lệ)
            
            Người dùng xác thực OTP nhận được sau khi đăng ký để kích hoạt tài khoản và đăng nhập.
            
            **Request Body:**
            Gửi `OtpRequest` với:
            - `email`: Email đã đăng ký (bắt buộc)
            - `otp`: Mã OTP nhận được (bắt buộc)
            
            **Validation:**
            - Email phải tồn tại và chưa được kích hoạt
            - OTP phải đúng và chưa hết hạn
            - OTP chỉ có thể dùng một lần
            
            **Response:**
            Trả về `AuthResponse` với:
            - `accessToken`: JWT access token (user đã có thể sử dụng ngay)
            - `refreshToken`: Refresh token
            - `tokenType`: "Bearer"
            - `expiresIn`: Thời gian hết hạn
            - `user`: Thông tin user đã được kích hoạt
            
            **Luồng sau khi verify:**
            1. Tài khoản được kích hoạt (status → ACTIVE)
            2. User nhận được access token và refresh token
            3. User có thể sử dụng hệ thống ngay lập tức
            4. Nếu là Provider, có thể điền thông tin bổ sung
            
            **Lưu ý:**
            - OTP có thời gian hết hạn (thường 5-10 phút)
            - OTP chỉ có thể verify một lần
            - Nếu OTP hết hạn, cần gọi `/auth/resend-otp` để nhận OTP mới
            - Sau khi verify thành công, không thể verify lại với cùng OTP
            
            **Error Responses:**
            - `400 BAD_REQUEST`: OTP sai hoặc đã hết hạn
            - `404 NOT_FOUND`: Email không tồn tại hoặc đã được kích hoạt
            """)
    ResponseEntity<AuthResponse> verifyOtp(@RequestBody OtpRequest request) {
        return ResponseEntity.ok(authService.verifyOtpThenActiveUser(request));
    }

    @PostMapping("/forgot-password")
    @Operation(
            summary = "Yêu cầu đặt lại mật khẩu",
            description =
                    """
            **Roles:** Public (Không cần đăng nhập)
            
            Người dùng yêu cầu đặt lại mật khẩu khi quên mật khẩu. Hệ thống sẽ gửi OTP đến email/phone.
            
            **Request Body:**
            Gửi `ForgotPasswordRequest` với:
            - `email`: Email đã đăng ký (bắt buộc)
            
            **Validation:**
            - Email phải tồn tại trong hệ thống
            - Tài khoản phải đã được kích hoạt
            
            **Response:**
            Trả về `ResponseData` với:
            - `code`: 200 (OK)
            - `message`: Thông báo đã gửi OTP và hướng dẫn bước tiếp theo
            - `result`: null hoặc thông tin xác thực
            
            **Luồng sau khi yêu cầu:**
            1. OTP được gửi đến email/phone của user
            2. User gọi `/auth/verify-reset-password` để verify OTP
            3. Sau khi verify, user nhận reset token
            4. User gọi `/auth/reset-password` với reset token để đặt mật khẩu mới
            
            **Lưu ý:**
            - OTP có thời gian hết hạn (thường 5-10 phút)
            - Có thể gọi lại API này để nhận OTP mới nếu OTP cũ hết hạn
            - Không giới hạn số lần yêu cầu reset password (nhưng có rate limit)
            
            **Error Responses:**
            - `404 NOT_FOUND`: Email không tồn tại trong hệ thống
            - `400 BAD_REQUEST`: Tài khoản chưa được kích hoạt
            """)
    ResponseEntity<ResponseData> forgotPassword(@RequestBody ForgotPasswordRequest request) {
        return ResponseEntity.ok(authService.forgotPassword(request));
    }

    @PostMapping("/reset-password")
    @Operation(
            summary = "Đặt lại mật khẩu mới bằng reset token",
            description =
                    """
            **Roles:** Public (Chỉ cần reset token hợp lệ)
            
            Người dùng đặt lại mật khẩu mới sau khi đã verify OTP và nhận được reset token.
            
            **Request Body:**
            Gửi `ResetPasswordRequest` với:
            - `resetToken`: Reset token nhận được từ `/auth/verify-reset-password` (bắt buộc)
            - `newPassword`: Mật khẩu mới (bắt buộc, phải đủ mạnh)
            
            **Validation:**
            - Reset token phải hợp lệ và chưa hết hạn
            - Mật khẩu mới phải đủ mạnh (theo policy của hệ thống)
            - Mật khẩu mới không được trùng với mật khẩu cũ
            
            **Response:**
            Trả về `AuthResponse` với:
            - `accessToken`: JWT access token (user có thể đăng nhập ngay)
            - `refreshToken`: Refresh token
            - `tokenType`: "Bearer"
            - `expiresIn`: Thời gian hết hạn
            - `user`: Thông tin user
            
            **Luồng hoàn chỉnh:**
            1. User gọi `/auth/forgot-password` → Nhận OTP
            2. User gọi `/auth/verify-reset-password` với OTP → Nhận reset token
            3. User gọi `/auth/reset-password` với reset token và mật khẩu mới → Đăng nhập thành công
            
            **Lưu ý:**
            - Reset token chỉ có thể dùng một lần
            - Sau khi reset thành công, tất cả session cũ sẽ bị vô hiệu hóa
            - User nên đăng nhập lại trên tất cả thiết bị sau khi reset password
            
            **Error Responses:**
            - `400 BAD_REQUEST`: Reset token không hợp lệ, đã hết hạn, hoặc mật khẩu không đủ mạnh
            - `401 UNAUTHORIZED`: Reset token đã được sử dụng
            """)
    ResponseEntity<AuthResponse> resetPassword(@RequestBody ResetPasswordRequest request)
            throws ParseException, JOSEException {
        return ResponseEntity.ok(authService.resetPassword(request));
    }

    @PostMapping("/verify-reset-password")
    @Operation(
            summary = "Xác thực OTP để nhận reset token",
            description =
                    """
            **Roles:** Public (Chỉ cần OTP hợp lệ)
            
            Người dùng xác thực OTP nhận được từ `/auth/forgot-password` để nhận reset token dùng cho việc đặt lại mật khẩu.
            
            **Request Body:**
            Gửi `OtpRequest` với:
            - `email`: Email đã yêu cầu reset password (bắt buộc)
            - `otp`: Mã OTP nhận được (bắt buộc)
            
            **Validation:**
            - Email phải tồn tại và đã yêu cầu reset password
            - OTP phải đúng và chưa hết hạn
            - OTP chỉ có thể dùng một lần
            
            **Response:**
            Trả về `ForgotPasswordResponse` với:
            - `resetToken`: Token dùng để reset password (gửi trong `/auth/reset-password`)
            - `expiresIn`: Thời gian hết hạn của reset token (giây)
            - Các thông tin khác nếu có
            
            **Luồng sử dụng:**
            1. User gọi `/auth/forgot-password` → Nhận OTP
            2. User gọi API này với OTP → Nhận reset token
            3. User gọi `/auth/reset-password` với reset token → Đặt mật khẩu mới
            
            **Lưu ý:**
            - Reset token có thời gian hết hạn (thường 15-30 phút)
            - Reset token chỉ có thể dùng một lần
            - Nếu reset token hết hạn, cần yêu cầu OTP mới từ `/auth/forgot-password`
            
            **Error Responses:**
            - `400 BAD_REQUEST`: OTP sai hoặc đã hết hạn
            - `404 NOT_FOUND`: Email không tồn tại hoặc chưa yêu cầu reset password
            """)
    ResponseEntity<ForgotPasswordResponse> verifyForgotPassword(@RequestBody OtpRequest request) {
        return ResponseEntity.ok(authService.verifyForgotPasswordOtp(request));
    }

    @PostMapping("/resend-otp")
    @Operation(
            summary = "Gửi lại OTP",
            description =
                    """
            **Roles:** Public (Không cần đăng nhập)
            
            Người dùng yêu cầu gửi lại OTP nếu không nhận được hoặc OTP đã hết hạn.
            
            **Request Body:**
            Gửi `ForgotPasswordRequest` với:
            - `email`: Email đã đăng ký hoặc đã yêu cầu reset password (bắt buộc)
            
            **Response:**
            Trả về `ResponseData` với:
            - `code`: 200 (OK)
            - `message`: Thông báo đã gửi lại OTP
            - `result`: null hoặc thông tin xác thực
            
            **Khi nào cần gửi lại OTP:**
            - Không nhận được OTP trong email/SMS
            - OTP đã hết hạn (thường sau 5-10 phút)
            - OTP bị mất hoặc xóa nhầm
            
            **Lưu ý:**
            - OTP mới sẽ vô hiệu hóa OTP cũ
            - Có thể gửi lại nhiều lần nhưng có rate limit để tránh spam
            - Thời gian chờ giữa các lần gửi lại thường là 1-2 phút
            
            **Error Responses:**
            - `429 TOO_MANY_REQUESTS`: Gửi quá nhiều request trong thời gian ngắn
            - `404 NOT_FOUND`: Email không tồn tại
            """)
    ResponseEntity<ResponseData> resendOTP(@RequestBody ForgotPasswordRequest request) {
        return ResponseEntity.ok(authService.resendOtp(request));
    }

    @PostMapping("/dancer")
    @Operation(
            summary = "Điền thông tin cho nhóm nhảy sau khi đăng ký",
            description =
                    """
            **Roles:** USER đã đăng nhập (chưa có thông tin DANCER)
            
            Nhóm nhảy điền thông tin bổ sung sau khi đã đăng ký và verify OTP thành công.
            
            **Request Body:**
            Gửi `DancerRegisterRequest` với các thông tin:
            - `danceCrewName`: Tên nhóm nhảy (bắt buộc)
            - `about`: Mô tả về nhóm nhảy
            - `teamSize`: Số lượng thành viên
            - `price`: Giá dịch vụ (VND)
            - `yearExperience`: Số năm kinh nghiệm
            - `bankAccount`: Số tài khoản ngân hàng
            - `businessLicense`: Giấy phép kinh doanh (nếu có)
            - `areaIds`: Danh sách ID khu vực hoạt động
            - `danceTypeIds`: Danh sách ID thể loại nhảy
            - Các thông tin khác tùy theo yêu cầu
            
            **Validation:**
            - User phải đã đăng nhập và chưa có thông tin DANCER
            - Một số field có thể bắt buộc tùy theo business rules
            
            **Response:**
            Trả về `ResponseData` với:
            - `code`: 200 (OK)
            - `message`: Thông báo điền thông tin thành công
            - `result`: Thông tin DANCER vừa tạo
            
            **Luồng sau khi điền thông tin:**
            1. User được gán role DANCER
            2. Profile DANCER được tạo với thông tin đã điền
            3. User có thể sử dụng các tính năng dành cho DANCER (tạo booking, apply job post, etc.)
            
            **Lưu ý:**
            - Chỉ có thể điền thông tin một lần
            - Sau khi điền, có thể cập nhật thông tin qua API khác (nếu có)
            - Một số thông tin có thể cần staff approve trước khi hiển thị công khai
            
            **Mục đích:**
            - Hoàn thiện profile của nhóm nhảy
            - Cho phép nhóm nhảy sử dụng các tính năng provider
            - Hiển thị thông tin cho customer khi tìm kiếm
            
            **Error Responses:**
            - `400 BAD_REQUEST`: Dữ liệu không hợp lệ hoặc user đã có thông tin DANCER
            - `401 UNAUTHORIZED`: Chưa đăng nhập
            """)
    ResponseEntity<ResponseData> dancerFillInformation(@Valid @RequestBody DancerRegisterRequest request) {
        return ResponseEntity.ok(authService.dancerFillInformation(request));
    }

    @PostMapping("/choreographer")
    @Operation(
            summary = "Điền thông tin cho biên đạo viên sau khi đăng ký",
            description =
                    """
            **Roles:** USER đã đăng nhập (chưa có thông tin CHOREOGRAPHER)
            
            Biên đạo viên điền thông tin bổ sung sau khi đã đăng ký và verify OTP thành công.
            
            **Request Body:**
            Gửi `ChoreographerRegisterRequest` với các thông tin:
            - `studioName`: Tên studio/trung tâm (bắt buộc)
            - `about`: Mô tả về biên đạo viên/studio
            - `price`: Giá dịch vụ (VND)
            - `yearExperience`: Số năm kinh nghiệm
            - `bankAccount`: Số tài khoản ngân hàng
            - `businessLicense`: Giấy phép kinh doanh (nếu có)
            - `areaIds`: Danh sách ID khu vực hoạt động
            - `danceTypeIds`: Danh sách ID thể loại nhảy
            - Các thông tin khác tùy theo yêu cầu
            
            **Validation:**
            - User phải đã đăng nhập và chưa có thông tin CHOREOGRAPHER
            - Một số field có thể bắt buộc tùy theo business rules
            
            **Response:**
            Trả về `ResponseData` với:
            - `code`: 200 (OK)
            - `message`: Thông báo điền thông tin thành công
            - `result`: Thông tin CHOREOGRAPHER vừa tạo
            
            **Luồng sau khi điền thông tin:**
            1. User được gán role CHOREOGRAPHER
            2. Profile CHOREOGRAPHER được tạo với thông tin đã điền
            3. User có thể sử dụng các tính năng dành cho CHOREOGRAPHER (tạo booking, apply job post, etc.)
            
            **Lưu ý:**
            - Chỉ có thể điền thông tin một lần
            - Sau khi điền, có thể cập nhật thông tin qua API khác (nếu có)
            - Một số thông tin có thể cần staff approve trước khi hiển thị công khai
            
            **Mục đích:**
            - Hoàn thiện profile của biên đạo viên
            - Cho phép biên đạo viên sử dụng các tính năng provider
            - Hiển thị thông tin cho customer khi tìm kiếm
            
            **Error Responses:**
            - `400 BAD_REQUEST`: Dữ liệu không hợp lệ hoặc user đã có thông tin CHOREOGRAPHER
            - `401 UNAUTHORIZED`: Chưa đăng nhập
            """)
    ResponseEntity<ResponseData> choreographerFillInformation(
            @Valid @RequestBody ChoreographerRegisterRequest request) {
        return ResponseEntity.ok(authService.choreographerFillInformation(request));
    }
}
