package capstone.dhop.site.controller;

import capstone.dhop.site.dto.PageResponse;
import capstone.dhop.site.dto.response.wallet.WalletTransactionResponse;
import capstone.dhop.site.service.interfaces.WalletTransactionService;
import io.swagger.v3.oas.annotations.Operation;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
@RequestMapping("/wallet/transactions")
class WalletTransactionController {

    private final WalletTransactionService walletTransactionService;

    @GetMapping
    @Operation(summary = "Get wallet transaction history, the newest one comes first")
    ResponseEntity<PageResponse<List<WalletTransactionResponse>>> getWalletTransactionHistory(
            @RequestParam(defaultValue = "1") int pageNo, @RequestParam(defaultValue = "10") int pageSize) {
        return ResponseEntity.ok(walletTransactionService.getWalletTransactionHistory(pageNo, pageSize));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get wallet transaction by ID")
    ResponseEntity<WalletTransactionResponse> getWalletTransactionById(@PathVariable Long id) {
        return ResponseEntity.ok(walletTransactionService.getWalletTransactionHistoryById(id));
    }
}
