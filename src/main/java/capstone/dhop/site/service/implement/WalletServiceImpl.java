package capstone.dhop.site.service.implement;

import capstone.dhop.site.dto.ResponseData;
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
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;

@Service
@RequiredArgsConstructor
@Slf4j(topic = "Wallet Service")
@Transactional(rollbackOn = {ApplicationException.class, Exception.class})
class WalletServiceImpl implements WalletService {

    private final WalletRepository walletRepository;
    private final PaymentRepository paymentRepository;
    private final WalletTransactionRepository walletTransactionRepository;
    private final StatusHelperService statusHelperService;
    private final UserRepository userRepository;

    private final static String PAYOS_STATUS_PAID = "PAID";


    @Override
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

        if (PAYOS_STATUS_PAID.equalsIgnoreCase(payOsStatus)) {
            newStatus = statusHelperService.get(StatusEnum.PAYMENT_PAID);

            BigDecimal amountToDeposit = BigDecimal.valueOf(payment.getAmount());

            BigDecimal updatedBalance = wallet.getBalance().add(amountToDeposit);

            wallet.setBalance(updatedBalance);

            payment.setStatus(newStatus);

            Status walletTransactionStatus = statusHelperService.get(StatusEnum.TRANSACTION_PAID);

            WalletTransaction walletTransaction = WalletTransaction.builder()
                    .wallet(wallet)
                    .amount(amountToDeposit)
                    .payment(payment)
                    .type(WalletTransactionType.DEPOSIT)
                    .amount(amountToDeposit)
                    .status(walletTransactionStatus)
                    .description("Nạp tiền từ PayOS order " + orderCode)
                    .build();

            payment.setWalletTransaction(walletTransaction);

            this.walletRepository.save(wallet);
            this.walletTransactionRepository.save(walletTransaction);
            this.paymentRepository.save(payment);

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
        User user = userRepository
                .findByUserUUID(
                        SecurityContextHolder.getContext().getAuthentication().getName())
                .orElseThrow(() -> new ApplicationException(ErrorConstant.USER_NOT_FOUND));

        return ResponseData.builder()
                .code(200)
                .message("Balance fetched successfully")
                .result(user.getWallet().getBalance())
                .build();
    }
}
