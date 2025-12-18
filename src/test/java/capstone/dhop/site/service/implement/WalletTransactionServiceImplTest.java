package capstone.dhop.site.service.implement;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

import capstone.dhop.site.dto.PageResponse;
import capstone.dhop.site.dto.response.wallet.WalletTransactionResponse;
import capstone.dhop.site.exception.ApplicationException;
import capstone.dhop.site.exception.ErrorConstant;
import capstone.dhop.site.model.*;
import capstone.dhop.site.model.enums.WalletTransactionType;
import capstone.dhop.site.repository.WalletTransactionRepository;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;

@ExtendWith(MockitoExtension.class)
class WalletTransactionServiceImplTest {

    @Mock
    private WalletTransactionRepository walletTransactionRepository;

    @Mock
    private SecurityContext securityContext;

    @Mock
    private Authentication authentication;

    @InjectMocks
    private WalletTransactionServiceImpl walletTransactionService;

    private WalletTransaction testTransaction;
    private Wallet testWallet;
    private Status testStatus;
    private Payment testPayment;
    private String testUserUUID;

    @BeforeEach
    void setUp() {
        testUserUUID = "test-uuid-123";

        User testUser = new User();
        testUser.setUserUUID(testUserUUID);
        testUser.setEmail("test@example.com");

        testStatus = new Status();
        testStatus.setId(1L);
        testStatus.setStatusName("IN_WALLET");

        testWallet = new Wallet();
        testWallet.setId(1L);
        testWallet.setUser(testUser);
        testWallet.setBalance(BigDecimal.valueOf(1000.00));

        testPayment = new Payment();
        testPayment.setId(1L);
        testPayment.setOrderCode("ORDER123");

        testTransaction = WalletTransaction.builder()
                .type(WalletTransactionType.DEPOSIT)
                .amount(BigDecimal.valueOf(500.00))
                .description("Test deposit")
                .wallet(testWallet)
                .status(testStatus)
                .payment(testPayment)
                .booking(null)
                .platformWallet(null)
                .build();
        testTransaction.setId(1L);
        testTransaction.setCreatedAt(Instant.now());

        SecurityContextHolder.setContext(securityContext);
    }

    @Test
    @DisplayName("Happy Case: Get wallet transaction history with valid pagination")
    void testGetWalletTransactionHistory_Success() {
        // Given
        int pageNo = 1;
        int pageSize = 10;

        List<WalletTransaction> transactions = Collections.singletonList(testTransaction);
        Page<WalletTransaction> transactionPage = new PageImpl<>(transactions);

        when(securityContext.getAuthentication()).thenReturn(authentication);
        when(authentication.getName()).thenReturn(testUserUUID);
        when(walletTransactionRepository.findAllByWallet_User_UserUUIDOrderByCreatedAtDesc(
                        eq(testUserUUID), any(Pageable.class)))
                .thenReturn(transactionPage);

        // When
        PageResponse<List<WalletTransactionResponse>> result =
                walletTransactionService.getWalletTransactionHistory(pageNo, pageSize);

        // Then
        assertNotNull(result);
        assertNotNull(result.getItems());
        assertEquals(1, result.getItems().size());
        assertEquals(pageNo, result.getPageNo());
        assertEquals(pageSize, result.getPageSize());
        assertEquals(1, result.getTotalElements());

        WalletTransactionResponse response = result.getItems().get(0);
        assertEquals(testTransaction.getId(), response.getWalletTransactionId());
        assertEquals(testTransaction.getAmount(), response.getAmount());
        assertEquals(testTransaction.getDescription(), response.getDescription());
        assertEquals(testTransaction.getType(), response.getType());
        assertEquals(testPayment.getOrderCode(), response.getOrderCode());
        assertEquals(testStatus.getStatusName(), response.getStatus());

        verify(walletTransactionRepository, times(1))
                .findAllByWallet_User_UserUUIDOrderByCreatedAtDesc(eq(testUserUUID), any(Pageable.class));
    }

