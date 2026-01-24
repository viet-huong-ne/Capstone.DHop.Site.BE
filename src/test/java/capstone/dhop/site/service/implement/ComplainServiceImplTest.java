package capstone.dhop.site.service.implement;

import capstone.dhop.site.dto.PageResponse;
import capstone.dhop.site.dto.request.complain.*;
import capstone.dhop.site.dto.response.complain.*;
import capstone.dhop.site.exception.ApplicationException;
import capstone.dhop.site.exception.ErrorConstant;
import capstone.dhop.site.model.*;
import capstone.dhop.site.model.enums.ComplainType;
import capstone.dhop.site.model.enums.RoleEnum;
import capstone.dhop.site.model.enums.StatusEnum;
import capstone.dhop.site.model.enums.WalletTransactionType;
import capstone.dhop.site.repository.*;
import capstone.dhop.site.service.interfaces.AuthService;
import capstone.dhop.site.service.interfaces.PlatformFeeService;
import capstone.dhop.site.service.interfaces.StatusHelperService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.security.core.context.SecurityContextHolder;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.*;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.Mockito.*;

@DisplayName("Complain Service Unit Test")
@ExtendWith(MockitoExtension.class)
class ComplainServiceImplTest {

    @Mock
    private BookingRepository bookingRepository;
    @Mock
    private ComplainRepository complainRepository;
    @Mock
    private UserSubscriptionRepository userSubscriptionRepository;
    @Mock
    private WalletRepository walletRepository;
    @Mock
    private WalletTransactionRepository walletTransactionRepository;
    @Mock
    private PlatformWalletRepository platformWalletRepository;
    @Mock
    private PlatformFeeService platformFeeService;
    @Mock
    private StatusHelperService statusHelperService;
    @Mock
    private AuthService authService;
    @Mock
    private ObjectMapper objectMapper;
    @Mock
    private ApplicationEventPublisher applicationEventPublisher;

    @InjectMocks
    private ComplainServiceImpl complainService;

    private User testUser;
    private User providerUser;
    private Dancer testDancer;
    private Choreography testChoreography;
    private Booking testBooking;
    private Status bookingActiveStatus;
    private Status bookingComplainStatus;
    private Status complainNewStatus;
    private Status complainCancelledStatus;
    private Status complainDenyStatus;
    private Status complainReviewProgressStatus;
    private Status complainCompletedStatus;
    private Status transactionRefundedStatus;
    private Complain testComplain;
    private Wallet customerWallet;
    private Wallet providerWallet;
    private PlatformWallet platformWallet;
    private WalletTransaction holdingTransaction;
    private UserSubscription testUserSubscription;

