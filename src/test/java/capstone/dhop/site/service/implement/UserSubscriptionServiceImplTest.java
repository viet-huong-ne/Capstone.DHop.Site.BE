package capstone.dhop.site.service.implement;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

import capstone.dhop.site.constant.StatusConstant;
import capstone.dhop.site.dto.ResponseData;
import capstone.dhop.site.dto.request.payment.PaymentRequest;
import capstone.dhop.site.dto.response.user.UserSubscriptionResponse;
import capstone.dhop.site.exception.ApplicationException;
import capstone.dhop.site.exception.ErrorConstant;
import capstone.dhop.site.model.*;
import capstone.dhop.site.model.enums.StatusEnum;
import capstone.dhop.site.repository.PlatformWalletRepository;
import capstone.dhop.site.repository.UserSubscriptionRepository;
import capstone.dhop.site.repository.WalletRepository;
import capstone.dhop.site.repository.WalletTransactionRepository;
import capstone.dhop.site.service.interfaces.AuthService;
import capstone.dhop.site.service.interfaces.PaymentService;
import capstone.dhop.site.service.interfaces.StatusHelperService;
import capstone.dhop.site.service.interfaces.SubscriptionService;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@DisplayName("User Subscription Service Tests")
@ExtendWith(MockitoExtension.class)
class UserSubscriptionServiceImplTest {

    @Mock
    private StatusHelperService statusHelperService;

    @Mock
    private UserSubscriptionRepository userSubscriptionRepository;

    @Mock
    private SubscriptionService subscriptionService;

    @Mock
    private AuthService authService;

    @Mock
    private PaymentService paymentService;

    @Mock
    private WalletRepository walletRepository;

    @Mock
    private PlatformWalletRepository platformWalletRepository;

    @Mock
    private WalletTransactionRepository walletTransactionRepository;

    @InjectMocks
    private UserSubscriptionServiceImpl userSubscriptionService;

    private User testUser;
    private Subscription testSubscription;
    private Wallet testWallet;
    private PlatformWallet testPlatformWallet;
    private Status activeStatus;
    private Status inactiveStatus;
    private Status paidStatus;

    @BeforeEach
    void setUp() {
        // Setup statuses
        activeStatus = new Status();
        activeStatus.setId(1L);
        activeStatus.setStatusName(StatusEnum.USER_SUBSCRIPTION_ACTIVE.getName());

        inactiveStatus = new Status();
        inactiveStatus.setId(2L);
        inactiveStatus.setStatusName(StatusEnum.USER_SUBSCRIPTION_INACTIVE.getName());

        paidStatus = new Status();
        paidStatus.setId(3L);
        paidStatus.setStatusName(StatusEnum.TRANSACTION_PAID.getName());

        // Setup user
        testUser = new User();
        testUser.setId(1L);
        testUser.setUserUUID("test-uuid-123");
        testUser.setEmail("test@example.com");
        testUser.setUserSubscriptions(new HashSet<>());

        // Setup wallet
        testWallet = new Wallet();
        testWallet.setId(1L);
        testWallet.setUser(testUser);
        testWallet.setBalance(BigDecimal.valueOf(1000.00));
        testWallet.setTransactions(new HashSet<>());
        testUser.setWallet(testWallet);

        // Setup subscription status
        Status subscriptionActiveStatus = new Status();
        subscriptionActiveStatus.setId(10L);
        subscriptionActiveStatus.setStatusName(StatusEnum.SUBSCRIPTION_ACTIVE.getName());

        // Setup subscription
        testSubscription = Subscription.builder()
                .name("SUBSCRIPTION_VIP_CHOREOGRAPHER")
                .content("VIP Choreographer Package")
                .price(BigDecimal.valueOf(500.00))
                .duration(30)
                .status(subscriptionActiveStatus)
                .permissions(new HashSet<>())
                .build();
        testSubscription.setId(1L);

        // Setup platform wallet
        testPlatformWallet = new PlatformWallet();
        testPlatformWallet.setId(1L);
        testPlatformWallet.setBalance(BigDecimal.valueOf(10000.00));
    }

    private Status createSubscriptionActiveStatus() {
        Status status = new Status();
        status.setStatusName(StatusEnum.SUBSCRIPTION_ACTIVE.getName());
        return status;
    }

