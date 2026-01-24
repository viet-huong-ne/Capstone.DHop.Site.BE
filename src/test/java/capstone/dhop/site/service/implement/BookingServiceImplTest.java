package capstone.dhop.site.service.implement;

import capstone.dhop.site.dto.request.booking.ActItemRequest;
import capstone.dhop.site.dto.request.booking.DancerBookingAcceptRequest;
import capstone.dhop.site.dto.request.booking.DancerBookingCreateRequest;
import capstone.dhop.site.dto.request.booking.DancerBookingPriceRequest;
import capstone.dhop.site.dto.response.booking.BookingResponse;
import capstone.dhop.site.dto.response.booking.DancerBookingResponse;
import capstone.dhop.site.dto.response.booking.DancerBookingScheduleResponse;
import capstone.dhop.site.dto.response.booking.TotalPriceResponse;
import capstone.dhop.site.exception.ApplicationException;
import capstone.dhop.site.exception.ErrorConstant;
import capstone.dhop.site.model.*;
import capstone.dhop.site.model.enums.StatusEnum;
import capstone.dhop.site.repository.*;
import capstone.dhop.site.service.interfaces.*;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.security.core.context.SecurityContextHolder;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@DisplayName("Booking Service Unit Test")
@ExtendWith(MockitoExtension.class)
class BookingServiceImplTest {

    @Mock
    private DancerRepository dancerRepository;
    @Mock
    private BookingRepository bookingRepository;
    @Mock
    private StatusHelperService statusHelperService;
    @Mock
    private AuthService authService;
    @Mock
    private ChoreographyRepository choreographyRepository;
    @Mock
    private AreaRepository areaRepository;
    @Mock
    private CrewDanceGroupRepository crewDanceGroupRepository;
    @Mock
    private ApplicationEventPublisher applicationEventPublisher;
    @Mock
    private WalletRepository walletRepository;
    @Mock
    private PlatformWalletRepository platformWalletRepository;
    @Mock
    private BookingLimitService bookingLimitService;
    @Mock
    private DanceTypeRepository danceTypeRepository;

    @Mock
    private UserUnavailableService userUnavailableService;

    @Mock
    private PlatformFeeService platformFeeService;

    @Mock
    private StatusRepository statusRepository;

    @Mock
    private BookingCrewAssignmentRepository bookingCrewAssignmentRepository;

    @InjectMocks
    private BookingServiceImpl bookingService;

    private User testUser;
    private Dancer testDancer;
    private Choreography testChoreography;
    private Status pendingStatus;
    private Status acceptedStatus;
    private Status cancelledStatus;
    private Area testArea;
    private Booking testBooking;