    @BeforeEach
    void setup() {
        // Setup Users
        testUser = new User();
        setEntityId(testUser, 1L);
        testUser.setEmail("customer@example.com");
        testUser.setName("Test Customer");
        testUser.setUserUUID("customer-uuid");

        providerUser = new User();
        setEntityId(providerUser, 2L);
        providerUser.setEmail("provider@example.com");
        providerUser.setName("Test Provider");
        providerUser.setUserUUID("provider-uuid");

        // Setup Status
        bookingActiveStatus = new Status();
        setEntityId(bookingActiveStatus, 10L);
        bookingActiveStatus.setStatusName(StatusEnum.BOOKING_ACTIVATE.getName());
        bookingActiveStatus.setStatusType("BOOKING");

        bookingComplainStatus = new Status();
        setEntityId(bookingComplainStatus, 11L);
        bookingComplainStatus.setStatusName(StatusEnum.BOOKING_COMPLAIN.getName());
        bookingComplainStatus.setStatusType("BOOKING");

        complainNewStatus = new Status();
        setEntityId(complainNewStatus, 20L);
        complainNewStatus.setStatusName(StatusEnum.COMPLAIN_NEW.getName());
        complainNewStatus.setStatusType("COMPLAIN");

        complainCancelledStatus = new Status();
        setEntityId(complainCancelledStatus, 21L);
        complainCancelledStatus.setStatusName(StatusEnum.COMPLAIN_CANCELLED.getName());
        complainCancelledStatus.setStatusType("COMPLAIN");

        complainDenyStatus = new Status();
        setEntityId(complainDenyStatus, 22L);
        complainDenyStatus.setStatusName(StatusEnum.COMPLAIN_DENY.getName());
        complainDenyStatus.setStatusType("COMPLAIN");

        complainReviewProgressStatus = new Status();
        setEntityId(complainReviewProgressStatus, 23L);
        complainReviewProgressStatus.setStatusName(StatusEnum.COMPLAIN_REVIEW_PROGRESS.getName());
        complainReviewProgressStatus.setStatusType("COMPLAIN");

        complainCompletedStatus = new Status();
        setEntityId(complainCompletedStatus, 24L);
        complainCompletedStatus.setStatusName(StatusEnum.COMPLAIN_COMPLETED.getName());
        complainCompletedStatus.setStatusType("COMPLAIN");

        transactionRefundedStatus = new Status();
        setEntityId(transactionRefundedStatus, 30L);
        transactionRefundedStatus.setStatusName(StatusEnum.BOOKING_TRANSACTION_REFUNDED.getName());
        transactionRefundedStatus.setStatusType("WALLET_TRANSACTION");

        // Setup Dancer
        Status activeDancerStatus = new Status();
        setEntityId(activeDancerStatus, 40L);
        activeDancerStatus.setStatusName(StatusEnum.DANCER_ACTIVE.getName());

        testDancer = new Dancer();
        setEntityId(testDancer, 1L);
        testDancer.setUser(providerUser);
        testDancer.setPrice(BigDecimal.valueOf(100));
        testDancer.setStatus(activeDancerStatus);

        // Setup Choreography
        Status activeChoreographerStatus = new Status();
        setEntityId(activeChoreographerStatus, 41L);
        activeChoreographerStatus.setStatusName(StatusEnum.CHOREOGRAPHER_ACTIVE.getName());

        testChoreography = new Choreography();
        setEntityId(testChoreography, 1L);
        testChoreography.setUser(providerUser);
        testChoreography.setPrice(BigDecimal.valueOf(150));
        testChoreography.setStatus(activeChoreographerStatus);

        // Setup Wallets
        customerWallet = new Wallet();
        setEntityId(customerWallet, 1L);
        customerWallet.setBalance(BigDecimal.valueOf(1000));
        customerWallet.setUser(testUser);
        testUser.setWallet(customerWallet);

        providerWallet = new Wallet();
        setEntityId(providerWallet, 2L);
        providerWallet.setBalance(BigDecimal.valueOf(500));
        providerWallet.setUser(providerUser);
        providerUser.setWallet(providerWallet);

        platformWallet = new PlatformWallet();
        setEntityId(platformWallet, 1L);
        platformWallet.setBalance(BigDecimal.valueOf(5000));

        // Setup Holding Transaction
        holdingTransaction = new WalletTransaction();
        setEntityId(holdingTransaction, 1L);
        holdingTransaction.setWallet(customerWallet);
        holdingTransaction.setBooking(testBooking);
        holdingTransaction.setType(WalletTransactionType.HOLDING);
        holdingTransaction.setAmount(BigDecimal.valueOf(200));
        holdingTransaction.setStatus(bookingActiveStatus); // Not refunded yet

        // Setup Booking
        testBooking = new Booking();
        setEntityId(testBooking, 1L);
        testBooking.setCustomer(testUser);
        testBooking.setDancer(testDancer);
        testBooking.setStatus(bookingActiveStatus);
        testBooking.setPreviousStatus(bookingActiveStatus);
        testBooking.setIsPaid(true);
        testBooking.setPrice(BigDecimal.valueOf(200));
        testBooking.setCreatedAt(Instant.now().minusSeconds(3600)); // 1 hour ago
        testBooking.setStartTime(Instant.now().plusSeconds(7 * 24 * 60 * 60)); // 1 week from now

        // Add holding transaction to customer wallet
        customerWallet.setTransactions(new HashSet<>(Collections.singletonList(holdingTransaction)) {
        });
        holdingTransaction.setBooking(testBooking);

        // Setup Complain
        testComplain = new Complain();
        setEntityId(testComplain, 1L);
        testComplain.setContent("Test complaint content");
        testComplain.setComplainType(ComplainType.QUALITY_NO_SHOW);
        testComplain.setBooking(testBooking);
        testComplain.setFromUser(testUser);
        testComplain.setStatus(complainNewStatus);
        testComplain.setPreviousStatus(bookingActiveStatus);

        // Setup UserSubscription
        testUserSubscription = new UserSubscription();
        setEntityId(testUserSubscription, 1L);
        testUserSubscription.setUser(testUser);
    }

    // Helper method to set ID using reflection
    private void setEntityId(Object entity, Long id) {
        try {
            java.lang.reflect.Field idField = AbstractBaseModel.class.getDeclaredField("id");
            idField.setAccessible(true);
            idField.set(entity, id);
        } catch (Exception e) {
            // If reflection fails, continue without ID
        }
    }

    @AfterEach
    void tearDown() {
        SecurityContextHolder.clearContext();
    }

    // ============= createBookingComplains Tests =============