    @Test
    @DisplayName("Happy Case: Get wallet transaction history with multiple transactions")
    void testGetWalletTransactionHistory_MultipleTransactions() {
        // Given
        int pageNo = 1;
        int pageSize = 10;

        WalletTransaction transaction2 = WalletTransaction.builder()
                .type(WalletTransactionType.WITHDRAW)
                .amount(BigDecimal.valueOf(200.00))
                .description("Test withdrawal")
                .wallet(testWallet)
                .status(testStatus)
                .payment(null)
                .build();
        transaction2.setId(2L);
        transaction2.setCreatedAt(Instant.now());

        List<WalletTransaction> transactions = Arrays.asList(testTransaction, transaction2);
        Page<WalletTransaction> transactionPage = new PageImpl<>(transactions);

        when(securityContext.getAuthentication()).thenReturn(authentication);
        when(authentication.getName()).thenReturn(testUserUUID);
        when(walletTransactionRepository.findAllByWallet_User_UserUUIDOrderByCreatedAtDesc(
                        eq(testUserUUID), any(Pageable.class)))
                .thenReturn(transactionPage);

        // When
        PageResponse<List<WalletTransactionResponse>> result =
                walletTransactionService.getWalletTransactionHistory(pageNo, pageSize);

        // Then
        assertNotNull(result);
        assertEquals(2, result.getItems().size());
        assertEquals(2, result.getTotalElements());
        verify(walletTransactionRepository, times(1))
                .findAllByWallet_User_UserUUIDOrderByCreatedAtDesc(eq(testUserUUID), any(Pageable.class));
    }

    @Test
    @DisplayName("Happy Case: Get wallet transaction history with page number 0 (auto-corrected to 1)")
    void testGetWalletTransactionHistory_PageNumberZero() {
        // Given
        int pageNo = 0;
        int pageSize = 10;

        List<WalletTransaction> transactions = Collections.singletonList(testTransaction);
        Page<WalletTransaction> transactionPage = new PageImpl<>(transactions);

        when(securityContext.getAuthentication()).thenReturn(authentication);
        when(authentication.getName()).thenReturn(testUserUUID);
        when(walletTransactionRepository.findAllByWallet_User_UserUUIDOrderByCreatedAtDesc(
                        eq(testUserUUID), any(Pageable.class)))
                .thenReturn(transactionPage);

        // When
        PageResponse<List<WalletTransactionResponse>> result =
                walletTransactionService.getWalletTransactionHistory(pageNo, pageSize);

        // Then
        assertNotNull(result);
        assertEquals(1, result.getPageNo());
        verify(walletTransactionRepository, times(1))
                .findAllByWallet_User_UserUUIDOrderByCreatedAtDesc(eq(testUserUUID), any(Pageable.class));
    }

    @Test
    @DisplayName("Happy Case: Get wallet transaction history with negative page number (auto-corrected to 1)")
    void testGetWalletTransactionHistory_NegativePageNumber() {
        // Given
        int pageNo = -5;
        int pageSize = 10;

        List<WalletTransaction> transactions = Collections.singletonList(testTransaction);
        Page<WalletTransaction> transactionPage = new PageImpl<>(transactions);

        when(securityContext.getAuthentication()).thenReturn(authentication);
        when(authentication.getName()).thenReturn(testUserUUID);
        when(walletTransactionRepository.findAllByWallet_User_UserUUIDOrderByCreatedAtDesc(
                        eq(testUserUUID), any(Pageable.class)))
                .thenReturn(transactionPage);

        // When
        PageResponse<List<WalletTransactionResponse>> result =
                walletTransactionService.getWalletTransactionHistory(pageNo, pageSize);

        // Then
        assertNotNull(result);
        assertEquals(1, result.getPageNo());
    }

    @Test
    @DisplayName("Happy Case: Get wallet transaction history with page size 0 (auto-corrected to 1)")
    void testGetWalletTransactionHistory_PageSizeZero() {
        // Given
        int pageNo = 1;
        int pageSize = 0;

        List<WalletTransaction> transactions = Collections.singletonList(testTransaction);
        Page<WalletTransaction> transactionPage = new PageImpl<>(transactions);

        when(securityContext.getAuthentication()).thenReturn(authentication);
        when(authentication.getName()).thenReturn(testUserUUID);
        when(walletTransactionRepository.findAllByWallet_User_UserUUIDOrderByCreatedAtDesc(
                        eq(testUserUUID), any(Pageable.class)))
                .thenReturn(transactionPage);

        // When
        PageResponse<List<WalletTransactionResponse>> result =
                walletTransactionService.getWalletTransactionHistory(pageNo, pageSize);

        // Then
        assertNotNull(result);
        assertEquals(1, result.getPageSize()); // Auto-corrected to 1
    }