    @BeforeEach
    void setup() {
        // Setup common test data
        testUser = new User();
        setEntityId(testUser, 1L);
        testUser.setEmail("test@example.com");
        testUser.setName("Test User");

        Status activeDancerStatus = new Status();
        setEntityId(activeDancerStatus, 10L);
        activeDancerStatus.setStatusName(StatusEnum.DANCER_ACTIVE.getName());

        testDancer = new Dancer();
        setEntityId(testDancer, 2L);
        testDancer.setUser(testUser);
        testDancer.setPrice(BigDecimal.valueOf(100));
        testDancer.setStatus(activeDancerStatus);

        Status activeChoreographerStatus = new Status();
        setEntityId(activeChoreographerStatus, 11L);
        activeChoreographerStatus.setStatusName(StatusEnum.CHOREOGRAPHER_ACTIVE.getName());

        testChoreography = new Choreography();
        setEntityId(testChoreography, 3L);
        testChoreography.setUser(testUser);
        testChoreography.setPrice(BigDecimal.valueOf(150));
        testChoreography.setStatus(activeChoreographerStatus);

        pendingStatus = new Status();
        setEntityId(pendingStatus, 4L);
        pendingStatus.setStatusName(StatusEnum.BOOKING_PENDING.getName());

        acceptedStatus = new Status();
        setEntityId(acceptedStatus, 5L);
        acceptedStatus.setStatusName(StatusEnum.BOOKING_ACTIVATE.getName());

        cancelledStatus = new Status();
        setEntityId(cancelledStatus, 6L);
        cancelledStatus.setStatusName(StatusEnum.BOOKING_CANCELLED.getName());

        testArea = new Area();
        setEntityId(testArea, 7L);
        testArea.setCity("Test City");
        testArea.setWard("Test Ward");

        testBooking = new Booking();
        setEntityId(testBooking, 1L);
        testBooking.setCustomer(testUser);
        testBooking.setDancer(testDancer);
        testBooking.setStatus(pendingStatus);
        testBooking.setPreviousStatus(pendingStatus);
        testBooking.setArea(testArea);
        testBooking.setIsPaid(true);
        testBooking.setNumberOfTeamMember(2);
        testBooking.setStartTime(Instant.now().plusSeconds(7 * 24 * 60 * 60)); // 1 week from now
        testBooking.setEndTime(Instant.now().plusSeconds(7 * 24 * 60 * 60 + 3600)); // 1 hour later
        testBooking.setPrice(BigDecimal.valueOf(200));
        testBooking.setBookingNature("STANDARD");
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


    @Test
    @DisplayName("acceptDancerBooking: Booking Not Found")
    void acceptDancerBooking_BookingNotFound() {
        // Arrange
        DancerBookingAcceptRequest request = new DancerBookingAcceptRequest();
        request.setBookingId(999L);
        request.setCrewIds(Arrays.asList(1L, 2L));

        when(bookingRepository.findBookingById(999L)).thenReturn(Optional.empty());

        // Act & Assert
        assertThatThrownBy(() -> bookingService.acceptDancerBooking(request))
                .isInstanceOf(ApplicationException.class)
                .hasMessageContaining(ErrorConstant.BOOKING_NOT_FOUND.getMessage());
    }

    @Test
    @DisplayName("acceptDancerBooking: Not Dancer Booking")
    void acceptDancerBooking_NotDancerBooking() {
        // Arrange
        DancerBookingAcceptRequest request = new DancerBookingAcceptRequest();
        request.setBookingId(1L);
        request.setCrewIds(Arrays.asList(1L, 2L));

        Booking choreographyBooking = new Booking();
        choreographyBooking.setCustomer(testUser);
        choreographyBooking.setChoreography(testChoreography);
        choreographyBooking.setStatus(pendingStatus);

        when(bookingRepository.findBookingById(1L)).thenReturn(Optional.of(choreographyBooking));

        // Act & Assert
        assertThatThrownBy(() -> bookingService.acceptDancerBooking(request))
                .isInstanceOf(ApplicationException.class)
                .hasMessageContaining(ErrorConstant.BOOKING_NOT_DANCER_BOOKING.getMessage());
    }

    @Test
    @DisplayName("acceptDancerBooking: Invalid Status")
    void acceptDancerBooking_InvalidStatus() {
        // Arrange
        DancerBookingAcceptRequest request = new DancerBookingAcceptRequest();
        request.setBookingId(1L);
        request.setCrewIds(Arrays.asList(1L, 2L));

        testBooking.setStatus(acceptedStatus);

        when(bookingRepository.findBookingById(1L)).thenReturn(Optional.of(testBooking));

        // Act & Assert
        assertThatThrownBy(() -> bookingService.acceptDancerBooking(request))
                .isInstanceOf(ApplicationException.class)
                .hasMessageContaining(ErrorConstant.BOOKING_STATUS_INVALID.getMessage());
    }

    @Test
    @DisplayName("acceptDancerBooking: Booking Not Paid")
    void acceptDancerBooking_BookingNotPaid() {
        // Arrange
        DancerBookingAcceptRequest request = new DancerBookingAcceptRequest();
        request.setBookingId(1L);
        request.setCrewIds(Arrays.asList(1L, 2L));

        testBooking.setIsPaid(false);

        when(bookingRepository.findBookingById(1L)).thenReturn(Optional.of(testBooking));

        // Act & Assert
        assertThatThrownBy(() -> bookingService.acceptDancerBooking(request))
                .isInstanceOf(ApplicationException.class)
                .hasMessageContaining(ErrorConstant.BOOKING_NOT_PAID.getMessage());
    }

    @Test
    @DisplayName("acceptDancerBooking: Access Denied")
    void acceptDancerBooking_AccessDenied() {
        // Arrange
        DancerBookingAcceptRequest request = new DancerBookingAcceptRequest();
        request.setBookingId(1L);
        request.setCrewIds(Arrays.asList(1L, 2L));

        User anotherUser = new User();
        anotherUser.setId(2L);
        anotherUser.setEmail("another@example.com");

        when(bookingRepository.findBookingById(1L)).thenReturn(Optional.of(testBooking));
        when(authService.getCurrentUser()).thenReturn(anotherUser);

        // Act & Assert
        assertThatThrownBy(() -> bookingService.acceptDancerBooking(request))
                .isInstanceOf(ApplicationException.class)
                .hasMessageContaining(ErrorConstant.ACCESS_DENIED_.getMessage());
    }

    @Test
    @DisplayName("acceptDancerBooking: Booking Limit Exceeded")
    void acceptDancerBooking_BookingLimitExceeded() {
        // Arrange
        DancerBookingAcceptRequest request = new DancerBookingAcceptRequest();
        request.setBookingId(1L);
        request.setCrewIds(Arrays.asList(1L, 2L));

        when(bookingRepository.findBookingById(1L)).thenReturn(Optional.of(testBooking));
        when(authService.getCurrentUser()).thenReturn(testUser);
        when(bookingLimitService.canAcceptNewBooking(testUser)).thenReturn(false);

        // Act & Assert
        assertThatThrownBy(() -> bookingService.acceptDancerBooking(request))
                .isInstanceOf(ApplicationException.class)
                .hasMessageContaining(ErrorConstant.BOOKING_LIMIT_EXCEEDED.getMessage());
    }

    @Test
    @DisplayName("updateStatus: Booking Not Found")
    void updateStatus_BookingNotFound() {
        // Arrange
        Long bookingId = 999L;
        String statusName = StatusEnum.BOOKING_ACTIVATE.getName();

        when(bookingRepository.findBookingById(bookingId)).thenReturn(Optional.empty());

        // Act & Assert
        assertThatThrownBy(() -> bookingService.updateStatus(bookingId, statusName))
                .isInstanceOf(ApplicationException.class)
                .hasMessageContaining(ErrorConstant.BOOKING_NOT_FOUND.getMessage());
    }

    // ============= getBookingById Tests =============

    @Test
    @DisplayName("getBookingById: Success")
    void getBookingById_Success() {
        // Arrange
        when(bookingRepository.findBookingById(1L)).thenReturn(Optional.of(testBooking));

        // Act
        Booking result = bookingService.getBookingById(1L);

        // Assert
        assertThat(result).isNotNull();
        assertThat(result.getId()).isEqualTo(1L);
        verify(bookingRepository).findBookingById(1L);
    }

    @Test
    @DisplayName("getBookingById: Not Found")
    void getBookingById_NotFound() {
        // Arrange
        when(bookingRepository.findBookingById(999L)).thenReturn(Optional.empty());

        // Act & Assert
        assertThatThrownBy(() -> bookingService.getBookingById(999L))
                .isInstanceOf(ApplicationException.class)
                .hasMessageContaining(ErrorConstant.BOOKING_NOT_FOUND.getMessage());
    }

    // ============= getBookingDetailById Tests =============

    @Test
    @DisplayName("getBookingDetailById: Success")
    void getBookingDetailById_Success() {
        // Arrange
        when(bookingRepository.findBookingById(1L)).thenReturn(Optional.of(testBooking));

        // Act
        BookingResponse response = bookingService.getBookingDetailById(1L);

        // Assert
        assertThat(response).isNotNull();
        verify(bookingRepository).findBookingById(1L);
    }

    @Test
    @DisplayName("getBookingDetailById: Not Found")
    void getBookingDetailById_NotFound() {
        // Arrange
        when(bookingRepository.findBookingById(999L)).thenReturn(Optional.empty());

        // Act & Assert
        assertThatThrownBy(() -> bookingService.getBookingDetailById(999L))
                .isInstanceOf(ApplicationException.class)
                .hasMessageContaining(ErrorConstant.BOOKING_NOT_FOUND.getMessage());
    }


    @Test
    @DisplayName("createBookingForDancer: Dancer Not Found")
    void createBookingForDancer_DancerNotFound() {
        // Arrange
        ActItemRequest actItem = ActItemRequest.builder()
                .songName("Test Song")
                .danceTypeId(1L)
                .durationMinutes(30)
                .orderIndex(1)
                .build();

        DancerBookingCreateRequest request = DancerBookingCreateRequest.builder()
                .dancerId(999L)
                .areaId(1L)
                .bookingDate(LocalDate.now().plusDays(8))
                .startTime(LocalTime.of(10, 0))
                .endTime(LocalTime.of(12, 0))
                .actItems(Collections.singletonList(actItem))
                .build();

        when(authService.getCurrentUser()).thenReturn(testUser);
        when(dancerRepository.findDancerDetailById(999L)).thenReturn(Optional.empty());

        // Act & Assert
        assertThatThrownBy(() -> bookingService.createBookingForDancer(request))
                .isInstanceOf(ApplicationException.class)
                .hasMessageContaining(ErrorConstant.DANCER_NOT_FOUND.getMessage());
    }

    @Test
    @DisplayName("createBookingForDancer: Area Not Found")
    void createBookingForDancer_AreaNotFound() {
        // Arrange
        ActItemRequest actItem = ActItemRequest.builder()
                .songName("Test Song")
                .danceTypeId(1L)
                .durationMinutes(30)
                .orderIndex(1)
                .build();

        DancerBookingCreateRequest request = DancerBookingCreateRequest.builder()
                .dancerId(1L)
                .areaId(999L)
                .bookingDate(LocalDate.now().plusDays(8))
                .startTime(LocalTime.of(10, 0))
                .endTime(LocalTime.of(12, 0))
                .actItems(Collections.singletonList(actItem))
                .build();

        when(authService.getCurrentUser()).thenReturn(testUser);
        when(dancerRepository.findDancerDetailById(1L)).thenReturn(Optional.of(testDancer));
        when(bookingLimitService.canAcceptNewBooking(testUser)).thenReturn(true);
        when(areaRepository.findById(999L)).thenReturn(Optional.empty());

        // Act & Assert
        assertThatThrownBy(() -> bookingService.createBookingForDancer(request))
                .isInstanceOf(ApplicationException.class)
                .hasMessageContaining(ErrorConstant.AREA_NOT_FOUND.getMessage());
    }

    @Test
    @DisplayName("createBookingForDancer: Booking Date In Past")
    void createBookingForDancer_BookingDateInPast() {
        // Arrange
        ActItemRequest actItem = ActItemRequest.builder()
                .songName("Test Song")
                .danceTypeId(1L)
                .durationMinutes(30)
                .orderIndex(1)
                .build();

        DancerBookingCreateRequest request = DancerBookingCreateRequest.builder()
                .dancerId(1L)
                .areaId(1L)
                .bookingDate(LocalDate.now().minusDays(1)) // Past date
                .startTime(LocalTime.of(10, 0))
                .endTime(LocalTime.of(12, 0))
                .actItems(Collections.singletonList(actItem))
                .build();

        when(authService.getCurrentUser()).thenReturn(testUser);
        when(dancerRepository.findDancerDetailById(1L)).thenReturn(Optional.of(testDancer));
        when(bookingLimitService.canAcceptNewBooking(testUser)).thenReturn(true);
        when(areaRepository.findById(1L)).thenReturn(Optional.of(testArea));

        // Act & Assert
        assertThatThrownBy(() -> bookingService.createBookingForDancer(request))
                .isInstanceOf(ApplicationException.class)
                .hasMessageContaining(ErrorConstant.BOOKING_DATE_IN_PAST.getMessage());
    }

    @Test
    @DisplayName("createBookingForDancer: Provider Booking Limit Exceeded")
    void createBookingForDancer_ProviderBookingLimitExceeded() {
        // Arrange
        ActItemRequest actItem = ActItemRequest.builder()
                .songName("Test Song")
                .danceTypeId(1L)
                .durationMinutes(30)
                .orderIndex(1)
                .build();

        DancerBookingCreateRequest request = DancerBookingCreateRequest.builder()
                .dancerId(1L)
                .areaId(1L)
                .bookingDate(LocalDate.now().plusDays(8))
                .startTime(LocalTime.of(10, 0))
                .endTime(LocalTime.of(12, 0))
                .actItems(Collections.singletonList(actItem))
                .build();

        when(authService.getCurrentUser()).thenReturn(testUser);
        when(dancerRepository.findDancerDetailById(1L)).thenReturn(Optional.of(testDancer));
        when(bookingLimitService.canAcceptNewBooking(testUser)).thenReturn(false);

        // Act & Assert
        assertThatThrownBy(() -> bookingService.createBookingForDancer(request))
                .isInstanceOf(ApplicationException.class)
                .hasMessageContaining(ErrorConstant.PROVIDER_BOOKING_LIMIT_EXCEEDED.getMessage());
    }


    @Test
    @DisplayName("cancelWhenPending: Booking Not Found")
    void cancelWhenPending_BookingNotFound() {
        // Arrange
        when(bookingRepository.findBookingById(999L)).thenReturn(Optional.empty());

        // Act & Assert
        assertThatThrownBy(() -> bookingService.cancelWhenPending(999L))
                .isInstanceOf(ApplicationException.class)
                .hasMessageContaining(ErrorConstant.BOOKING_NOT_FOUND.getMessage());
    }

    @Test
    @DisplayName("getDancerBooking: Success - All Bookings")
    void getDancerBooking_Success_AllBookings() {
        // Arrange
        List<Booking> bookings = Collections.singletonList(testBooking);

        when(authService.getCurrentUser()).thenReturn(testUser);
        when(bookingLimitService.canAcceptNewBooking(testUser)).thenReturn(true);
        when(bookingRepository.findDancerBookingsForListView(testUser.getId(), null)).thenReturn(bookings);

        // Act
        List<DancerBookingResponse> response = bookingService.getDancerBooking();

        // Assert
        assertThat(response).isNotNull();
        assertThat(response).hasSize(1);
        verify(bookingRepository).findDancerBookingsForListView(testUser.getId(), null);
    }


    @Test
    @DisplayName("getDancerBookingsForCustomer: Success")
    void getDancerBookingsForCustomer_Success() {
        // Arrange
        List<Booking> bookings = Collections.singletonList(testBooking);

        when(authService.getCurrentUser()).thenReturn(testUser);
        when(bookingLimitService.canAcceptNewBooking(testUser)).thenReturn(true);
        when(bookingRepository.findCustomerDancerBookingsForListView(testUser.getId(), null)).thenReturn(bookings);

        // Act
        List<DancerBookingResponse> response = bookingService.getDancerBookingsForCustomer();

        // Assert
        assertThat(response).isNotNull();
        assertThat(response).hasSize(1);
        verify(bookingRepository).findCustomerDancerBookingsForListView(testUser.getId(), null);
    }


    @Test
    @DisplayName("getDancerBookingSchedulesForCustomer: Success")
    void getDancerBookingSchedulesForCustomer_Success() {
        // Arrange
        List<Booking> bookings = Collections.singletonList(testBooking);

        when(authService.getCurrentUser()).thenReturn(testUser);
        when(bookingRepository.findDancerBookingsByCustomerUserId(testUser.getId())).thenReturn(bookings);

        // Act
        List<DancerBookingScheduleResponse> response = bookingService.getDancerBookingSchedulesForCustomer();

        // Assert
        assertThat(response).isNotNull();
        verify(bookingRepository).findDancerBookingsByCustomerUserId(testUser.getId());
    }

    // ============= getAllBooking Tests =============

    @Test
    @DisplayName("getAllBooking: Success")
    void getAllBooking_Success() {
        // Arrange
        Long bookingId = 1L;
        List<Booking> bookings = Collections.singletonList(testBooking);

        when(bookingRepository.findAllBookingsWithDetails()).thenReturn(bookings);

        // Act
        List<BookingResponse> response = bookingService.getAllBooking(bookingId);

        // Assert
        assertThat(response).isNotNull();
        verify(bookingRepository).findAllBookingsWithDetails();
    }

    // ============= getTotalPrice Tests =============


    @Test
    @DisplayName("getDancerBookingTotalPrice: Success")
    void getDancerBookingTotalPrice_Success() {
        // Arrange
        DancerBookingPriceRequest request = DancerBookingPriceRequest.builder()
                .dancerId(1L)
                .bookingDate(LocalDate.now().plusDays(10))
                .startTime(LocalTime.of(10, 0))
                .endTime(LocalTime.of(12, 0))
                .numberOfPeople(2)
                .build();

        when(dancerRepository.findDancerDetailById(1L)).thenReturn(Optional.of(testDancer));
        when(platformFeeService.calculatePlatformFee(any())).thenReturn(BigDecimal.valueOf(40));

        // Act
        TotalPriceResponse response = bookingService.getDancerBookingTotalPrice(request);

        // Assert
        assertThat(response).isNotNull();
        assertThat(response.getTotalPrice()).isNotNull();
        verify(dancerRepository).findDancerDetailById(1L);
    }

    @Test
    @DisplayName("getDancerBookingTotalPrice: Dancer Not Found")
    void getDancerBookingTotalPrice_DancerNotFound() {
        // Arrange
        DancerBookingPriceRequest request = DancerBookingPriceRequest.builder()
                .dancerId(999L)
                .bookingDate(LocalDate.now().plusDays(10))
                .startTime(LocalTime.of(10, 0))
                .endTime(LocalTime.of(12, 0))
                .numberOfPeople(2)
                .build();

        when(dancerRepository.findDancerDetailById(999L)).thenReturn(Optional.empty());

        // Act & Assert
        assertThatThrownBy(() -> bookingService.getDancerBookingTotalPrice(request))
                .isInstanceOf(ApplicationException.class)
                .hasMessageContaining(ErrorConstant.DANCER_NOT_FOUND.getMessage());
    }
}