    @Test
    @DisplayName("createBookingComplains: Booking Not Found")
    void createBookingComplains_BookingNotFound() {
        // Arrange
        CreateBookingComplainRequest request = CreateBookingComplainRequest.builder()
                .bookingId(999L)
                .content("Test complaint")
                .complainType(ComplainType.QUALITY_NO_SHOW)
                .build();

        when(authService.getCurrentUser()).thenReturn(testUser);
        when(bookingRepository.findBookingById(999L)).thenReturn(Optional.empty());

        // Act & Assert
        assertThatThrownBy(() -> complainService.createBookingComplains(request))
                .isInstanceOf(ApplicationException.class)
                .hasMessageContaining(ErrorConstant.BOOKING_NOT_FOUND.getMessage());
    }

    @Test
    @DisplayName("createBookingComplains: Cannot Complain - Booking Inactive")
    void createBookingComplains_CannotComplain_BookingInactive() {
        // Arrange
        Status inactiveStatus = new Status();
        inactiveStatus.setStatusName(StatusEnum.BOOKING_INACTIVATE.getName());
        testBooking.setStatus(inactiveStatus);

        CreateBookingComplainRequest request = CreateBookingComplainRequest.builder()
                .bookingId(1L)
                .content("Test complaint")
                .complainType(ComplainType.QUALITY_NO_SHOW)
                .build();

        when(authService.getCurrentUser()).thenReturn(testUser);
        when(bookingRepository.findBookingById(1L)).thenReturn(Optional.of(testBooking));

        // Act & Assert
        assertThatThrownBy(() -> complainService.createBookingComplains(request))
                .isInstanceOf(ApplicationException.class)
                .hasMessageContaining(ErrorConstant.CAN_NOT_COMPLAIN.getMessage());
    }

    @Test
    @DisplayName("createBookingComplains: Access Denied")
    void createBookingComplains_AccessDenied() {
        // Arrange
        User unauthorizedUser = new User();
        setEntityId(unauthorizedUser, 999L);

        CreateBookingComplainRequest request = CreateBookingComplainRequest.builder()
                .bookingId(1L)
                .content("Test complaint")
                .complainType(ComplainType.QUALITY_NO_SHOW)
                .build();

        when(authService.getCurrentUser()).thenReturn(unauthorizedUser);
        when(bookingRepository.findBookingById(1L)).thenReturn(Optional.of(testBooking));

        // Act & Assert
        assertThatThrownBy(() -> complainService.createBookingComplains(request))
                .isInstanceOf(ApplicationException.class)
                .hasMessageContaining(ErrorConstant.ACCESS_DENIED_.getMessage());
    }

    @Test
    @DisplayName("createBookingComplains: Success - Customer Creates Complain")
    void createBookingComplains_Success_Customer() {
        // Arrange
        CreateBookingComplainRequest request = CreateBookingComplainRequest.builder()
                .bookingId(1L)
                .content("Test complaint")
                .complainType(ComplainType.QUALITY_NO_SHOW)
                .evidenceUrls(Arrays.asList("http://example.com/evidence1.jpg"))
                .build();

        when(authService.getCurrentUser()).thenReturn(testUser);
        when(bookingRepository.findBookingById(1L)).thenReturn(Optional.of(testBooking));
        // findByBooking_Id is only called when booking status is BOOKING_COMPLAIN, 
        // but in this test booking status is BOOKING_ACTIVATE, so it's not needed
        when(complainRepository.countByBooking_IdAndFromUser_IdAndStatus_StatusNameIn(any(), any(), anyList()))
                .thenReturn(0L);
        when(complainRepository.findFirstByBooking_IdAndFromUser_IdAndStatus_StatusNameIn(any(), any(), anyList()))
                .thenReturn(Optional.empty());
        when(statusHelperService.get(StatusEnum.COMPLAIN_NEW)).thenReturn(complainNewStatus);
        when(statusHelperService.get(StatusEnum.BOOKING_COMPLAIN)).thenReturn(bookingComplainStatus);
        when(complainRepository.save(any(Complain.class))).thenAnswer(invocation -> invocation.getArgument(0));
        when(bookingRepository.save(any(Booking.class))).thenAnswer(invocation -> invocation.getArgument(0));

        try {
            when(objectMapper.writeValueAsString(any())).thenReturn("[\"http://example.com/evidence1.jpg\"]");
        } catch (Exception e) {
            // Ignore
        }

        // Act
        CreateComplainResponse response = complainService.createBookingComplains(request);

        // Assert
        assertThat(response).isNotNull();
        assertThat(response.getBookingId()).isEqualTo(1L);
        assertThat(response.getContent()).isEqualTo("Test complaint");
        verify(complainRepository).save(any(Complain.class));
        verify(bookingRepository).save(any(Booking.class));
        verify(applicationEventPublisher).publishEvent(any());
    }

