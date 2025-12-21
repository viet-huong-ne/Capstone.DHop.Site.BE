package capstone.dhop.site.controller;

import capstone.dhop.site.dto.ResponseData;
import capstone.dhop.site.dto.request.withdrawal.WithdrawalNoteRequest;
import capstone.dhop.site.dto.request.withdrawal.WithdrawalRequest;
import capstone.dhop.site.dto.response.withdrawal.WithdrawalResponse;
import capstone.dhop.site.service.interfaces.WithdrawalService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

/**
 * Controller quản lý Withdrawal (Rút tiền).
 *
 * <h3>Mục đích:</h3>
 * <p>
 * Cung cấp các API để Provider rút tiền từ wallet và Staff quản lý các yêu cầu rút tiền:
 * </p>
 * <ul>
 *   <li><b>Provider API:</b> Tạo yêu cầu rút tiền, xem lịch sử rút tiền</li>
 *   <li><b>Staff API:</b> Duyệt (approve) hoặc từ chối (deny) yêu cầu rút tiền</li>
 * </ul>
 *
 * <h3>Luồng rút tiền:</h3>
 * <ol>
 *   <li>Provider có tiền trong wallet (từ booking đã hoàn thành)</li>
 *   <li>Provider tạo yêu cầu rút tiền → Status PENDING</li>
 *   <li>Staff review và approve/deny</li>
 *   <li>Nếu approve, tiền được chuyển đến tài khoản ngân hàng của Provider</li>
 * </ol>
 *
 * <h3>Lưu ý:</h3>
 * <ul>
 *   <li>Chỉ có thể rút tiền từ available balance (không phải pending revenue)</li>
 *   <li>Staff cần kiểm tra thông tin tài khoản ngân hàng trước khi approve</li>
 *   <li>Có thể có phí rút tiền tùy theo chính sách</li>
 * </ul>
 */
@RestController
@RequiredArgsConstructor
@RequestMapping("/withdrawals")
@Tag(name = "Withdrawal Controller", description = "API quản lý yêu cầu rút tiền của Provider")
class WithdrawalController {

    private final WithdrawalService withdrawalService;

    @PostMapping
    @PreAuthorize("hasRole('DANCER') || hasRole('CHOREOGRAPHY')")
    @Operation(
            summary = "Tạo yêu cầu rút tiền",
            description =
                    """
            **Roles:** DANCER, CHOREOGRAPHER
            
            Provider tạo yêu cầu rút tiền từ wallet của mình.
            
            **Request Body:**
            Gửi `WithdrawalRequest` với:
            - `amount`: Số tiền muốn rút (VND, bắt buộc)
            - `bankAccount`: Số tài khoản ngân hàng nhận tiền (bắt buộc)
            - `bankName`: Tên ngân hàng (bắt buộc)
            - `accountHolderName`: Tên chủ tài khoản (bắt buộc)
            - `note`: Ghi chú (optional)
            
            **Validation:**
            - Số tiền phải lớn hơn 0
            - Số tiền không được vượt quá available balance trong wallet
            - Thông tin tài khoản ngân hàng phải hợp lệ
            
            **Response:**
            Trả về `ResponseData` với:
            - `code`: 201 (Created)
            - `message`: Thông báo tạo yêu cầu thành công
            - `result`: Thông tin withdrawal request vừa tạo (status: PENDING)
            
            **Luồng sau khi tạo:**
            1. Yêu cầu được tạo với status PENDING
            2. Số tiền được trừ khỏi available balance (tạm giữ)
            3. Staff nhận notification để review
            4. Sau khi approve, tiền được chuyển đến tài khoản ngân hàng
            
            **Lưu ý:**
            - Chỉ có thể rút từ available balance (không phải pending revenue)
            - Có thể có phí rút tiền (sẽ được trừ vào amount)
            - Thời gian xử lý thường 1-3 ngày làm việc
            
            **Error Responses:**
            - `400 BAD_REQUEST`: Số tiền không hợp lệ hoặc vượt quá available balance
            - `401 UNAUTHORIZED`: Chưa đăng nhập hoặc không phải Provider
            """)
    ResponseEntity<ResponseData> submitWithdrawalRequest(@Valid @RequestBody WithdrawalRequest request) {
        return ResponseEntity.status(201).body(withdrawalService.submitWithdrawalRequest(request));
    }

    @GetMapping
    @Operation(
            summary = "Lấy danh sách tất cả yêu cầu rút tiền đang pending (Staff)",
            description =
                    """
            **Roles:** STAFF, ADMIN
            
            Staff xem danh sách tất cả các yêu cầu rút tiền đang chờ được duyệt.
            
            **Response:**
            Trả về danh sách `WithdrawalResponse` (không phân trang) với:
            - Thông tin withdrawal request
            - Thông tin Provider (DANCER/CHOREOGRAPHER)
            - Số tiền, thông tin tài khoản ngân hàng
            - Trạng thái (PENDING)
            - Thời gian tạo
            
            **Mục đích:**
            - Staff review các yêu cầu rút tiền
            - Kiểm tra thông tin tài khoản ngân hàng
            - Quyết định approve hoặc deny
            
            **Lưu ý:**
            - Chỉ hiển thị các yêu cầu có status PENDING
            - Staff cần verify thông tin trước khi approve
            """)
    ResponseEntity<List<WithdrawalResponse>> getAllWithdrawals() {
        return ResponseEntity.ok(withdrawalService.getAllPendingWithdrawals());
    }