    @Test
    @DisplayName("Happy Case: User subscribe successfully")
    void testUserSubscribe_Success() {
        // Given
        when(statusHelperService.get(StatusEnum.USER_SUBSCRIPTION_ACTIVE)).thenReturn(activeStatus);
        when(userSubscriptionRepository.save(any(UserSubscription.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        // When
        userSubscriptionService.userSubscribe(testUser, testSubscription);

        // Then
        verify(statusHelperService, times(1)).get(StatusEnum.USER_SUBSCRIPTION_ACTIVE);
        verify(userSubscriptionRepository, times(1)).save(any(UserSubscription.class));
        assertEquals(1, testUser.getUserSubscriptions().size());
    }

    @Test
    @DisplayName("Happy Case: User subscribe with correct dates")
    void testUserSubscribe_CorrectDates() {
        // Given
        when(statusHelperService.get(StatusEnum.USER_SUBSCRIPTION_ACTIVE)).thenReturn(activeStatus);
        when(userSubscriptionRepository.save(any(UserSubscription.class))).thenAnswer(invocation -> {
            UserSubscription saved = invocation.getArgument(0);
            assertNotNull(saved.getFromDate());
            assertNotNull(saved.getToDate());
            assertTrue(saved.getToDate().isAfter(saved.getFromDate()));
            return saved;
        });

        // When
        userSubscriptionService.userSubscribe(testUser, testSubscription);

        // Then
        verify(userSubscriptionRepository, times(1)).save(any(UserSubscription.class));
    }

    @Test
    @DisplayName("Happy Case: Checkout with sufficient balance")
    void testCheckoutUrlForSubscription_SufficientBalance() {
        // Given
        Long subscriptionId = 1L;
        testWallet.setBalance(BigDecimal.valueOf(1000.00));

        when(authService.getCurrentUser()).thenReturn(testUser);
        when(subscriptionService.getSubscription(subscriptionId)).thenReturn(Optional.of(testSubscription));
        when(statusHelperService.get(StatusEnum.TRANSACTION_PAID)).thenReturn(paidStatus);
        when(statusHelperService.get(StatusEnum.USER_SUBSCRIPTION_ACTIVE)).thenReturn(activeStatus);
        when(platformWalletRepository.findPlatformWallet()).thenReturn(Optional.of(testPlatformWallet));
        when(userSubscriptionRepository.findByUserAndStatusName(any(), anyString()))
                .thenReturn(List.of());
        when(walletRepository.save(any(Wallet.class))).thenReturn(testWallet);
        when(userSubscriptionRepository.save(any(UserSubscription.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        // When
        ResponseData result = userSubscriptionService.checkoutUrlForSubscription(subscriptionId);

        // Then
        assertNotNull(result);
        assertEquals(200, result.getCode());
        assertEquals("Thành công, gói đăng ký đã được kích hoạt", result.getMessage());
        assertEquals(BigDecimal.valueOf(500.00), testWallet.getBalance());
        verify(walletRepository, times(1)).save(testWallet);
        verify(userSubscriptionRepository, times(1)).save(any(UserSubscription.class));
        verify(platformWalletRepository, times(1)).save(testPlatformWallet);
        verify(walletTransactionRepository, times(1)).save(any(WalletTransaction.class));
    }

    @Test
    @DisplayName("Happy Case: Checkout with insufficient balance returns payment URL")
    void testCheckoutUrlForSubscription_InsufficientBalance() {
        // Given
        Long subscriptionId = 1L;
        testWallet.setBalance(BigDecimal.valueOf(200.00));
        String checkoutUrl = "https://payment.url/checkout";
        ResponseData paymentResponse = ResponseData.builder()
                .code(200)
                .message("Payment URL created")
                .result(checkoutUrl)
                .build();

        when(authService.getCurrentUser()).thenReturn(testUser);
        when(subscriptionService.getSubscription(subscriptionId)).thenReturn(Optional.of(testSubscription));
        when(paymentService.createCheckoutUrl(any(PaymentRequest.class))).thenReturn(paymentResponse);

        // When
        ResponseData result = userSubscriptionService.checkoutUrlForSubscription(subscriptionId);

        // Then
        assertNotNull(result);
        assertEquals(402, result.getCode());
        assertEquals("Số dư không đủ, vui lòng thanh toán số tiền còn lại", result.getMessage());
        assertEquals(paymentResponse, result.getResult());
        verify(paymentService, times(1)).createCheckoutUrl(any(PaymentRequest.class));
        verify(walletRepository, never()).save(any(Wallet.class));
    }

    @Test
    @DisplayName("Bad Case: Checkout with non-existent subscription")
    void testCheckoutUrlForSubscription_SubscriptionNotFound() {
        // Given
        Long subscriptionId = 999L;
        when(authService.getCurrentUser()).thenReturn(testUser);
        when(subscriptionService.getSubscription(subscriptionId)).thenReturn(Optional.empty());

        // When & Then
        ApplicationException exception = assertThrows(
                ApplicationException.class, () -> userSubscriptionService.checkoutUrlForSubscription(subscriptionId));

        assertEquals(ErrorConstant.SUBSCRIPTION_NOT_FOUND, exception.getErrorConstant());
        verify(walletRepository, never()).save(any(Wallet.class));
    }

    @Test
    @DisplayName("Bad Case: Checkout when platform wallet not found")
    void testCheckoutUrlForSubscription_PlatformWalletNotFound() {
        // Given
        Long subscriptionId = 1L;
        testWallet.setBalance(BigDecimal.valueOf(1000.00));

        when(authService.getCurrentUser()).thenReturn(testUser);
        when(subscriptionService.getSubscription(subscriptionId)).thenReturn(Optional.of(testSubscription));
        when(statusHelperService.get(StatusEnum.TRANSACTION_PAID)).thenReturn(paidStatus);
        when(userSubscriptionRepository.findByUserAndStatusName(any(), anyString()))
                .thenReturn(List.of());
        when(platformWalletRepository.findPlatformWallet()).thenReturn(Optional.empty());

        // When & Then
        ApplicationException exception = assertThrows(
                ApplicationException.class, () -> userSubscriptionService.checkoutUrlForSubscription(subscriptionId));

        assertEquals(ErrorConstant.PLATFORM_WALLET_NOT_FOUND, exception.getErrorConstant());
    }

    @Test
    @DisplayName("Happy Case: Checkout cancels existing BASE subscription when buying VIP")
    void testCheckoutUrlForSubscription_CancelsBaseWhenBuyingVip() {
        // Given
        Long subscriptionId = 1L;
        testWallet.setBalance(BigDecimal.valueOf(1000.00));

        Subscription baseSubscription = Subscription.builder()
                .name(StatusConstant.Subscription.BASE)
                .price(BigDecimal.valueOf(100.00))
                .duration(30)
                .status(createSubscriptionActiveStatus())
                .build();
        baseSubscription.setId(2L);

        UserSubscription existingBaseSub = UserSubscription.builder()
                .user(testUser)
                .subscription(baseSubscription)
                .status(activeStatus)
                .fromDate(Instant.now().minusSeconds(86400))
                .toDate(Instant.now().plusSeconds(86400))
                .build();

        when(authService.getCurrentUser()).thenReturn(testUser);
        when(subscriptionService.getSubscription(subscriptionId)).thenReturn(Optional.of(testSubscription));
        when(statusHelperService.get(StatusEnum.TRANSACTION_PAID)).thenReturn(paidStatus);
        when(statusHelperService.get(StatusEnum.USER_SUBSCRIPTION_ACTIVE)).thenReturn(activeStatus);
        when(statusHelperService.get(StatusEnum.USER_SUBSCRIPTION_INACTIVE)).thenReturn(inactiveStatus);
        when(platformWalletRepository.findPlatformWallet()).thenReturn(Optional.of(testPlatformWallet));
        when(userSubscriptionRepository.findByUserAndStatusName(any(), anyString()))
                .thenReturn(List.of(existingBaseSub));
        when(walletRepository.save(any(Wallet.class))).thenReturn(testWallet);
        when(userSubscriptionRepository.save(any(UserSubscription.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        // When
        ResponseData result = userSubscriptionService.checkoutUrlForSubscription(subscriptionId);

        // Then
        assertNotNull(result);
        assertEquals(200, result.getCode());
        verify(userSubscriptionRepository, times(2)).save(any(UserSubscription.class)); // One cancel, one new
        assertEquals(inactiveStatus, existingBaseSub.getStatus());
    }

    @Test
    @DisplayName("Happy Case: Checkout replaces old VIP with new VIP")
    void testCheckoutUrlForSubscription_ReplacesOldVipWithNewVip() {
        // Given
        Long subscriptionId = 1L;
        testWallet.setBalance(BigDecimal.valueOf(1000.00));

        Subscription oldVipSubscription = Subscription.builder()
                .name("SUBSCRIPTION_VIP_DANCER")
                .price(BigDecimal.valueOf(400.00))
                .duration(30)
                .status(createSubscriptionActiveStatus())
                .build();
        oldVipSubscription.setId(3L);

        UserSubscription existingVipSub = UserSubscription.builder()
                .user(testUser)
                .subscription(oldVipSubscription)
                .status(activeStatus)
                .fromDate(Instant.now().minusSeconds(86400))
                .toDate(Instant.now().plusSeconds(86400))
                .build();

        when(authService.getCurrentUser()).thenReturn(testUser);
        when(subscriptionService.getSubscription(subscriptionId)).thenReturn(Optional.of(testSubscription));
        when(statusHelperService.get(StatusEnum.TRANSACTION_PAID)).thenReturn(paidStatus);
        when(statusHelperService.get(StatusEnum.USER_SUBSCRIPTION_ACTIVE)).thenReturn(activeStatus);
        when(statusHelperService.get(StatusEnum.USER_SUBSCRIPTION_INACTIVE)).thenReturn(inactiveStatus);
        when(platformWalletRepository.findPlatformWallet()).thenReturn(Optional.of(testPlatformWallet));
        when(userSubscriptionRepository.findByUserAndStatusName(any(), anyString()))
                .thenReturn(List.of(existingVipSub));
        when(walletRepository.save(any(Wallet.class))).thenReturn(testWallet);
        when(userSubscriptionRepository.save(any(UserSubscription.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        // When
        ResponseData result = userSubscriptionService.checkoutUrlForSubscription(subscriptionId);

        // Then
        assertNotNull(result);
        assertEquals(200, result.getCode());
        verify(userSubscriptionRepository, times(2)).save(any(UserSubscription.class));
        assertEquals(inactiveStatus, existingVipSub.getStatus());
    }

    @Test
    @DisplayName("Happy Case: Checkout replaces old BOOST with new BOOST")
    void testCheckoutUrlForSubscription_ReplacesOldBoostWithNewBoost() {
        // Given
        Long subscriptionId = 1L;
        testWallet.setBalance(BigDecimal.valueOf(1000.00));

        Subscription newBoostSubscription = Subscription.builder()
                .name("SUBSCRIPTION_BOOST_PREMIUM")
                .price(BigDecimal.valueOf(300.00))
                .duration(30)
                .status(createSubscriptionActiveStatus())
                .build();
        newBoostSubscription.setId(1L);

        Subscription oldBoostSubscription = Subscription.builder()
                .name("SUBSCRIPTION_BOOST_BASIC")
                .price(BigDecimal.valueOf(200.00))
                .duration(30)
                .status(createSubscriptionActiveStatus())
                .build();
        oldBoostSubscription.setId(4L);

        UserSubscription existingBoostSub = UserSubscription.builder()
                .user(testUser)
                .subscription(oldBoostSubscription)
                .status(activeStatus)
                .fromDate(Instant.now().minusSeconds(86400))
                .toDate(Instant.now().plusSeconds(86400))
                .build();

        when(authService.getCurrentUser()).thenReturn(testUser);
        when(subscriptionService.getSubscription(subscriptionId)).thenReturn(Optional.of(newBoostSubscription));
        when(statusHelperService.get(StatusEnum.TRANSACTION_PAID)).thenReturn(paidStatus);
        when(statusHelperService.get(StatusEnum.USER_SUBSCRIPTION_ACTIVE)).thenReturn(activeStatus);
        when(statusHelperService.get(StatusEnum.USER_SUBSCRIPTION_INACTIVE)).thenReturn(inactiveStatus);
        when(platformWalletRepository.findPlatformWallet()).thenReturn(Optional.of(testPlatformWallet));
        when(userSubscriptionRepository.findByUserAndStatusName(any(), anyString()))
                .thenReturn(List.of(existingBoostSub));
        when(walletRepository.save(any(Wallet.class))).thenReturn(testWallet);
        when(userSubscriptionRepository.save(any(UserSubscription.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        // When
        ResponseData result = userSubscriptionService.checkoutUrlForSubscription(subscriptionId);

        // Then
        assertNotNull(result);
        assertEquals(200, result.getCode());
        verify(userSubscriptionRepository, times(2)).save(any(UserSubscription.class));
        assertEquals(inactiveStatus, existingBoostSub.getStatus());
    }

    @Test
    @DisplayName("Happy Case: Checkout with exact balance")
    void testCheckoutUrlForSubscription_ExactBalance() {
        // Given
        Long subscriptionId = 1L;
        testWallet.setBalance(BigDecimal.valueOf(500.00)); // Exact price

        when(authService.getCurrentUser()).thenReturn(testUser);
        when(subscriptionService.getSubscription(subscriptionId)).thenReturn(Optional.of(testSubscription));
        when(statusHelperService.get(StatusEnum.TRANSACTION_PAID)).thenReturn(paidStatus);
        when(statusHelperService.get(StatusEnum.USER_SUBSCRIPTION_ACTIVE)).thenReturn(activeStatus);
        when(platformWalletRepository.findPlatformWallet()).thenReturn(Optional.of(testPlatformWallet));
        when(userSubscriptionRepository.findByUserAndStatusName(any(), anyString()))
                .thenReturn(List.of());
        when(walletRepository.save(any(Wallet.class))).thenReturn(testWallet);
        when(userSubscriptionRepository.save(any(UserSubscription.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        // When
        ResponseData result = userSubscriptionService.checkoutUrlForSubscription(subscriptionId);

        // Then
        assertNotNull(result);
        assertEquals(200, result.getCode());
        assertEquals(0, BigDecimal.ZERO.compareTo(testWallet.getBalance()));
    }

    @Test
    @DisplayName("Happy Case: Platform wallet balance increases correctly")
    void testCheckoutUrlForSubscription_PlatformWalletIncreases() {
        // Given
        Long subscriptionId = 1L;
        testWallet.setBalance(BigDecimal.valueOf(1000.00));
        BigDecimal initialPlatformBalance = testPlatformWallet.getBalance();

        when(authService.getCurrentUser()).thenReturn(testUser);
        when(subscriptionService.getSubscription(subscriptionId)).thenReturn(Optional.of(testSubscription));
        when(statusHelperService.get(StatusEnum.TRANSACTION_PAID)).thenReturn(paidStatus);
        when(statusHelperService.get(StatusEnum.USER_SUBSCRIPTION_ACTIVE)).thenReturn(activeStatus);
        when(platformWalletRepository.findPlatformWallet()).thenReturn(Optional.of(testPlatformWallet));
        when(userSubscriptionRepository.findByUserAndStatusName(any(), anyString()))
                .thenReturn(List.of());
        when(walletRepository.save(any(Wallet.class))).thenReturn(testWallet);
        when(platformWalletRepository.save(any(PlatformWallet.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));
        when(userSubscriptionRepository.save(any(UserSubscription.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        // When
        userSubscriptionService.checkoutUrlForSubscription(subscriptionId);

        // Then
        assertEquals(initialPlatformBalance.add(testSubscription.getPrice()), testPlatformWallet.getBalance());
        verify(platformWalletRepository, times(1)).save(testPlatformWallet);
    }

    // ==================== GET CURRENT USER SUBSCRIPTION TESTS ====================

    @Test
    @DisplayName("Happy Case: Get current user subscriptions")
    void testGetCurrentUserSubscription_Success() {
        // Given
        UserSubscription userSub = UserSubscription.builder()
                .user(testUser)
                .subscription(testSubscription)
                .status(activeStatus)
                .fromDate(Instant.now())
                .toDate(Instant.now().plusSeconds(86400 * 30))
                .build();

        when(authService.getCurrentUser()).thenReturn(testUser);
        when(userSubscriptionRepository.getByUserId(testUser.getId())).thenReturn(Set.of(userSub));

        // When
        Set<UserSubscriptionResponse> result = userSubscriptionService.getCurrentUserSubscription();

        // Then
        assertNotNull(result);
        assertEquals(1, result.size());
        verify(authService, times(1)).getCurrentUser();
        verify(userSubscriptionRepository, times(1)).getByUserId(testUser.getId());
    }

    @Test
    @DisplayName("Happy Case: Get current user subscriptions when empty")
    void testGetCurrentUserSubscription_Empty() {
        // Given
        when(authService.getCurrentUser()).thenReturn(testUser);
        when(userSubscriptionRepository.getByUserId(testUser.getId())).thenReturn(Set.of());

        // When
        Set<UserSubscriptionResponse> result = userSubscriptionService.getCurrentUserSubscription();

        // Then
        assertNotNull(result);
        assertEquals(0, result.size());
        verify(userSubscriptionRepository, times(1)).getByUserId(testUser.getId());
    }

    @Test
    @DisplayName("Happy Case: Get current user subscriptions with multiple subscriptions")
    void testGetCurrentUserSubscription_Multiple() {
        // Given
        UserSubscription userSub1 = UserSubscription.builder()
                .user(testUser)
                .subscription(testSubscription)
                .status(activeStatus)
                .fromDate(Instant.now())
                .toDate(Instant.now().plusSeconds(86400 * 30))
                .build();

        Subscription boostSubscription = Subscription.builder()
                .name("SUBSCRIPTION_BOOST")
                .price(BigDecimal.valueOf(200.00))
                .duration(15)
                .status(createSubscriptionActiveStatus())
                .build();

        UserSubscription userSub2 = UserSubscription.builder()
                .user(testUser)
                .subscription(boostSubscription)
                .status(activeStatus)
                .fromDate(Instant.now())
                .toDate(Instant.now().plusSeconds(86400 * 15))
                .build();

        when(authService.getCurrentUser()).thenReturn(testUser);
        when(userSubscriptionRepository.getByUserId(testUser.getId())).thenReturn(Set.of(userSub1, userSub2));

        // When
        Set<UserSubscriptionResponse> result = userSubscriptionService.getCurrentUserSubscription();

        // Then
        assertNotNull(result);
        assertEquals(2, result.size());
    }

    // ==================== REQUIRE PERMISSION TESTS ====================

    @Test
    @DisplayName("Happy Case: Require permission when user has permission")
    void testRequirePermission_UserHasPermission() {
        // Given
        String requiredPermission = "PREMIUM_FEATURE";
        Set<String> userPermissions = Set.of("PREMIUM_FEATURE", "BOOST_FEATURE");
        testUser.setUserSubscriptions(new HashSet<>()); // Mock subscriptions with permissions

        when(authService.getCurrentUser()).thenReturn(testUser);

        // Mock the getCurrentUserSubscriptionsPermissions method
        User mockUser = mock(User.class);
        when(authService.getCurrentUser()).thenReturn(mockUser);
        when(mockUser.getCurrentUserSubscriptionsPermissions()).thenReturn(userPermissions);

        // When & Then - Should not throw exception
        assertDoesNotThrow(() -> userSubscriptionService.requirePermission(requiredPermission));
    }

    @Test
    @DisplayName("Bad Case: Require permission when user does not have permission")
    void testRequirePermission_UserDoesNotHavePermission() {
        // Given
        String requiredPermission = "PREMIUM_FEATURE";
        Set<String> userPermissions = Set.of("BASIC_FEATURE");

        User mockUser = mock(User.class);
        when(authService.getCurrentUser()).thenReturn(mockUser);
        when(mockUser.getCurrentUserSubscriptionsPermissions()).thenReturn(userPermissions);

        // When & Then
        ApplicationException exception = assertThrows(
                ApplicationException.class, () -> userSubscriptionService.requirePermission(requiredPermission));

        assertEquals(ErrorConstant.PERMISSION_DENIED, exception.getErrorConstant());
    }

    @Test
    @DisplayName("Bad Case: Require permission when user has no permissions")
    void testRequirePermission_NoPermissions() {
        // Given
        String requiredPermission = "PREMIUM_FEATURE";
        Set<String> userPermissions = Set.of();

        User mockUser = mock(User.class);
        when(authService.getCurrentUser()).thenReturn(mockUser);
        when(mockUser.getCurrentUserSubscriptionsPermissions()).thenReturn(userPermissions);

        // When & Then
        ApplicationException exception = assertThrows(
                ApplicationException.class, () -> userSubscriptionService.requirePermission(requiredPermission));

        assertEquals(ErrorConstant.PERMISSION_DENIED, exception.getErrorConstant());
    }

    @Test
    @DisplayName("Happy Case: Require permission with exact match")
    void testRequirePermission_ExactMatch() {
        // Given
        String requiredPermission = "EXACT_PERMISSION";
        Set<String> userPermissions = Set.of("EXACT_PERMISSION");

        User mockUser = mock(User.class);
        when(authService.getCurrentUser()).thenReturn(mockUser);
        when(mockUser.getCurrentUserSubscriptionsPermissions()).thenReturn(userPermissions);

        // When & Then
        assertDoesNotThrow(() -> userSubscriptionService.requirePermission(requiredPermission));
    }

    // ==================== EDGE CASE TESTS ====================

    @Test
    @DisplayName("Edge Case: Checkout with null platform wallet balance")
    void testCheckoutUrlForSubscription_NullPlatformWalletBalance() {
        // Given
        Long subscriptionId = 1L;
        testWallet.setBalance(BigDecimal.valueOf(1000.00));
        testPlatformWallet.setBalance(null);

        when(authService.getCurrentUser()).thenReturn(testUser);
        when(subscriptionService.getSubscription(subscriptionId)).thenReturn(Optional.of(testSubscription));
        when(statusHelperService.get(StatusEnum.TRANSACTION_PAID)).thenReturn(paidStatus);
        when(statusHelperService.get(StatusEnum.USER_SUBSCRIPTION_ACTIVE)).thenReturn(activeStatus);
        when(platformWalletRepository.findPlatformWallet()).thenReturn(Optional.of(testPlatformWallet));
        when(userSubscriptionRepository.findByUserAndStatusName(any(), anyString()))
                .thenReturn(List.of());
        when(walletRepository.save(any(Wallet.class))).thenReturn(testWallet);
        when(platformWalletRepository.save(any(PlatformWallet.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));
        when(userSubscriptionRepository.save(any(UserSubscription.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        // When
        ResponseData result = userSubscriptionService.checkoutUrlForSubscription(subscriptionId);

        // Then
        assertNotNull(result);
        assertEquals(200, result.getCode());
        assertEquals(testSubscription.getPrice(), testPlatformWallet.getBalance());
    }

    @Test
    @DisplayName("Edge Case: User with null userSubscriptions set")
    void testCheckoutUrlForSubscription_NullUserSubscriptionsSet() {
        // Given
        Long subscriptionId = 1L;
        testWallet.setBalance(BigDecimal.valueOf(1000.00));
        testUser.setUserSubscriptions(null);

        when(authService.getCurrentUser()).thenReturn(testUser);
        when(subscriptionService.getSubscription(subscriptionId)).thenReturn(Optional.of(testSubscription));
        when(statusHelperService.get(StatusEnum.TRANSACTION_PAID)).thenReturn(paidStatus);
        when(statusHelperService.get(StatusEnum.USER_SUBSCRIPTION_ACTIVE)).thenReturn(activeStatus);
        when(platformWalletRepository.findPlatformWallet()).thenReturn(Optional.of(testPlatformWallet));
        when(userSubscriptionRepository.findByUserAndStatusName(any(), anyString()))
                .thenReturn(List.of());
        when(walletRepository.save(any(Wallet.class))).thenReturn(testWallet);
        when(userSubscriptionRepository.save(any(UserSubscription.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        // When
        ResponseData result = userSubscriptionService.checkoutUrlForSubscription(subscriptionId);

        // Then
        assertNotNull(result);
        assertEquals(200, result.getCode());
        assertNotNull(testUser.getUserSubscriptions());
        assertEquals(1, testUser.getUserSubscriptions().size());
    }

    @Test
    @DisplayName("Edge Case: Checkout with zero balance")
    void testCheckoutUrlForSubscription_ZeroBalance() {
        // Given
        Long subscriptionId = 1L;
        testWallet.setBalance(BigDecimal.ZERO);
        String checkoutUrl = "https://payment.url/checkout";
        ResponseData paymentResponse = ResponseData.builder()
                .code(200)
                .message("Payment URL created")
                .result(checkoutUrl)
                .build();

        when(authService.getCurrentUser()).thenReturn(testUser);
        when(subscriptionService.getSubscription(subscriptionId)).thenReturn(Optional.of(testSubscription));
        when(paymentService.createCheckoutUrl(any(PaymentRequest.class))).thenReturn(paymentResponse);

        // When
        ResponseData result = userSubscriptionService.checkoutUrlForSubscription(subscriptionId);

        // Then
        assertNotNull(result);
        assertEquals(402, result.getCode());
        assertEquals(paymentResponse, result.getResult());
    }
}