    @Test
    @DisplayName("createBookingComplains: Complain Limit Exceeded")
    void createBookingComplains_ComplainLimitExceeded() {
        // Arrange
        CreateBookingComplainRequest request = CreateBookingComplainRequest.builder()
                .bookingId(1L)
                .content("Test complaint")
                .complainType(ComplainType.QUALITY_NO_SHOW)
                .build();

        when(authService.getCurrentUser()).thenReturn(testUser);
        when(bookingRepository.findBookingById(1L)).thenReturn(Optional.of(testBooking));
        when(complainRepository.countByBooking_IdAndFromUser_IdAndStatus_StatusNameIn(any(), any(), anyList()))
                .thenReturn(2L); // Already 2 completed/denied complains

        // Act & Assert
        assertThatThrownBy(() -> complainService.createBookingComplains(request))
                .isInstanceOf(ApplicationException.class)
                .hasMessageContaining(ErrorConstant.COMPLAIN_LIMIT_EXCEEDED.getMessage());
    }

    // ============= createGeneralComplains Tests =============

    @Test
    @DisplayName("createGeneralComplains: Subscription Not Found")
    void createGeneralComplains_SubscriptionNotFound() {
        // Arrange
        CreateGeneralComplainRequest request = CreateGeneralComplainRequest.builder()
                .userSubscriptionId(999L)
                .content("Test complaint")
                .complainType(ComplainType.SYSTEM_ERROR)
                .build();

        when(authService.getCurrentUser()).thenReturn(testUser);
        when(userSubscriptionRepository.findById(999L)).thenReturn(Optional.empty());

        // Act & Assert
        assertThatThrownBy(() -> complainService.createGeneralComplains(request))
                .isInstanceOf(ApplicationException.class)
                .hasMessageContaining(ErrorConstant.SUBSCRIPTION_NOT_FOUND.getMessage());
    }

    @Test
    @DisplayName("createGeneralComplains: Success - General Complain")
    void createGeneralComplains_Success_General() {
        // Arrange
        CreateGeneralComplainRequest request = CreateGeneralComplainRequest.builder()
                .content("Test general complaint")
                .complainType(ComplainType.SYSTEM_ERROR)
                .build();

        when(authService.getCurrentUser()).thenReturn(testUser);
        when(complainRepository.findFirstGeneralComplainByUserAndStatusIn(any(), anyList()))
                .thenReturn(Optional.empty());
        when(statusHelperService.get(StatusEnum.COMPLAIN_NEW)).thenReturn(complainNewStatus);
        when(complainRepository.save(any(Complain.class))).thenAnswer(invocation -> invocation.getArgument(0));

        // Act
        CreateComplainResponse response = complainService.createGeneralComplains(request);

        // Assert
        assertThat(response).isNotNull();
        assertThat(response.getContent()).isEqualTo("Test general complaint");
        verify(complainRepository).save(any(Complain.class));
    }

    @Test
    @DisplayName("createGeneralComplains: Success - Subscription Complain")
    void createGeneralComplains_Success_Subscription() {
        // Arrange
        CreateGeneralComplainRequest request = CreateGeneralComplainRequest.builder()
                .userSubscriptionId(1L)
                .content("Test subscription complaint")
                .complainType(ComplainType.SUBSCRIPTION_NOT_ACTIVATED)
                .build();

        when(authService.getCurrentUser()).thenReturn(testUser);
        when(userSubscriptionRepository.findById(1L)).thenReturn(Optional.of(testUserSubscription));
        when(complainRepository.findFirstByUserSubscription_IdAndFromUser_IdAndStatus_StatusNameIn(any(), any(), anyList()))
                .thenReturn(Optional.empty());
        when(statusHelperService.get(StatusEnum.COMPLAIN_NEW)).thenReturn(complainNewStatus);
        when(complainRepository.save(any(Complain.class))).thenAnswer(invocation -> invocation.getArgument(0));

        // Act
        CreateComplainResponse response = complainService.createGeneralComplains(request);

        // Assert
        assertThat(response).isNotNull();
        assertThat(response.getUserSubscriptionId()).isEqualTo(1L);
        verify(complainRepository).save(any(Complain.class));
    }

    // ============= cancelBookingComplains Tests =============

    @Test
    @DisplayName("cancelBookingComplains: Complain Not Found")
    void cancelBookingComplains_ComplainNotFound() {
        // Arrange
        when(complainRepository.findById(999L)).thenReturn(Optional.empty());

        // Act & Assert
        assertThatThrownBy(() -> complainService.cancelBookingComplains(999L))
                .isInstanceOf(ApplicationException.class)
                .hasMessageContaining(ErrorConstant.COMPLAIN_NOT_FOUND.getMessage());
    }

