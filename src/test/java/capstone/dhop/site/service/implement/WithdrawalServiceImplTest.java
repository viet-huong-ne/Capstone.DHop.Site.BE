package capstone.dhop.site.service.implement;

import capstone.dhop.site.dto.ResponseData;
import capstone.dhop.site.dto.request.withdrawal.WithdrawalNoteRequest;
import capstone.dhop.site.dto.request.withdrawal.WithdrawalRequest;
import capstone.dhop.site.dto.response.withdrawal.WithdrawalResponse;
import capstone.dhop.site.event.NotificationEvent;
import capstone.dhop.site.exception.ApplicationException;
import capstone.dhop.site.exception.ErrorConstant;
import capstone.dhop.site.model.*;
import capstone.dhop.site.model.enums.StatusEnum;
import capstone.dhop.site.repository.WithdrawalRepository;
import capstone.dhop.site.service.interfaces.AuthService;
import capstone.dhop.site.service.interfaces.StatusHelperService;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.context.ApplicationEventPublisher;

import java.math.BigDecimal;
import java.util.HashSet;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@DisplayName("Withdrawal Service Unit Test")
@ExtendWith(MockitoExtension.class)
class WithdrawalServiceImplTest {

    @Mock
    private AuthService authService;
    @Mock
    private StatusHelperService statusHelperService;
    @Mock
    private WithdrawalRepository withdrawalRepository;
    @Mock
    private ApplicationEventPublisher applicationEventPublisher;

    @InjectMocks
    private WithdrawalServiceImpl withdrawalService;

    @Test
    @DisplayName("Submit: Success when balance enough and amount > 300k")
    void submitWithdrawalRequest_Success() {
        // Arrange
        WithdrawalRequest request = new WithdrawalRequest();
        request.setAmount(new BigDecimal("500000"));
        request.setBankAccount("123456789");
        request.setDescription("Rut tien");

        Wallet wallet = new Wallet();
        wallet.setBalance(new BigDecimal("1000000"));
        User user = User.builder().wallet(wallet).build();

        Status status = new Status();
        status.setStatusName(StatusEnum.WITHDRAW_REQUEST.getName());

        when(authService.getCurrentUser()).thenReturn(user);
        when(statusHelperService.get(StatusEnum.WITHDRAW_REQUEST)).thenReturn(status);

        // Act
        ResponseData response = withdrawalService.submitWithdrawalRequest(request);

        // Assert
        assertThat(response.getCode()).isEqualTo(200);
        assertThat(response.getMessage()).contains("Yêu cầu rút tiền đã được gửi thành công.");

        // Verify save được gọi đúng dữ liệu
        verify(withdrawalRepository).save(argThat(w ->
                w.getAmount().compareTo(new BigDecimal("500000")) == 0 &&
                        w.getUser().equals(user) &&
                        w.getStatus().equals(status)
        ));
    }

    @Test
    @DisplayName("Submit: Fail when amount < 300k")
    void submitWithdrawalRequest_AmountTooLow_ThrowsException() {
        // Arrange
        WithdrawalRequest request = new WithdrawalRequest();
        request.setAmount(new BigDecimal("299999"));

        Wallet wallet = new Wallet();
        wallet.setBalance(new BigDecimal("1000000"));
        User user = User.builder().wallet(wallet).build();

        when(authService.getCurrentUser()).thenReturn(user);

        // Act & Assert
        assertThatThrownBy(() -> withdrawalService.submitWithdrawalRequest(request))
                .isInstanceOf(ApplicationException.class)
                .hasMessageContaining(ErrorConstant.MIN_WITHDRAW_AMOUNT.getMessage());

        verify(withdrawalRepository, never()).save(any());
    }

    @Test
    @DisplayName("Submit: Fail when amount > balance")
    void submitWithdrawalRequest_ExceedBalance_ThrowsException() {
        // Arrange
        WithdrawalRequest request = new WithdrawalRequest();
        request.setAmount(new BigDecimal("500000"));

        Wallet wallet = new Wallet();
        wallet.setBalance(new BigDecimal("400000"));
        User user = User.builder().wallet(wallet).build();

        when(authService.getCurrentUser()).thenReturn(user);

        // Act & Assert
        assertThatThrownBy(() -> withdrawalService.submitWithdrawalRequest(request))
                .isInstanceOf(ApplicationException.class)
                .hasMessageContaining(ErrorConstant.WITHDRAW_EXCEED_BALANCE.getMessage());

        verify(withdrawalRepository, never()).save(any());
    }

