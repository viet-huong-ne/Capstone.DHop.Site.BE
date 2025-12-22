package capstone.dhop.site.controller;

import capstone.dhop.site.dto.PageResponse;
import capstone.dhop.site.dto.response.wallet.WalletTransactionResponse;
import capstone.dhop.site.service.interfaces.WalletTransactionService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
@RequestMapping("/wallet/transactions")
@Tag(
        name = "Wallet Transaction Controller",
        description =
                """
        API lịch sử giao dịch ví của user.

        **Các loại giao dịch thường gặp:**
        - Nạp tiền (DEPOSIT)
        - Thanh toán booking (PAYMENT)
        - Hoàn tiền (REFUND)
        - Khấu trừ phí nền tảng (PLATFORM_FEE), v.v.
        """)
class WalletTransactionController {

    private final WalletTransactionService walletTransactionService;

    @GetMapping
    @Operation(
            summary = "Lấy lịch sử giao dịch ví (phân trang)",
            description =
                    """
            **Roles:** USER, DANCER, CHOREOGRAPHER, STAFF, ADMIN

            Lấy danh sách giao dịch ví của current user, sắp xếp theo thời gian tạo (mới nhất trước).

            **Query Parameters:**
            - `pageNo`: Số trang (default: 1)
            - `pageSize`: Số lượng phần tử mỗi trang (default: 10)

            **Response (`PageResponse<List<WalletTransactionResponse>>`):**
            - `content`: Danh sách giao dịch (id, type, amount, balanceAfter, description, createdAt, ...)
            - `pageNo`, `pageSize`, `totalPages`, `totalElements`
            """)
    ResponseEntity<PageResponse<List<WalletTransactionResponse>>> getWalletTransactionHistory(
            @RequestParam(defaultValue = "1") int pageNo, @RequestParam(defaultValue = "10") int pageSize) {
        return ResponseEntity.ok(walletTransactionService.getWalletTransactionHistory(pageNo, pageSize));
    }

    @GetMapping("/{id}")
    @Operation(
            summary = "Lấy chi tiết 1 giao dịch ví theo ID",
            description =
                    """
            **Roles:** USER, DANCER, CHOREOGRAPHER, STAFF, ADMIN

            Lấy chi tiết một giao dịch ví của current user.

            **Path Parameters:**
            - `id`: ID của giao dịch ví

            **Response (`WalletTransactionResponse`):**
            - Thông tin chi tiết giao dịch (số tiền, loại giao dịch, balance trước/sau, metadata liên quan booking, ...)
            """)
    ResponseEntity<WalletTransactionResponse> getWalletTransactionById(@PathVariable Long id) {
        return ResponseEntity.ok(walletTransactionService.getWalletTransactionHistoryById(id));
    }
}