    @Test
    @DisplayName("cancelBookingComplains: Access Denied")
    void cancelBookingComplains_AccessDenied() {
        // Arrange
        User unauthorizedUser = new User();
        setEntityId(unauthorizedUser, 999L);

        when(complainRepository.findById(1L)).thenReturn(Optional.of(testComplain));
        when(authService.getCurrentUser()).thenReturn(unauthorizedUser);

        // Act & Assert
        assertThatThrownBy(() -> complainService.cancelBookingComplains(1L))
                .isInstanceOf(ApplicationException.class)
                .hasMessageContaining(ErrorConstant.ACCESS_DENIED_.getMessage());
    }

    @Test
    @DisplayName("cancelBookingComplains: Cannot Cancel - Status Not New")
    void cancelBookingComplains_CannotCancel_StatusNotNew() {
        // Arrange
        testComplain.setStatus(complainDenyStatus);

        when(complainRepository.findById(1L)).thenReturn(Optional.of(testComplain));
        when(authService.getCurrentUser()).thenReturn(testUser);

        // Act & Assert
        assertThatThrownBy(() -> complainService.cancelBookingComplains(1L))
                .isInstanceOf(ApplicationException.class)
                .hasMessageContaining(ErrorConstant.COMPLAIN_CANNOT_BE_CANCELLED.getMessage());
    }

    @Test
    @DisplayName("cancelBookingComplains: Success")
    void cancelBookingComplains_Success() {
        // Arrange
        when(complainRepository.findById(1L)).thenReturn(Optional.of(testComplain));
        when(authService.getCurrentUser()).thenReturn(testUser);
        when(statusHelperService.get(StatusEnum.COMPLAIN_CANCELLED)).thenReturn(complainCancelledStatus);
        when(complainRepository.save(any(Complain.class))).thenAnswer(invocation -> invocation.getArgument(0));
        when(bookingRepository.save(any(Booking.class))).thenAnswer(invocation -> invocation.getArgument(0));

        // Act
        CancelComplainResponse response = complainService.cancelBookingComplains(1L);

        // Assert
        assertThat(response).isNotNull();
        assertThat(response.getId()).isEqualTo(1L);
        verify(complainRepository).save(any(Complain.class));
        verify(bookingRepository).save(any(Booking.class));
    }

    // ============= denyBookingComplains Tests =============

    @Test
    @DisplayName("denyBookingComplains: Complain Not Found")
    void denyBookingComplains_ComplainNotFound() {
        // Arrange
        DenyComplainRequest request = DenyComplainRequest.builder()
                .resolutionNote("Not valid")
                .build();

        when(complainRepository.findById(999L)).thenReturn(Optional.empty());

        // Act & Assert
        assertThatThrownBy(() -> complainService.denyBookingComplains(999L, request))
                .isInstanceOf(ApplicationException.class)
                .hasMessageContaining(ErrorConstant.COMPLAIN_NOT_FOUND.getMessage());
    }

    @Test
    @DisplayName("denyBookingComplains: Success")
    void denyBookingComplains_Success() {
        // Arrange
        DenyComplainRequest request = DenyComplainRequest.builder()
                .resolutionNote("Complaint denied")
                .build();

        when(complainRepository.findById(1L)).thenReturn(Optional.of(testComplain));
        when(authService.getCurrentUser()).thenReturn(testUser);
        when(statusHelperService.get(StatusEnum.COMPLAIN_DENY)).thenReturn(complainDenyStatus);
        when(complainRepository.save(any(Complain.class))).thenAnswer(invocation -> invocation.getArgument(0));
        when(bookingRepository.save(any(Booking.class))).thenAnswer(invocation -> invocation.getArgument(0));

        // Act
        DenyComplainResponse response = complainService.denyBookingComplains(1L, request);

        // Assert
        assertThat(response).isNotNull();
        assertThat(response.getId()).isEqualTo(1L);
        assertThat(response.getResolutionNote()).isEqualTo("Complaint denied");
        verify(complainRepository).save(any(Complain.class));
        verify(applicationEventPublisher).publishEvent(any());
    }

    // ============= approveBookingComplains Tests =============

    @Test
    @DisplayName("approveBookingComplains: Complain Not Found")
    void approveBookingComplains_ComplainNotFound() {
        // Arrange
        ApproveComplainRequest request = ApproveComplainRequest.builder()
                .resolutionNote("Approved")
                .build();

        when(complainRepository.findById(999L)).thenReturn(Optional.empty());

        // Act & Assert
        assertThatThrownBy(() -> complainService.approveBookingComplains(999L, request))
                .isInstanceOf(ApplicationException.class)
                .hasMessageContaining(ErrorConstant.COMPLAIN_NOT_FOUND.getMessage());
    }