    @Test
    @DisplayName("Approve: Subtract balance, Create Transaction, Update Status, Publish Event")
    void approveWithdrawal_Success() {
        // Arrange
        long withdrawalId = 1L;
        User adminUser = User.builder().name("Admin").build();

        // Target User & Wallet
        Wallet wallet = new Wallet();
        wallet.setBalance(new BigDecimal("1000000"));
        wallet.setTransactions(new HashSet<>()); // Set không có thứ tự

        User targetUser = User.builder()
                .userUUID("uuid-target")
                .wallet(wallet)
                .build();

        // Withdrawal Request
        Withdrawal withdrawal = Withdrawal.builder()
                .user(targetUser)
                .amount(new BigDecimal("300000"))
                .build();

        Status successStatus = new Status();
        successStatus.setId(1L);
        Status transactionStatus = new Status();
        transactionStatus.setId(2L);

        when(authService.getCurrentUser()).thenReturn(adminUser);
        when(withdrawalRepository.findWithdrawalById(withdrawalId)).thenReturn(Optional.of(withdrawal));
        when(statusHelperService.get(StatusEnum.WITHDRAW_SUCCESS)).thenReturn(successStatus);
        when(statusHelperService.get(StatusEnum.TRANSACTION_PAID)).thenReturn(transactionStatus);

        // Act
        withdrawalService.approveWithdrawal(withdrawalId);

        // Assert
        // 1. Kiểm tra tiền trong ví đã bị trừ
        assertThat(wallet.getBalance()).isEqualByComparingTo(new BigDecimal("700000"));

        // 2. Kiểm tra Transaction được tạo
        assertThat(wallet.getTransactions()).hasSize(1);

        WalletTransaction tx = wallet.getTransactions().stream().findFirst().get();

        assertThat(tx.getAmount()).isEqualByComparingTo(new BigDecimal("-300000"));
        assertThat(tx.getDescription()).contains("Admin");

        assertThat(withdrawal.getStatus()).isEqualTo(successStatus);
        assertThat(withdrawal.getProcessedBy()).isEqualTo(adminUser);
        assertThat(withdrawal.getProcessedAt()).isNotNull();

        // Kiểm tra withdrawal có được gán transaction không
        assertThat(withdrawal.getWalletTransaction()).isEqualTo(tx);

        // 4. Kiểm tra Event
        verify(applicationEventPublisher).publishEvent(any(NotificationEvent.class));
    }

    @Test
    @DisplayName("Approve: Not Found throws Exception")
    void approveWithdrawal_NotFound_ThrowsException() {
        when(authService.getCurrentUser()).thenReturn(new User());
        when(withdrawalRepository.findWithdrawalById(1L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> withdrawalService.approveWithdrawal(1L))
                .isInstanceOf(ApplicationException.class)
                .hasMessageContaining(ErrorConstant.WITHDRAWAL_NOT_FOUND.getMessage());
    }

    @Test
    @DisplayName("Deny: Update Status Fail, Add Note, Publish Event")
    void denyWithdrawal_Success() {
        // Arrange
        long id = 1L;
        WithdrawalNoteRequest request = new WithdrawalNoteRequest();
        request.setNote("Sai stk");

        User admin = User.builder().name("Admin").build();
        User targetUser = User.builder().userUUID("uuid-target").build();

        Withdrawal withdrawal = Withdrawal.builder()
                .user(targetUser)
                .build();

        Status failStatus = new Status();

        when(authService.getCurrentUser()).thenReturn(admin);
        when(withdrawalRepository.findWithdrawalById(id)).thenReturn(Optional.of(withdrawal));
        when(statusHelperService.get(StatusEnum.WITHDRAW_FAIL)).thenReturn(failStatus);

        // Act
        withdrawalService.denyWithdrawal(id, request);

        // Assert
        assertThat(withdrawal.getStatus()).isEqualTo(failStatus);
        assertThat(withdrawal.getNote()).isEqualTo("Sai stk");
        assertThat(withdrawal.getProcessedBy()).isEqualTo(admin);

        verify(withdrawalRepository).save(withdrawal);
        verify(applicationEventPublisher).publishEvent(any(NotificationEvent.class));
    }

    @Test
    @DisplayName("Get Pending: Return list")
    void getAllPendingWithdrawals_Success() {
        // 1. Tạo Status giả
        Status status = new Status();
        status.setId(1L);
        status.setStatusName("WITHDRAW_REQUEST");

        User user = User.builder()
                .name("Test User")
                .email("test@mail.com")
                .build();
        user.setId(99L);

        Withdrawal withdrawal = Withdrawal.builder()
                .amount(new java.math.BigDecimal("500000"))
                .user(user)
                .status(status)
                .build();
        withdrawal.setId(100L);

        // 4. Mock behavior
        when(statusHelperService.get(StatusEnum.WITHDRAW_REQUEST)).thenReturn(status);

        when(withdrawalRepository.findAllByStatus(status)).thenReturn(List.of(withdrawal));

        // 5. Act
        List<WithdrawalResponse> result = withdrawalService.getAllPendingWithdrawals();

        // 6. Assert
        assertThat(result).hasSize(1);
        assertThat(result.get(0).getAmount()).isEqualByComparingTo(new java.math.BigDecimal("500000"));
    }

    @Test
    @DisplayName("Get My Withdrawal: Return list")
    void getCurrentUserWithdrawal_Success() {
        // 1. Tạo User bằng Builder (chưa có ID)
        User user = User.builder()
                .avatar("avatar.jpg")
                .name("User")
                .email("email")
                .build();

        // 2. Set ID thủ công (vì ID nằm ở class cha)
        user.setId(99L);

        // --- Data giả lập cho Withdrawal ---
        Status status = new Status();
        status.setId(1L);

        // Tạo Withdrawal giả, nhớ gán User vào
        Withdrawal w1 = Withdrawal.builder().user(user).status(status).build();
        w1.setId(100L);
        Withdrawal w2 = Withdrawal.builder().user(user).status(status).build();
        w2.setId(101L);

        // 3. Mock behavior
        when(authService.getCurrentUser()).thenReturn(user);

        // Bây giờ user.getId() đã là 99L, khớp với mock repo
        when(withdrawalRepository.findAllByUser(user)).thenReturn(List.of(w1, w2));

        // 4. Act
        List<WithdrawalResponse> result = withdrawalService.getCurrentUserWithdrawal();

        // 5. Assert
        assertThat(result).hasSize(2);
    }
}
