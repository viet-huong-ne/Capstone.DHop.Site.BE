package capstone.dhop.site.controller;

import capstone.dhop.site.dto.ResponseData;
import capstone.dhop.site.service.interfaces.WalletService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
@RequestMapping("/wallets")
@Tag(
        name = "Wallet Controller",
        description =
                """
        API ví tiền của user trên nền tảng.

        **Các chức năng chính:**
        - Nhận callback thành công nạp tiền từ cổng thanh toán (PayOS, v.v.)
        - Lấy số dư ví hiện tại của user

        Thường được sử dụng kết hợp với `WalletTransactionController` để hiển thị lịch sử giao dịch.
        """)
class WalletController {

    private final WalletService walletService;

    @PostMapping("/success")
    @Operation(
            summary = "Callback nạp tiền vào ví sau khi thanh toán thành công",
            description =
                    """
            **Roles:** USER (current user), được redirect từ cổng thanh toán.

            API này được FE gọi sau khi user hoàn tất thanh toán trên cổng (PayOS, ...).
            FE nhận được `status` và `orderCode` từ redirect link rồi gọi API này để:
            - Xác nhận giao dịch thành công/thất bại
            - Cập nhật số dư ví trong hệ thống

            **Query Parameters:**
            - `status`: Trạng thái giao dịch từ PayOS (ví dụ: `PAID`, `CANCELLED`, `PENDING`, ...)
            - `orderCode`: Mã đơn hàng thanh toán trả về từ PayOS

            **Response (`ResponseData`):**
            - Thông tin giao dịch / số dư ví sau khi xử lý.
            """)
    ResponseEntity<ResponseData> depositMoneyIntoWallet(
            @RequestParam(value = "status") String payOsStatus, @RequestParam(value = "orderCode") Long orderCode) {
        return ResponseEntity.ok(walletService.depositMoneyIntoWallet(payOsStatus, orderCode));
    }

    @PostMapping("/check-balance")
    @Operation(
            summary = "Lấy số dư ví hiện tại của user",
            description =
                    """
            **Roles:** USER, DANCER, CHOREOGRAPHER, STAFF, ADMIN (nếu có ví riêng).

            Trả về số dư ví hiện tại của account đang đăng nhập.

            **Response (`ResponseData`):**
            - `result`: Object chứa số dư ví và có thể kèm theo một số metadata khác (currency, lastUpdated, ...).
            """)
    ResponseEntity<ResponseData> checkBalance() {
        return ResponseEntity.ok(walletService.getWalletBalance());
    }
}