    @Test
    @DisplayName("approveBookingComplains: Success")
    void approveBookingComplains_Success() {
        // Arrange
        ApproveComplainRequest request = ApproveComplainRequest.builder()
                .resolutionNote("Complaint approved")
                .build();

        testComplain.setStatus(complainNewStatus);
        testBooking.setStatus(bookingComplainStatus);

        when(complainRepository.findById(1L)).thenReturn(Optional.of(testComplain));
        when(authService.getCurrentUser()).thenReturn(testUser);
        when(statusHelperService.get(StatusEnum.BOOKING_COMPLAIN)).thenReturn(bookingComplainStatus);
        when(statusHelperService.get(StatusEnum.COMPLAIN_REVIEW_PROGRESS)).thenReturn(complainReviewProgressStatus);
        when(complainRepository.save(any(Complain.class))).thenAnswer(invocation -> invocation.getArgument(0));
        when(bookingRepository.save(any(Booking.class))).thenAnswer(invocation -> invocation.getArgument(0));

        // Act
        ApproveComplainResponse response = complainService.approveBookingComplains(1L, request);

        // Assert
        assertThat(response).isNotNull();
        assertThat(response.getId()).isEqualTo(1L);
        assertThat(response.getResolutionNote()).isEqualTo("Complaint approved");
        verify(complainRepository).save(any(Complain.class));
        verify(applicationEventPublisher).publishEvent(any());
    }

    // ============= completeBookingComplains Tests =============

    @Test
    @DisplayName("completeBookingComplains: Complain Not Found")
    void completeBookingComplains_ComplainNotFound() {
        // Arrange
        CompleteComplainRequest request = CompleteComplainRequest.builder()
                .platformRefundPercentage(10)
                .providerRefundPercentage(20)
                .customerRefundPercentage(70)
                .resolutionNote("Completed")
                .build();

        when(complainRepository.findById(999L)).thenReturn(Optional.empty());

        // Act & Assert
        assertThatThrownBy(() -> complainService.completeBookingComplains(999L, request))
                .isInstanceOf(ApplicationException.class)
                .hasMessageContaining(ErrorConstant.COMPLAIN_NOT_FOUND.getMessage());
    }

    @Test
    @DisplayName("completeBookingComplains: Invalid Refund Distribution")
    void completeBookingComplains_InvalidRefundDistribution() {
        // Arrange
        CompleteComplainRequest request = CompleteComplainRequest.builder()
                .platformRefundPercentage(10)
                .providerRefundPercentage(20)
                .customerRefundPercentage(60) // Total = 90, not 100
                .resolutionNote("Completed")
                .build();

        // Validation happens before any repository calls, so no stubbing needed

        // Act & Assert
        assertThatThrownBy(() -> complainService.completeBookingComplains(1L, request))
                .isInstanceOf(ApplicationException.class)
                .hasMessageContaining(ErrorConstant.INVALID_REFUND_DISTRIBUTION.getMessage());
    }

    @Test
    @DisplayName("completeBookingComplains: Booking Not Found")
    void completeBookingComplains_BookingNotFound() {
        // Arrange
        testComplain.setBooking(null);

        CompleteComplainRequest request = CompleteComplainRequest.builder()
                .platformRefundPercentage(10)
                .providerRefundPercentage(20)
                .customerRefundPercentage(70)
                .resolutionNote("Completed")
                .build();

        when(complainRepository.findById(1L)).thenReturn(Optional.of(testComplain));

        // Act & Assert
        assertThatThrownBy(() -> complainService.completeBookingComplains(1L, request))
                .isInstanceOf(ApplicationException.class)
                .hasMessageContaining(ErrorConstant.BOOKING_NOT_FOUND.getMessage());
    }

    @Test
    @DisplayName("completeBookingComplains: Cannot Refund Completed Booking")
    void completeBookingComplains_CannotRefundCompletedBooking() {
        // Arrange
        Status completedStatus = new Status();
        completedStatus.setStatusName(StatusEnum.BOOKING_COMPLETE.getName());
        testBooking.setStatus(completedStatus);

        CompleteComplainRequest request = CompleteComplainRequest.builder()
                .platformRefundPercentage(10)
                .providerRefundPercentage(20)
                .customerRefundPercentage(70)
                .resolutionNote("Completed")
                .build();

        when(complainRepository.findById(1L)).thenReturn(Optional.of(testComplain));
        when(authService.getCurrentUser()).thenReturn(testUser);

        // Act & Assert
        assertThatThrownBy(() -> complainService.completeBookingComplains(1L, request))
                .isInstanceOf(ApplicationException.class)
                .hasMessageContaining(ErrorConstant.CANNOT_REFUND_COMPLETED_BOOKING.getMessage());
    }

