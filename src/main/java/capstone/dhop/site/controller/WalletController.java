package capstone.dhop.site.controller;

import capstone.dhop.site.dto.ResponseData;
import capstone.dhop.site.dto.response.wallet.WalletTransactionResponse;
import capstone.dhop.site.service.interfaces.WalletService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
@RequestMapping("/wallets")
@Tag(name = "Wallet Controller")
class WalletController {

    private final WalletService walletService;

    @PostMapping("/success")
    @Operation(
            summary = "Deposit money into wallet",
            description = "FE will call this API with param status and orderCode from link")
    ResponseEntity<ResponseData> depositMoneyIntoWallet(
            @RequestParam(value = "status") String payOsStatus, @RequestParam(value = "orderCode") Long orderCode) {
        return ResponseEntity.ok(walletService.depositMoneyIntoWallet(payOsStatus, orderCode));
    }

    @PostMapping("/check-balance")
    @Operation(summary = "Check balance of current user")
    ResponseEntity<ResponseData> checkBalance() {
        return ResponseEntity.ok(walletService.getWalletBalance());
    }

    @GetMapping("/history")
    ResponseEntity<List<WalletTransactionResponse>> getWallTransactionHistory() {
        return ResponseEntity.ok(walletService.getWalletTransactionHistory());
    }
}