    @Test
    @DisplayName("Happy Case: Get wallet transaction history with negative page size (auto-corrected to 1)")
    void testGetWalletTransactionHistory_NegativePageSize() {
        // Given
        int pageNo = 1;
        int pageSize = -10;

        List<WalletTransaction> transactions = Collections.singletonList(testTransaction);
        Page<WalletTransaction> transactionPage = new PageImpl<>(transactions);

        when(securityContext.getAuthentication()).thenReturn(authentication);
        when(authentication.getName()).thenReturn(testUserUUID);
        when(walletTransactionRepository.findAllByWallet_User_UserUUIDOrderByCreatedAtDesc(
                        eq(testUserUUID), any(Pageable.class)))
                .thenReturn(transactionPage);

        // When
        PageResponse<List<WalletTransactionResponse>> result =
                walletTransactionService.getWalletTransactionHistory(pageNo, pageSize);

        // Then
        assertNotNull(result);
        assertEquals(1, result.getPageSize()); // Auto-corrected to 1
    }

    @Test
    @DisplayName("Happy Case: Get wallet transaction history with empty result")
    void testGetWalletTransactionHistory_EmptyResult() {
        // Given
        int pageNo = 1;
        int pageSize = 10;

        Page<WalletTransaction> emptyPage = new PageImpl<>(List.of());

        when(securityContext.getAuthentication()).thenReturn(authentication);
        when(authentication.getName()).thenReturn(testUserUUID);
        when(walletTransactionRepository.findAllByWallet_User_UserUUIDOrderByCreatedAtDesc(
                        eq(testUserUUID), any(Pageable.class)))
                .thenReturn(emptyPage);

        // When
        PageResponse<List<WalletTransactionResponse>> result =
                walletTransactionService.getWalletTransactionHistory(pageNo, pageSize);

        // Then
        assertNotNull(result);
        assertEquals(0, result.getItems().size());
        assertEquals(0, result.getTotalElements());
    }

    @Test
    @DisplayName("Happy Case: Get wallet transaction history without payment (null orderCode)")
    void testGetWalletTransactionHistory_WithoutPayment() {
        // Given
        int pageNo = 1;
        int pageSize = 10;

        testTransaction.setPayment(null);
        List<WalletTransaction> transactions = List.of(testTransaction);
        Page<WalletTransaction> transactionPage = new PageImpl<>(transactions);

        when(securityContext.getAuthentication()).thenReturn(authentication);
        when(authentication.getName()).thenReturn(testUserUUID);
        when(walletTransactionRepository.findAllByWallet_User_UserUUIDOrderByCreatedAtDesc(
                        eq(testUserUUID), any(Pageable.class)))
                .thenReturn(transactionPage);

        // When
        PageResponse<List<WalletTransactionResponse>> result =
                walletTransactionService.getWalletTransactionHistory(pageNo, pageSize);

        // Then
        assertNotNull(result);
        assertEquals(1, result.getItems().size());
        assertNull(result.getItems().get(0).getOrderCode());
    }

    @Test
    @DisplayName("Happy Case: Get wallet transaction history with different transaction types")
    void testGetWalletTransactionHistory_DifferentTransactionTypes() {
        // Given
        int pageNo = 1;
        int pageSize = 10;

        WalletTransaction withdrawTransaction = WalletTransaction.builder()
                .type(WalletTransactionType.WITHDRAW)
                .amount(BigDecimal.valueOf(100.00))
                .description("Withdrawal")
                .wallet(testWallet)
                .status(testStatus)
                .build();
        withdrawTransaction.setId(2L);
        withdrawTransaction.setCreatedAt(Instant.now());

        WalletTransaction refundTransaction = WalletTransaction.builder()
                .type(WalletTransactionType.REFUND)
                .amount(BigDecimal.valueOf(50.00))
                .description("Refund")
                .wallet(testWallet)
                .status(testStatus)
                .build();
        refundTransaction.setId(3L);
        refundTransaction.setCreatedAt(Instant.now());

        List<WalletTransaction> transactions = Arrays.asList(testTransaction, withdrawTransaction, refundTransaction);
        Page<WalletTransaction> transactionPage = new PageImpl<>(transactions);

        when(securityContext.getAuthentication()).thenReturn(authentication);
        when(authentication.getName()).thenReturn(testUserUUID);
        when(walletTransactionRepository.findAllByWallet_User_UserUUIDOrderByCreatedAtDesc(
                        eq(testUserUUID), any(Pageable.class)))
                .thenReturn(transactionPage);

        // When
        PageResponse<List<WalletTransactionResponse>> result =
                walletTransactionService.getWalletTransactionHistory(pageNo, pageSize);

        // Then
        assertNotNull(result);
        assertEquals(3, result.getItems().size());
        assertEquals(WalletTransactionType.DEPOSIT, result.getItems().get(0).getType());
        assertEquals(WalletTransactionType.WITHDRAW, result.getItems().get(1).getType());
        assertEquals(WalletTransactionType.REFUND, result.getItems().get(2).getType());
    }