    @Test
    @DisplayName("completeBookingComplains: Holding Transaction Not Found")
    void completeBookingComplains_HoldingTransactionNotFound() {
        // Arrange
        customerWallet.setTransactions(new HashSet<>()); // Empty list instead of null

        CompleteComplainRequest request = CompleteComplainRequest.builder()
                .platformRefundPercentage(10)
                .providerRefundPercentage(20)
                .customerRefundPercentage(70)
                .resolutionNote("Completed")
                .build();

        when(complainRepository.findById(1L)).thenReturn(Optional.of(testComplain));
        when(authService.getCurrentUser()).thenReturn(testUser);

        // Act & Assert
        assertThatThrownBy(() -> complainService.completeBookingComplains(1L, request))
                .isInstanceOf(ApplicationException.class)
                .hasMessageContaining(ErrorConstant.HOLDING_TRANSACTION_NOT_FOUND.getMessage());
    }

    @Test
    @DisplayName("completeBookingComplains: Success")
    void completeBookingComplains_Success() {
        // Arrange
        Status finishWithComplainStatus = new Status();
        finishWithComplainStatus.setStatusName(StatusEnum.BOOKING_FINISH_WITH_COMPLAIN_REFUND.getName());

        CompleteComplainRequest request = CompleteComplainRequest.builder()
                .platformRefundPercentage(10)
                .providerRefundPercentage(20)
                .customerRefundPercentage(70)
                .resolutionNote("Completed")
                .build();

        when(complainRepository.findById(1L)).thenReturn(Optional.of(testComplain));
        when(authService.getCurrentUser()).thenReturn(testUser);
        when(platformFeeService.getPlatformWallet()).thenReturn(platformWallet);
        when(statusHelperService.get(StatusEnum.BOOKING_TRANSACTION_REFUNDED)).thenReturn(transactionRefundedStatus);
        when(statusHelperService.get(StatusEnum.COMPLAIN_COMPLETED)).thenReturn(complainCompletedStatus);
        when(statusHelperService.get(StatusEnum.BOOKING_FINISH_WITH_COMPLAIN_REFUND)).thenReturn(finishWithComplainStatus);
        when(walletRepository.save(any(Wallet.class))).thenAnswer(invocation -> invocation.getArgument(0));
        when(platformWalletRepository.save(any(PlatformWallet.class))).thenAnswer(invocation -> invocation.getArgument(0));
        when(walletTransactionRepository.save(any(WalletTransaction.class))).thenAnswer(invocation -> invocation.getArgument(0));
        when(complainRepository.save(any(Complain.class))).thenAnswer(invocation -> invocation.getArgument(0));
        when(bookingRepository.save(any(Booking.class))).thenAnswer(invocation -> invocation.getArgument(0));

        // Act
        CompleteComplainResponse response = complainService.completeBookingComplains(1L, request);

        // Assert
        assertThat(response).isNotNull();
        assertThat(response.getId()).isEqualTo(1L);
        assertThat(response.getPlatformRefundPercentage()).isEqualTo(10);
        assertThat(response.getProviderRefundPercentage()).isEqualTo(20);
        assertThat(response.getCustomerRefundPercentage()).isEqualTo(70);
        verify(walletRepository, atLeastOnce()).save(any(Wallet.class));
        verify(complainRepository).save(any(Complain.class));
        verify(applicationEventPublisher).publishEvent(any());
    }

    // ============= getAllBookingComplaintsFromUsers Tests =============

    @Test
    @DisplayName("getAllBookingComplaintsFromUsers: Success")
    void getAllBookingComplaintsFromUsers_Success() {
        // Arrange
        Pageable pageable = PageRequest.of(0, 20);
        Page<Complain> page = new PageImpl<>(Collections.singletonList(testComplain), pageable, 1);

        when(complainRepository.findAll(pageable)).thenReturn(page);

        // Act
        PageResponse<List<ListComplainsResponse>> response = complainService.getAllBookingComplaintsFromUsers(
                0, 20, null, null, null);

        // Assert
        assertThat(response).isNotNull();
        assertThat(response.getItems()).isNotNull();
        verify(complainRepository).findAll(pageable);
    }

