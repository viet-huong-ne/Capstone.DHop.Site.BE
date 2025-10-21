package capstone.dhop.site.service.implement;

import capstone.dhop.site.dto.ResponseData;
import capstone.dhop.site.dto.response.wallet.WalletTransactionResponse;
import capstone.dhop.site.exception.ApplicationException;
import capstone.dhop.site.exception.ErrorConstant;
import capstone.dhop.site.model.*;
import capstone.dhop.site.model.enums.StatusEnum;
import capstone.dhop.site.model.enums.WalletTransactionType;
import capstone.dhop.site.repository.PaymentRepository;
import capstone.dhop.site.repository.UserRepository;
import capstone.dhop.site.repository.WalletRepository;
import capstone.dhop.site.repository.WalletTransactionRepository;
import capstone.dhop.site.service.interfaces.StatusHelperService;
import capstone.dhop.site.service.interfaces.WalletService;
import jakarta.transaction.Transactional;
import java.math.BigDecimal;
import java.util.List;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
@Slf4j(topic = "Wallet Service")
class WalletServiceImpl implements WalletService {

    private final WalletRepository walletRepository;
    private final PaymentRepository paymentRepository;
    private final WalletTransactionRepository walletTransactionRepository;
    private final StatusHelperService statusHelperService;
    private final UserRepository userRepository;

    @Override
    @Transactional
    public ResponseData depositMoneyIntoWallet(String payOsStatus, Long orderCode) {
        Payment payment = paymentRepository
                .findByOrderCode(String.valueOf(orderCode))
                .orElseThrow(() -> new ApplicationException(ErrorConstant.PAYMENT_NOT_FOUND));

        if (payment.getStatus().getStatusName().equals(StatusEnum.PAYMENT_PAID.getName())) {
            return ResponseData.builder()
                    .code(400)
                    .message("Payment already processed")
                    .build();
        }

        User user = payment.getUser();

        if (user == null) {
            throw new ApplicationException(ErrorConstant.PAYMENT_NOT_LINK_TO_AN_USER);
        }

        Wallet wallet = user.getWallet();

        Status newStatus;

        if ("PAID".equalsIgnoreCase(payOsStatus)) {
            newStatus = statusHelperService.get(StatusEnum.PAYMENT_PAID);

            wallet.setBalance(wallet.getBalance().add(BigDecimal.valueOf(payment.getAmount())));
            walletRepository.save(wallet);

            payment.setStatus(newStatus);
            paymentRepository.save(payment);

            Status walletTransactionStatus = statusHelperService.get(StatusEnum.TRANSACTION_PAID);

            WalletTransaction walletTransaction = WalletTransaction.builder()
                    .wallet(wallet)
                    .amount(BigDecimal.valueOf(payment.getAmount()))
                    .payment(payment)
                    .type(WalletTransactionType.DEPOSIT)
                    .amount(BigDecimal.valueOf(payment.getAmount()))
                    .status(walletTransactionStatus)
                    .description("Nạp tiền từ PayOS order " + orderCode)
                    .build();

            walletTransactionRepository.save(walletTransaction);
            payment.setWalletTransaction(walletTransaction);
            paymentRepository.save(payment);

            return ResponseData.builder()
                    .code(200)
                    .message(StatusEnum.PAYMENT_PAID.getDescription())
                    .build();
        } else {

            newStatus = statusHelperService.get(StatusEnum.PAYMENT_NOT_PAID);

            payment.setStatus(newStatus);
            paymentRepository.save(payment);

            return ResponseData.builder()
                    .code(400)
                    .message(StatusEnum.PAYMENT_NOT_PAID.getDescription())
                    .build();
        }
    }

    @Override
    public ResponseData getWalletBalance() {
        String userUUID = SecurityContextHolder.getContext().getAuthentication().getName();

        User user = userRepository
                .findByUserUUID(userUUID)
                .orElseThrow(() -> new ApplicationException(ErrorConstant.USER_NOT_FOUND));

        return ResponseData.builder()
                .code(200)
                .message("Balance fetched successfully")
                .result(user.getWallet().getBalance())
                .build();
    }

    @Override
    public List<WalletTransactionResponse> getWalletTransactionHistory() {
        List<WalletTransaction> list = walletTransactionRepository.findAllByUserUUIDAndStatus(
                SecurityContextHolder.getContext().getAuthentication().getName(), StatusEnum.PAYMENT_PAID.name());
        return list.stream().map(WalletTransactionResponse::from).toList();
    }
}