    // ==================== GET WALLET TRANSACTION HISTORY BY ID TESTS ====================

    @Test
    @DisplayName("Happy Case: Get wallet transaction by ID successfully")
    void testGetWalletTransactionHistoryById_Success() {
        // Given
        Long transactionId = 1L;
        when(walletTransactionRepository.findByIdWithAllRelations(transactionId))
                .thenReturn(Optional.of(testTransaction));

        // When
        WalletTransactionResponse result = walletTransactionService.getWalletTransactionHistoryById(transactionId);

        // Then
        assertNotNull(result);
        assertEquals(testTransaction.getId(), result.getWalletTransactionId());
        assertEquals(testTransaction.getAmount(), result.getAmount());
        assertEquals(testTransaction.getDescription(), result.getDescription());
        assertEquals(testTransaction.getType(), result.getType());
        assertEquals(testPayment.getOrderCode(), result.getOrderCode());
        assertEquals(testStatus.getStatusName(), result.getStatus());
        assertNotNull(result.getCreatedAt());

        verify(walletTransactionRepository, times(1)).findByIdWithAllRelations(transactionId);
    }

    @Test
    @DisplayName("Bad Case: Get wallet transaction by ID when transaction not found")
    void testGetWalletTransactionHistoryById_NotFound() {
        // Given
        Long transactionId = 999L;
        when(walletTransactionRepository.findByIdWithAllRelations(transactionId))
                .thenReturn(Optional.empty());

        // When & Then
        ApplicationException exception = assertThrows(
                ApplicationException.class,
                () -> walletTransactionService.getWalletTransactionHistoryById(transactionId));

        assertEquals(
                ErrorConstant.WALLET_TRANSACTION_NOT_FOUND.getMessage(),
                exception.getErrorConstant().getMessage());
        verify(walletTransactionRepository, times(1)).findByIdWithAllRelations(transactionId);
    }

    @Test
    @DisplayName("Happy Case: Get wallet transaction by ID with null payment")
    void testGetWalletTransactionHistoryById_WithNullPayment() {
        // Given
        Long transactionId = 1L;
        testTransaction.setPayment(null);
        when(walletTransactionRepository.findByIdWithAllRelations(transactionId))
                .thenReturn(Optional.of(testTransaction));

        // When
        WalletTransactionResponse result = walletTransactionService.getWalletTransactionHistoryById(transactionId);

        // Then
        assertNotNull(result);
        assertNull(result.getOrderCode());
        verify(walletTransactionRepository, times(1)).findByIdWithAllRelations(transactionId);
    }

    @Test
    @DisplayName("Happy Case: Get wallet transaction by ID with null status")
    void testGetWalletTransactionHistoryById_WithNullStatus() {
        // Given
        Long transactionId = 1L;
        testTransaction.setStatus(null);
        when(walletTransactionRepository.findByIdWithAllRelations(transactionId))
                .thenReturn(Optional.of(testTransaction));

        // When
        WalletTransactionResponse result = walletTransactionService.getWalletTransactionHistoryById(transactionId);

        // Then
        assertNotNull(result);
        assertNull(result.getStatus());
        verify(walletTransactionRepository, times(1)).findByIdWithAllRelations(transactionId);
    }