    @PatchMapping("/approve/{id}")
    @PreAuthorize("hasRole('STAFF')")
    @Operation(
            summary = "Duyệt yêu cầu rút tiền (STAFF)",
            description =
                    """
            **Roles:** STAFF, ADMIN
            
            Staff duyệt yêu cầu rút tiền của Provider.
            
            **Path Parameters:**
            - `id`: ID của withdrawal request cần duyệt
            
            **Response:**
            Trả về `WithdrawalResponse` với:
            - Status đã chuyển sang APPROVED
            - Thông tin withdrawal đã được cập nhật
            
            **Luồng sau khi approve:**
            1. Status chuyển từ PENDING → APPROVED
            2. Tiền được chuyển đến tài khoản ngân hàng của Provider
            3. Provider nhận notification về việc rút tiền thành công
            4. Wallet của Provider được cập nhật
            
            **Lưu ý:**
            - Chỉ có thể approve các yêu cầu đang ở status PENDING
            - Cần verify thông tin tài khoản ngân hàng trước khi approve
            - Sau khi approve, không thể hoàn tác (cần liên hệ admin nếu có sai sót)
            
            **Error Responses:**
            - `404 NOT_FOUND`: Không tìm thấy withdrawal request
            - `400 BAD_REQUEST`: Yêu cầu không ở trạng thái PENDING
            """)
    ResponseEntity<WithdrawalResponse> approveWithdrawal(@PathVariable Long id) {
        return ResponseEntity.ok(withdrawalService.approveWithdrawal(id));
    }

    @PatchMapping("/deny/{id}")
    @PreAuthorize("hasRole('STAFF')")
    @Operation(
            summary = "Từ chối yêu cầu rút tiền (STAFF)",
            description =
                    """
            **Roles:** STAFF, ADMIN
            
            Staff từ chối yêu cầu rút tiền của Provider.
            
            **Path Parameters:**
            - `id`: ID của withdrawal request cần từ chối
            
            **Request Body:**
            Gửi `WithdrawalNoteRequest` với:
            - `note`: Lý do từ chối (bắt buộc) - Giải thích tại sao yêu cầu bị từ chối
            
            **Response:**
            Trả về `WithdrawalResponse` với:
            - Status đã chuyển sang DENIED
            - Note chứa lý do từ chối
            
            **Luồng sau khi deny:**
            1. Status chuyển từ PENDING → DENIED
            2. Số tiền được trả lại vào available balance của Provider
            3. Provider nhận notification với lý do từ chối
            
            **Lưu ý:**
            - Cần cung cấp lý do từ chối rõ ràng để Provider hiểu
            - Tiền sẽ được trả lại vào wallet ngay lập tức
            - Provider có thể tạo yêu cầu mới sau khi sửa lỗi
            
            **Error Responses:**
            - `404 NOT_FOUND`: Không tìm thấy withdrawal request
            - `400 BAD_REQUEST`: Yêu cầu không ở trạng thái PENDING hoặc note trống
            """)
    ResponseEntity<WithdrawalResponse> denyWithdrawal(
            @PathVariable Long id, @RequestBody @Valid WithdrawalNoteRequest request) {
        return ResponseEntity.ok(withdrawalService.denyWithdrawal(id, request));
    }

    @GetMapping("/list")
    @Operation(
            summary = "Lấy lịch sử rút tiền của Provider",
            description =
                    """
            **Roles:** DANCER, CHOREOGRAPHER (Provider đã đăng nhập)
            
            Provider xem lịch sử tất cả các yêu cầu rút tiền của mình (bao gồm cả PENDING, APPROVED, DENIED).
            
            **Response:**
            Trả về danh sách `WithdrawalResponse` (không phân trang) với:
            - Tất cả withdrawal requests của Provider hiện tại
            - Thông tin: số tiền, thông tin tài khoản, trạng thái, thời gian
            - Note (nếu bị deny)
            
            **Mục đích:**
            - Provider theo dõi lịch sử rút tiền
            - Kiểm tra trạng thái các yêu cầu đã gửi
            - Xem lý do từ chối nếu có
            
            **Lưu ý:**
            - Danh sách được sắp xếp theo thời gian tạo (mới nhất trước)
            - Bao gồm tất cả các trạng thái: PENDING, APPROVED, DENIED
            """)
    ResponseEntity<List<WithdrawalResponse>> getCurrentWithdrawals() {
        return ResponseEntity.ok(withdrawalService.getCurrentUserWithdrawal());
    }
}