    @Test
    @DisplayName("getAllBookingComplaintsFromUsers: Success with Filters")
    void getAllBookingComplaintsFromUsers_Success_WithFilters() {
        // Arrange
        Pageable pageable = PageRequest.of(0, 20);
        Page<Complain> page = new PageImpl<>(Collections.singletonList(testComplain), pageable, 1);

        when(complainRepository.findAllByStatus_StatusName(StatusEnum.COMPLAIN_NEW.getName(), pageable))
                .thenReturn(page);

        // Act
        PageResponse<List<ListComplainsResponse>> response = complainService.getAllBookingComplaintsFromUsers(
                0, 20, StatusEnum.COMPLAIN_NEW.getName(), 1L, "Test Customer");

        // Assert
        assertThat(response).isNotNull();
        assertThat(response.getItems()).isNotNull();
    }

    // ============= getAllBookingComplaintsForUser Tests =============

    @Test
    @DisplayName("getAllBookingComplaintsForUser: Success")
    void getAllBookingComplaintsForUser_Success() {
        // Arrange
        Pageable pageable = PageRequest.of(0, 20);
        Page<Complain> page = new PageImpl<>(Collections.singletonList(testComplain), pageable, 1);

        when(authService.getCurrentUser()).thenReturn(testUser);
        when(complainRepository.findAll(pageable)).thenReturn(page);

        // Act
        PageResponse<List<ListComplainsResponse>> response = complainService.getAllBookingComplaintsForUser(
                0, 20, null);

        // Assert
        assertThat(response).isNotNull();
        assertThat(response.getItems()).isNotNull();
    }

    // ============= getComplainByBookingId Tests =============

    @Test
    @DisplayName("getComplainByBookingId: Complain Not Found")
    void getComplainByBookingId_ComplainNotFound() {
        // Arrange
        when(complainRepository.findTopByBooking_IdOrderByCreatedAtDesc(999L))
                .thenReturn(Optional.empty());

        // Act & Assert
        assertThatThrownBy(() -> complainService.getComplainByBookingId(999L))
                .isInstanceOf(ApplicationException.class)
                .hasMessageContaining(ErrorConstant.COMPLAIN_NOT_FOUND.getMessage());
    }

    @Test
    @DisplayName("getComplainByBookingId: Access Denied")
    void getComplainByBookingId_AccessDenied() {
        // Arrange
        User unauthorizedUser = new User();
        setEntityId(unauthorizedUser, 999L);

        when(complainRepository.findTopByBooking_IdOrderByCreatedAtDesc(1L))
                .thenReturn(Optional.of(testComplain));
        when(authService.getCurrentUser()).thenReturn(unauthorizedUser);

        // Act & Assert
        assertThatThrownBy(() -> complainService.getComplainByBookingId(1L))
                .isInstanceOf(ApplicationException.class)
                .hasMessageContaining(ErrorConstant.ACCESS_DENIED_.getMessage());
    }

    @Test
    @DisplayName("getComplainByBookingId: Success")
    void getComplainByBookingId_Success() {
        // Arrange
        when(complainRepository.findTopByBooking_IdOrderByCreatedAtDesc(1L))
                .thenReturn(Optional.of(testComplain));
        when(authService.getCurrentUser()).thenReturn(testUser);

        // Act
        GetComplainByBookingResponse response = complainService.getComplainByBookingId(1L);

        // Assert
        assertThat(response).isNotNull();
        assertThat(response.getId()).isEqualTo(1L);
        assertThat(response.getBookingId()).isEqualTo(1L);
    }

    // ============= getComplainTypesByRole Tests =============

    @Test
    @DisplayName("getComplainTypesByRole: Success - USER Role")
    void getComplainTypesByRole_Success_User() {
        // Arrange
        // When explicit role is provided, resolveRoles returns EnumSet.of(explicitRole)
        // without calling authService.getCurrentUser(), so no stubbing needed

        // Act
        List<ComplainTypeResponse> response = complainService.getComplainTypesByRole(RoleEnum.USER);

        // Assert
        assertThat(response).isNotNull();
        assertThat(response).isNotEmpty();
    }

    @Test
    @DisplayName("getComplainTypesByRole: Success - DANCER Role")
    void getComplainTypesByRole_Success_Dancer() {
        // Act
        List<ComplainTypeResponse> response = complainService.getComplainTypesByRole(RoleEnum.DANCER);

        // Assert
        assertThat(response).isNotNull();
        assertThat(response).isNotEmpty();
    }

    @Test
    @DisplayName("getComplainTypesByRole: Success - Null Role")
    void getComplainTypesByRole_Success_NullRole() {
        // Arrange
        when(authService.getCurrentUser()).thenReturn(testUser);
        Set<Role> roles = new HashSet<>();
        Role userRole = new Role();
        userRole.setName(RoleEnum.USER);
        roles.add(userRole);
        testUser.setRoles(roles);

        // Act
        List<ComplainTypeResponse> response = complainService.getComplainTypesByRole(null);

        // Assert
        assertThat(response).isNotNull();
    }
}