    @Test
    @DisplayName("Happy Case: Get wallet transaction by ID with booking")
    void testGetWalletTransactionHistoryById_WithBooking() {
        // Given
        Long transactionId = 1L;
        Booking booking = new Booking();
        booking.setId(100L);
        testTransaction.setBooking(booking);

        when(walletTransactionRepository.findByIdWithAllRelations(transactionId))
                .thenReturn(Optional.of(testTransaction));

        // When
        WalletTransactionResponse result = walletTransactionService.getWalletTransactionHistoryById(transactionId);

        // Then
        assertNotNull(result);
        assertEquals(testTransaction.getId(), result.getWalletTransactionId());
        verify(walletTransactionRepository, times(1)).findByIdWithAllRelations(transactionId);
    }

    @Test
    @DisplayName("Bad Case: Get wallet transaction by ID with null ID")
    void testGetWalletTransactionHistoryById_NullId() {
        // Given
        when(walletTransactionRepository.findByIdWithAllRelations(null)).thenReturn(Optional.empty());

        // When & Then
        ApplicationException exception = assertThrows(
                ApplicationException.class, () -> walletTransactionService.getWalletTransactionHistoryById(null));

        assertEquals(
                ErrorConstant.WALLET_TRANSACTION_NOT_FOUND.getMessage(),
                exception.getErrorConstant().getMessage());
        verify(walletTransactionRepository, times(1)).findByIdWithAllRelations(null);
    }

    @Test
    @DisplayName("Happy Case: Get wallet transaction by ID with large amount")
    void testGetWalletTransactionHistoryById_LargeAmount() {
        // Given
        Long transactionId = 1L;
        testTransaction.setAmount(BigDecimal.valueOf(999999.99));
        when(walletTransactionRepository.findByIdWithAllRelations(transactionId))
                .thenReturn(Optional.of(testTransaction));

        // When
        WalletTransactionResponse result = walletTransactionService.getWalletTransactionHistoryById(transactionId);

        // Then
        assertNotNull(result);
        assertEquals(BigDecimal.valueOf(999999.99), result.getAmount());
        verify(walletTransactionRepository, times(1)).findByIdWithAllRelations(transactionId);
    }

    @Test
    @DisplayName("Happy Case: Get wallet transaction by ID with platform wallet")
    void testGetWalletTransactionHistoryById_WithPlatformWallet() {
        // Given
        Long transactionId = 1L;
        PlatformWallet platformWallet = new PlatformWallet();
        platformWallet.setId(1L);
        testTransaction.setPlatformWallet(platformWallet);

        when(walletTransactionRepository.findByIdWithAllRelations(transactionId))
                .thenReturn(Optional.of(testTransaction));

        // When
        WalletTransactionResponse result = walletTransactionService.getWalletTransactionHistoryById(transactionId);

        // Then
        assertNotNull(result);
        assertEquals(testTransaction.getId(), result.getWalletTransactionId());
        verify(walletTransactionRepository, times(1)).findByIdWithAllRelations(transactionId);
    }

    @Test
    @DisplayName("Happy Case: Get wallet transaction by ID with all transaction types")
    void testGetWalletTransactionHistoryById_AllTransactionTypes() {
        // Given
        Long transactionId = 1L;

        // Test DEPOSIT
        testTransaction.setType(WalletTransactionType.DEPOSIT);
        when(walletTransactionRepository.findByIdWithAllRelations(transactionId))
                .thenReturn(Optional.of(testTransaction));

        WalletTransactionResponse depositResult =
                walletTransactionService.getWalletTransactionHistoryById(transactionId);
        assertEquals(WalletTransactionType.DEPOSIT, depositResult.getType());

        // Test WITHDRAW
        testTransaction.setType(WalletTransactionType.WITHDRAW);
        WalletTransactionResponse withdrawResult =
                walletTransactionService.getWalletTransactionHistoryById(transactionId);
        assertEquals(WalletTransactionType.WITHDRAW, withdrawResult.getType());

        // Test REFUND
        testTransaction.setType(WalletTransactionType.REFUND);
        WalletTransactionResponse refundResult =
                walletTransactionService.getWalletTransactionHistoryById(transactionId);
        assertEquals(WalletTransactionType.REFUND, refundResult.getType());

        verify(walletTransactionRepository, times(3)).findByIdWithAllRelations(transactionId);
    }
}
