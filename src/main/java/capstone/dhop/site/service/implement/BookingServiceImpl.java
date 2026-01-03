package capstone.dhop.site.service.implement;

import static capstone.dhop.site.model.enums.NotificationEventEnum.*;

import capstone.dhop.site.dto.request.booking.*;
import capstone.dhop.site.dto.request.training.TrainingSessionRequest;
import capstone.dhop.site.dto.response.booking.*;
import capstone.dhop.site.dto.response.crew.CrewAvailabilityResponse;
import capstone.dhop.site.dto.response.extra_service.ExtraServiceResponse;
import capstone.dhop.site.dto.response.training.TrainingSessionResponse;
import capstone.dhop.site.event.NotificationEvent;
import capstone.dhop.site.exception.ApplicationException;
import capstone.dhop.site.exception.ErrorConstant;
import capstone.dhop.site.mapper.BookingFeedBackMapper;
import capstone.dhop.site.mapper.NotificationMapper;
import capstone.dhop.site.model.*;
import capstone.dhop.site.model.enums.JobProviderType;
import capstone.dhop.site.model.enums.StatusEnum;
import capstone.dhop.site.model.enums.WalletTransactionType;
import capstone.dhop.site.repository.*;
import capstone.dhop.site.service.interfaces.*;
import capstone.dhop.site.util.DateTimeUtils;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.*;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.function.Function;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.hibernate.Hibernate;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.data.domain.Pageable;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Slf4j(topic = "Booking Feedback Service")
class BookingServiceImpl implements BookingService {
    // ❌ REMOVED: CREW_BLOCKING_STATUSES - không còn cần vì đã sử dụng BookingCrewAssignment
    private final DancerRepository dancerRepository;
    private final BookingRepository bookingRepository;
    private final StatusHelperService statusHelperService;
    private final AuthService authService;
    private final ChoreographyRepository choreographyRepository;
    private final AreaRepository areaRepository;
    private final ExtraServiceRepository extraServiceRepository;
    private final StatusRepository statusRepository;
    private final TrainingSessionService trainingSessionService;
    private final CrewDanceGroupRepository crewDanceGroupRepository;
    private final QrCodeService qrCodeService;
    private final ApplicationEventPublisher applicationEventPublisher;
    private final OpenAIService openAIService;
    private final WalletRepository walletRepository;
    private final WalletTransactionRepository walletTransactionRepository;
    private final PlatformWalletRepository platformWalletRepository;
    private final PlatformFeeService platformFeeService;
    private final BookingPayoutService bookingPayoutService;
    private final BookingLimitService bookingLimitService;
    private final UserUnavailableService userUnavailableService;
    private final TrainingSessionRepository trainingSessionRepository;
    private final BookingFeedbackRepository bookingFeedbackRepository;
    private final BookingGoalRepository bookingGoalRepository;
    private final StudentLevelRepository studentLevelRepository;
    private final DanceTypeRepository danceTypeRepository;
    private final CrewAvailabilityService crewAvailabilityService;
    private final BookingCrewAssignmentRepository bookingCrewAssignmentRepository;
    private final jakarta.persistence.EntityManager entityManager;

    /**
     * Helper method: Load collections (feedbacks, sessions, crew, services, songLinks) by booking IDs
     * và map vào bookings để tránh N+1 queries
     */
    private void loadAndMapCollectionsToBookings(List<Booking> bookings) {
        if (bookings == null || bookings.isEmpty()) {
            return;
        }

        List<Long> bookingIds = bookings.stream()
                .map(Booking::getId)
                .filter(Objects::nonNull)
                .distinct()
                .toList();

        if (bookingIds.isEmpty()) {
            return;
        }

        // Load collections bằng batch queries
        List<BookingFeedback> feedbacks = bookingRepository.findFeedbacksByBookingIds(bookingIds);
        List<TrainingSession> sessions = bookingRepository.findSessionsByBookingIds(bookingIds);
        List<BookingCrewAssignment> crewAssignments = bookingRepository.findCrewAssignmentsByBookingIds(bookingIds);
        List<BookingExtraService> extraServices = bookingRepository.findExtraServicesByBookingIds(bookingIds);

        // Group by booking ID
        Map<Long, List<BookingFeedback>> feedbacksMap = feedbacks.stream()
                .collect(Collectors.groupingBy(bf -> bf.getBooking().getId()));

        Map<Long, List<TrainingSession>> sessionsMap = sessions.stream()
                .collect(Collectors.groupingBy(ts -> ts.getBooking().getId()));

        Map<Long, List<BookingCrewAssignment>> crewMap = crewAssignments.stream()
                .collect(Collectors.groupingBy(cd -> cd.getBooking().getId()));

        Map<Long, List<BookingExtraService>> servicesMap = extraServices.stream()
                .collect(Collectors.groupingBy(be -> be.getBooking().getId()));

        // Map collections vào bookings
        for (Booking booking : bookings) {
            Long bookingId = booking.getId();

            // Set collections (sử dụng LinkedHashSet để giữ order)
            booking.setBookingFeedbacks(
                    new LinkedHashSet<>(feedbacksMap.getOrDefault(bookingId, Collections.emptyList())));
            booking.setTrainingSessions(
                    new LinkedHashSet<>(sessionsMap.getOrDefault(bookingId, Collections.emptyList())));
            booking.setCrewAssignments(new LinkedHashSet<>(crewMap.getOrDefault(bookingId, Collections.emptyList())));
            booking.setBookingExtraServices(
                    new LinkedHashSet<>(servicesMap.getOrDefault(bookingId, Collections.emptyList())));
        }
    }

    @Override
    @Transactional
    public BookingResponse acceptDancerBooking(DancerBookingAcceptRequest request) {
        // Lấy booking
        Booking booking = bookingRepository
                .findBookingById(request.getBookingId())
                .orElseThrow(() -> new ApplicationException(ErrorConstant.BOOKING_NOT_FOUND));

        // Validate: booking phải là dancer booking
        if (booking.getDancer() == null) {
            throw new ApplicationException(ErrorConstant.INVALID_STATUS);
        }

        // Validate: booking phải ở trạng thái PENDING
        if (!StatusEnum.BOOKING_PENDING.getName().equals(booking.getStatus().getStatusName())) {
            throw new ApplicationException(ErrorConstant.BOOKING_STATUS_INVALID);
        }

        // Validate: booking phải đã thanh toán
        if (booking.getIsPaid() == null || !booking.getIsPaid()) {
            throw new ApplicationException(ErrorConstant.BOOKING_NOT_PAID);
        }

        // Validate quyền: chỉ dancer owner mới accept được
        User currentUser = authService.getCurrentUser();
        Long dancerUserId = booking.getDancer().getUser() != null
                ? booking.getDancer().getUser().getId()
                : null;
        if (dancerUserId == null || !dancerUserId.equals(currentUser.getId())) {
            throw new ApplicationException(ErrorConstant.ACCESS_DENIED_);
        }

        // Kiểm tra booking limit của dancer
        if (!bookingLimitService.canAcceptNewBooking(currentUser)) {
            throw new ApplicationException(ErrorConstant.BOOKING_LIMIT_EXCEEDED);
        }

        // Validate số lượng crew phải bằng numberOfTeamMember
        if (request.getCrewIds() == null || request.getCrewIds().isEmpty()) {
            throw new ApplicationException(ErrorConstant.CREW_MEMBER_NOT_NULL);
        }
        if (request.getCrewIds().size() != booking.getNumberOfTeamMember()) {
            throw new ApplicationException(ErrorConstant.CREW_MEMBERS_IS_NOT_EQUAL_WITH_BOOKING);
        }

        // Validate và assign crew members
        Set<Long> seenCrewIds = new HashSet<>();
        List<BookingCrewAssignment> assignments = new ArrayList<>();

        for (Long crewId : request.getCrewIds()) {
            if (crewId == null) {
                throw new ApplicationException(ErrorConstant.ID_NOT_NULL);
            }

            // Kiểm tra duplicate
            if (!seenCrewIds.add(crewId)) {
                throw new ApplicationException(ErrorConstant.DUPLICATE_CREW_MEMBER_SELECTION);
            }

            // Lấy crew
            CrewDanceGroup crew = crewDanceGroupRepository
                    .findByCrewId(crewId)
                    .orElseThrow(() -> new ApplicationException(ErrorConstant.CREW_MEMBER_NOT_FOUND));

            // Validate: crew thuộc về dancer này
            if (!crew.getDancer().getId().equals(booking.getDancer().getId())) {
                throw new ApplicationException(ErrorConstant.ACCESS_DENIED_);
            }

            // ✅ Validate: crew đã được kích hoạt (ACTIVATED)
            if (crew.getActivationStatus() == null
                    || !StatusEnum.DANCE_CREW_ACTIVATED
                            .getName()
                            .equals(crew.getActivationStatus().getStatusName())) {
                throw new ApplicationException(ErrorConstant.CREW_MEMBERS_NOT_READY_TO_RECIVE_BOOKING);
            }

            // ✅ Validate: crew chưa đầy tải (work status != FULL)
            if (crew.getWorkStatus() != null
                    && StatusEnum.DANCE_CREW_FULL
                            .getName()
                            .equals(crew.getWorkStatus().getStatusName())) {
                throw new ApplicationException(ErrorConstant.CREW_SCHEDULE_WAS_FULL_BOOKING);
            }

            // Validate: crew chưa full 3 booking
            if (!crewAvailabilityService.canAcceptNewBooking(crewId)) {
                throw new ApplicationException(ErrorConstant.CREW_SCHEDULE_WAS_FULL_BOOKING);
            }

            // Validate: crew không trùng lịch
            if (booking.getStartTime() != null && booking.getEndTime() != null) {
                if (crewAvailabilityService.hasScheduleConflict(crewId, booking.getStartTime(), booking.getEndTime())) {
                    throw new ApplicationException(ErrorConstant.CREW_SCHEDULE_CONFLICT);
                }
            }

            // Tạo assignment
            BookingCrewAssignment assignment = BookingCrewAssignment.builder()
                    .booking(booking)
                    .crew(crew)
                    .status(statusHelperService.get(StatusEnum.BOOKING_ACTIVATE))
                    .assignedAt(Instant.now())
                    .assignedByUserId(currentUser.getId())
                    .build();
            assignments.add(assignment);
        }

        // Lưu tất cả assignments
        bookingCrewAssignmentRepository.saveAll(assignments);

        // ✅ Flush để đảm bảo assignments được persist trước khi validate lại
        entityManager.flush();

        // ✅ Validate lại sau khi save để tránh race condition
        // Kiểm tra lại xem crew có vượt quá limit không (có thể có booking khác được accept cùng lúc)
        for (BookingCrewAssignment assignment : assignments) {
            CrewDanceGroup crew = assignment.getCrew();
            if (crew != null) {
                long activeBookingCount = crewAvailabilityService.countActiveBookings(crew.getId());
                // Nếu vượt quá limit, rollback transaction
                if (activeBookingCount > 3) {
                    throw new ApplicationException(ErrorConstant.CREW_SCHEDULE_WAS_FULL_BOOKING);
                }
                updateCrewWorkStatus(crew, activeBookingCount);
                log.info(
                        "Accept booking: Crew ID {} work status updated (active bookings: {})",
                        crew.getId(),
                        activeBookingCount);
            }
        }

        // Save lại các crew đã được cập nhật work status
        List<CrewDanceGroup> crewsToSave = assignments.stream()
                .map(BookingCrewAssignment::getCrew)
                .filter(crew -> crew != null)
                .distinct()
                .collect(Collectors.toList());
        if (!crewsToSave.isEmpty()) {
            crewDanceGroupRepository.saveAll(crewsToSave);
        }

        // Validation cho dancer booking theo bookingNature (giống logic cũ)
        if (booking.getStartTime() != null) {
            LocalDateTime now = LocalDateTime.now(DateTimeUtils.VN_ZONE);
            LocalDateTime startTime =
                    booking.getStartTime().atZone(DateTimeUtils.VN_ZONE).toLocalDateTime();
            String bookingNature = booking.getBookingNature() != null
                    ? booking.getBookingNature().toUpperCase()
                    : null;

            if (bookingNature != null) {
                if ("URGENT".equals(bookingNature)) {
                    LocalDateTime minStartTime = now.plusHours(16);
                    if (startTime.isBefore(minStartTime)) {
                        throw new ApplicationException(ErrorConstant.TRAINING_SESSION_TOO_SOON);
                    }
                } else if ("STANDARD".equals(bookingNature)) {
                    LocalDateTime minStartTime = now.plusWeeks(1);
                    if (startTime.isBefore(minStartTime)) {
                        throw new ApplicationException(ErrorConstant.TRAINING_SESSION_TOO_SOON);
                    }
                }
            }
        }

        // Set activatedAt khi chuyển sang ACTIVATE
        booking.setActivatedAt(Instant.now());

        // Chuyển status sang ACTIVATE
        Status activateStatus = statusHelperService.get(StatusEnum.BOOKING_ACTIVATE);
        booking.setStatus(activateStatus);

        // Lưu booking
        bookingRepository.save(booking);

        // Gửi notification cho customer
        String customerUUID = booking.getCustomer().getUserUUID();
        applicationEventPublisher.publishEvent(new NotificationEvent(
                this,
                customerUUID,
                BOOKING_ACCEPTED,
                NotificationMapper.dancerAcceptedBookingForCustomer(booking.getId(), customerUUID)));

        // Convert response - không load performances để tránh LazyInitializationException
        // Khi accept booking, không cần load đầy đủ performances/profiles
        BookingResponse response = BookingResponse.convert(booking, false);
        boolean canAccept = bookingLimitService.canAcceptNewBooking(currentUser);
        response.setCanAcceptNewBooking(canAccept);
        response.setCanAcceptBooking(canAccept);

        return response;
    }

    @Override
    @Transactional
    public BookingResponse updateStatus(Long bookingId, String statusName) {
        Booking booking = bookingRepository
                .findBookingById(bookingId)
                .orElseThrow(() -> new ApplicationException(ErrorConstant.BOOKING_NOT_FOUND));
        Status status = statusRepository
                .findByStatusName(statusName)
                .orElseThrow(() -> new ApplicationException(ErrorConstant.STATUS_NOT_FOUND));

        // Chỉ cho phép provider (dancer/choreographer) của booking đổi trạng thái
        User currentUser = authService.getCurrentUser();
        Long providerUserId = null;
        if (booking.getDancer() != null && booking.getDancer().getUser() != null) {
            providerUserId = booking.getDancer().getUser().getId();
        } else if (booking.getChoreography() != null
                && booking.getChoreography().getUser() != null) {
            providerUserId = booking.getChoreography().getUser().getId();
        }
        if (providerUserId != null && !providerUserId.equals(currentUser.getId())) {
            throw new ApplicationException(ErrorConstant.ACCESS_DENIED_);
        }

        // Kiểm tra booking limit khi chuyển từ PENDING sang ACTIVATE
        if (StatusEnum.BOOKING_PENDING.getName().equals(booking.getStatus().getStatusName())
                && StatusEnum.BOOKING_ACTIVATE.getName().equals(statusName)) {

            // Xác định user (dancer hoặc choreographer)
            User providerUser = null;
            if (booking.getDancer() != null && booking.getDancer().getUser() != null) {
                providerUser = booking.getDancer().getUser();
            } else if (booking.getChoreography() != null
                    && booking.getChoreography().getUser() != null) {
                providerUser = booking.getChoreography().getUser();
            }

            if (providerUser != null) {
                // Kiểm tra booking limit
                if (!bookingLimitService.canAcceptNewBooking(providerUser)) {
                    throw new ApplicationException(ErrorConstant.BOOKING_LIMIT_EXCEEDED);
                }
            }

            // Validation cho choreographer booking: Kiểm tra session đầu tiên có hợp lệ không
            if (booking.getChoreography() != null
                    && booking.getTrainingSessions() != null
                    && !booking.getTrainingSessions().isEmpty()) {
                // Tìm session đầu tiên (sắp tới nhất)
                TrainingSession firstSession = booking.getTrainingSessions().stream()
                        .filter(session -> {
                            String sessionStatusName = session.getStatus() != null
                                    ? session.getStatus().getStatusName()
                                    : null;
                            return sessionStatusName != null
                                    && !sessionStatusName.equals(StatusEnum.SESSION_CANCELLED.getName());
                        })
                        .min(Comparator.comparing(TrainingSession::getScheduledTime))
                        .orElse(null);

                if (firstSession != null) {
                    LocalDateTime now = LocalDateTime.now(DateTimeUtils.VN_ZONE);
                    LocalDateTime sessionTime = firstSession.getScheduledTime();

                    // Kiểm tra session đầu tiên có trong quá khứ không
                    if (sessionTime.isBefore(now)) {
                        throw new ApplicationException(ErrorConstant.TRAINING_SESSION_UNAVAILABLE);
                    }

                    // Validation theo bookingNature
                    String bookingNature = booking.getBookingNature() != null
                            ? booking.getBookingNature().toUpperCase()
                            : null;
                    if (bookingNature != null) {
                        if ("URGENT".equals(bookingNature)) {
                            // URGENT: buổi tập gần nhất phải bắt đầu sau ít nhất 16 tiếng nhưng không quá 48 tiếng
                            LocalDateTime minTime = now.plusHours(16);
                            LocalDateTime maxTime = now.plusHours(48);
                            if (sessionTime.isBefore(minTime)) {
                                throw new ApplicationException(ErrorConstant.TRAINING_SESSION_TOO_SOON);
                            }
                            if (sessionTime.isAfter(maxTime)) {
                                throw new ApplicationException(ErrorConstant.TRAINING_SESSION_TOO_SOON);
                            }
                        } else if ("STANDARD".equals(bookingNature)) {
                            // STANDARD: buổi tập gần nhất phải bắt đầu sau ít nhất 1 tuần
                            LocalDateTime minTime = now.plusWeeks(1);
                            if (sessionTime.isBefore(minTime)) {
                                throw new ApplicationException(ErrorConstant.TRAINING_SESSION_TOO_SOON);
                            }
                        }
                    } else {
                        // Default: Kiểm tra session đầu tiên có đủ 48 giờ từ thời điểm accept không
                        if (sessionTime.isBefore(now.plusHours(48))) {
                            throw new ApplicationException(ErrorConstant.TRAINING_SESSION_TOO_SOON);
                        }
                    }
                }
            }

            // Validation cho dancer booking: Kiểm tra theo bookingNature
            if (booking.getDancer() != null && booking.getStartTime() != null) {
                LocalDateTime now = LocalDateTime.now(DateTimeUtils.VN_ZONE);
                LocalDateTime startTime =
                        booking.getStartTime().atZone(DateTimeUtils.VN_ZONE).toLocalDateTime();
                String bookingNature = booking.getBookingNature() != null
                        ? booking.getBookingNature().toUpperCase()
                        : null;

                if (bookingNature != null) {
                    if ("URGENT".equals(bookingNature)) {
                        // URGENT: phải đặt trước 16 tiếng khi bắt đầu buổi diễn
                        LocalDateTime minStartTime = now.plusHours(16);
                        if (startTime.isBefore(minStartTime)) {
                            throw new ApplicationException(ErrorConstant.TRAINING_SESSION_TOO_SOON);
                        }
                    } else if ("STANDARD".equals(bookingNature)) {
                        // STANDARD: chỉ được đặt sau 1 tuần kể từ thời điểm hiện tại
                        LocalDateTime minStartTime = now.plusWeeks(1);
                        if (startTime.isBefore(minStartTime)) {
                            throw new ApplicationException(ErrorConstant.TRAINING_SESSION_TOO_SOON);
                        }
                    }
                }
            }

            // Set activatedAt khi chuyển sang ACTIVATE (giống logic trong applyBookingForDancer)
            booking.setActivatedAt(Instant.now());
        }

        booking.setStatus(status);
        bookingRepository.save(booking);
        if (booking.getChoreography() != null) {
            String userUUID = booking.getCustomer().getUserUUID();
            applicationEventPublisher.publishEvent(new NotificationEvent(
                    this,
                    userUUID,
                    BOOKING_ACCEPTED,
                    NotificationMapper.choreographerAcceptedBookingOfCustomer(bookingId, userUUID)));
        } else if (booking.getDancer() != null) {
            // Bổ sung notification cho dancer booking
            String userUUID = booking.getCustomer().getUserUUID();
            applicationEventPublisher.publishEvent(new NotificationEvent(
                    this,
                    userUUID,
                    BOOKING_ACCEPTED,
                    NotificationMapper.dancerAcceptedBookingForCustomer(bookingId, userUUID)));
        }
        BookingResponse response = BookingResponse.convert(booking);
        boolean canAcceptFlag = providerUserId != null && bookingLimitService.canAcceptNewBooking(currentUser);
        response.setCanAcceptNewBooking(canAcceptFlag);
        response.setCanAcceptBooking(canAcceptFlag);
        return response;
    }

    @Override
    @Transactional(readOnly = true)
    public List<BookingResponse> getChoreographyBooking() {
        return getChoreographyBooking(null);
    }

    @Override
    @Transactional(readOnly = true)
    public List<BookingResponse> getChoreographyBooking(String status) {
        User user = authService.getCurrentUser();
        boolean canAccept = bookingLimitService.canAcceptNewBooking(user);

        // Use optimized minimal query for list view (no collections)
        List<Booking> bookings = bookingRepository.findBookingsForListView(user.getId(), status);

        // Load collections separately to avoid Cartesian product
        loadAndMapCollectionsToBookings(bookings);

        // Only update session status if there are bookings with training sessions
        if (!bookings.isEmpty()) {
            List<Long> sessionIds = bookings.stream()
                    .flatMap(b -> b.getTrainingSessions() != null
                            ? b.getTrainingSessions().stream()
                            : java.util.stream.Stream.empty())
                    .map(TrainingSession::getId)
                    .filter(id -> id != null)
                    .distinct()
                    .toList();
            if (!sessionIds.isEmpty()) {
                trainingSessionService.updateStatusTrainingSession(sessionIds);
            }
        }

        // List view doesn't need profiles/performances - use includeDetails = false for performance
        List<BookingResponse> responses = new ArrayList<>();
        for (Booking booking : bookings) {
            BookingResponse response =
                    BookingResponse.convert(booking, false); // List view - không load performances/profiles
            response.setCanAcceptNewBooking(canAccept);
            response.setCanAcceptBooking(canAccept);
            responses.add(response);
        }
        return responses;
    }

    @Override
    @Transactional(readOnly = true)
    public BookingPageResponse getChoreographyBooking(String status, Pageable pageable) {
        User user = authService.getCurrentUser();
        boolean canAccept = bookingLimitService.canAcceptNewBooking(user);

        // Use optimized minimal query for list view (no collections)
        List<Booking> allBookings = bookingRepository.findBookingsForListView(user.getId(), status);

        // Apply pagination manually
        int start = (int) pageable.getOffset();
        int end = Math.min((start + pageable.getPageSize()), allBookings.size());
        List<Booking> pagedBookings = start < allBookings.size() ? allBookings.subList(start, end) : new ArrayList<>();

        // Load collections separately only for paged bookings to avoid Cartesian product
        loadAndMapCollectionsToBookings(pagedBookings);

        // Only update session status if there are bookings with training sessions
        if (!pagedBookings.isEmpty()) {
            List<Long> sessionIds = pagedBookings.stream()
                    .flatMap(b -> b.getTrainingSessions() != null
                            ? b.getTrainingSessions().stream()
                            : java.util.stream.Stream.empty())
                    .map(TrainingSession::getId)
                    .filter(id -> id != null)
                    .distinct()
                    .toList();
            if (!sessionIds.isEmpty()) {
                trainingSessionService.updateStatusTrainingSession(sessionIds);
            }
        }

        // List view doesn't need profiles/performances - use includeDetails = false for performance
        List<BookingResponse> responses = new ArrayList<>();
        for (Booking booking : pagedBookings) {
            BookingResponse response =
                    BookingResponse.convert(booking, false); // List view - không load performances/profiles
            response.setCanAcceptNewBooking(canAccept);
            response.setCanAcceptBooking(canAccept);
            responses.add(response);
        }

        int totalPages = (int) Math.ceil((double) allBookings.size() / pageable.getPageSize());

        return BookingPageResponse.builder()
                .pageNo(pageable.getPageNumber() + 1)
                .pageSize(pageable.getPageSize())
                .totalPage(totalPages)
                .totalElements(allBookings.size())
                .items(responses)
                .build();
    }

    @Override
    @Transactional(readOnly = true)
    public List<DancerBookingResponse> getDancerBooking() {
        return getDancerBooking(null);
    }

    @Override
    @Transactional(readOnly = true)
    public List<DancerBookingResponse> getDancerBooking(String status) {
        User user = authService.getCurrentUser();
        boolean canAccept = bookingLimitService.canAcceptNewBooking(user);

        // Use optimized minimal query for list view (no collections)
        List<Booking> bookings = bookingRepository.findDancerBookingsForListView(user.getId(), status);

        // Load collections separately to avoid Cartesian product
        loadAndMapCollectionsToBookings(bookings);

        // List view doesn't need profiles/performances - use includeDetails = false for performance
        List<DancerBookingResponse> responses = new ArrayList<>();
        for (Booking booking : bookings) {
            DancerBookingResponse resp =
                    DancerBookingResponse.fromBooking(booking, false); // List view - không load performances/profiles
            resp.setCanAcceptNewBooking(canAccept);
            resp.setCanAcceptBooking(canAccept);
            responses.add(resp);
        }
        return responses;
    }

    @Override
    @Transactional(readOnly = true)
    public DancerBookingPageResponse getDancerBooking(String status, Pageable pageable) {
        User user = authService.getCurrentUser();
        boolean canAccept = bookingLimitService.canAcceptNewBooking(user);

        // Use optimized minimal query for list view (no collections)
        List<Booking> allBookings = bookingRepository.findDancerBookingsForListView(user.getId(), status);

        // Apply pagination manually
        int start = (int) pageable.getOffset();
        int end = Math.min((start + pageable.getPageSize()), allBookings.size());
        List<Booking> pagedBookings = start < allBookings.size() ? allBookings.subList(start, end) : new ArrayList<>();

        // Load collections separately only for paged bookings to avoid Cartesian product
        loadAndMapCollectionsToBookings(pagedBookings);

        List<Long> bookingIds = pagedBookings.stream().map(Booking::getId).toList();

        Map<Long, BookingFeedback> feedbackMap = bookingIds.isEmpty()
                ? new HashMap<>()
                : bookingFeedbackRepository.findFeedbackByBookingIds(user.getId(), bookingIds).stream()
                        .collect(Collectors.toMap(f -> f.getBooking().getId(), Function.identity()));

        // List view doesn't need profiles/performances - use includeDetails = false for performance
        List<DancerBookingResponse> responses = new ArrayList<>();
        for (Booking booking : pagedBookings) {
            DancerBookingResponse resp =
                    DancerBookingResponse.fromBooking(booking, false); // List view - không load performances/profiles
            BookingFeedback feedback = feedbackMap.get(booking.getId());
            if (feedback != null) {
                resp.setRating(feedback.getRating());
            }
            resp.setCanAcceptNewBooking(canAccept);
            resp.setCanAcceptBooking(canAccept);
            responses.add(resp);
        }

        int totalPages = (int) Math.ceil((double) allBookings.size() / pageable.getPageSize());

        return DancerBookingPageResponse.builder()
                .pageNo(pageable.getPageNumber() + 1)
                .pageSize(pageable.getPageSize())
                .totalPage(totalPages)
                .totalElements(allBookings.size())
                .items(responses)
                .build();
    }

    @Override
    @Transactional(readOnly = true)
    public List<DancerBookingResponse> getDancerBookingsForCustomer() {
        User user = authService.getCurrentUser();

        // Use optimized minimal query for list view (no collections)
        List<Booking> bookings = bookingRepository.findCustomerDancerBookingsForListView(user.getId(), null);

        // Load collections separately to avoid Cartesian product
        loadAndMapCollectionsToBookings(bookings);

        List<DancerBookingResponse> responses = new ArrayList<>();
        for (Booking booking : bookings) {
            DancerBookingResponse resp =
                    DancerBookingResponse.fromBooking(booking, false); // List view - không load performances/profiles

            // Map feedbacks
            if (booking.getBookingFeedbacks() != null
                    && !booking.getBookingFeedbacks().isEmpty()) {
                List<BookingFeedbackResponse> feedbackResponses = booking.getBookingFeedbacks().stream()
                        .map(BookingFeedBackMapper::build)
                        .toList();
                resp.setFeedbacks(feedbackResponses);
            }

            boolean canAccept = false;
            if (booking.getDancer() != null && booking.getDancer().getUser() != null) {
                canAccept = bookingLimitService.canAcceptNewBooking(
                        booking.getDancer().getUser());
            }
            resp.setCanAcceptNewBooking(canAccept);
            resp.setCanAcceptBooking(canAccept);
            responses.add(resp);
        }
        return responses;
    }

    @Override
    @Transactional(readOnly = true)
    public DancerBookingPageResponse getDancerBookingsForCustomer(String status, Pageable pageable) {
        User user = authService.getCurrentUser();

        // Use optimized minimal query for list view (no collections)
        List<Booking> allBookings = bookingRepository.findCustomerDancerBookingsForListView(user.getId(), status);

        // Apply pagination manually
        int start = (int) pageable.getOffset();
        int end = Math.min((start + pageable.getPageSize()), allBookings.size());
        List<Booking> pagedBookings = start < allBookings.size() ? allBookings.subList(start, end) : new ArrayList<>();

        // Load collections separately only for paged bookings to avoid Cartesian product
        loadAndMapCollectionsToBookings(pagedBookings);

        // List view doesn't need profiles/performances - use includeDetails = false for performance
        List<DancerBookingResponse> responses = new ArrayList<>();
        for (Booking booking : pagedBookings) {
            DancerBookingResponse resp =
                    DancerBookingResponse.fromBooking(booking, false); // List view - không load performances/profiles

            // Map all feedbacks for this booking
            if (booking.getBookingFeedbacks() != null
                    && !booking.getBookingFeedbacks().isEmpty()) {
                List<BookingFeedbackResponse> feedbackResponses = booking.getBookingFeedbacks().stream()
                        .map(BookingFeedBackMapper::build)
                        .toList();
                resp.setFeedbacks(feedbackResponses);

                // Find feedback given by the customer (fromUser) for this booking to set rating
                Optional<BookingFeedback> customerFeedback = booking.getBookingFeedbacks().stream()
                        .filter(f -> f.getFromUser() != null
                                && f.getFromUser().getId().equals(user.getId()))
                        .findFirst();
                if (customerFeedback.isPresent()) {
                    resp.setRating(customerFeedback.get().getRating());
                }
            }

            boolean canAccept = false;
            if (booking.getDancer() != null && booking.getDancer().getUser() != null) {
                canAccept = bookingLimitService.canAcceptNewBooking(
                        booking.getDancer().getUser());
            }
            resp.setCanAcceptNewBooking(canAccept);
            resp.setCanAcceptBooking(canAccept);
            responses.add(resp);
        }

        int totalPages = (int) Math.ceil((double) allBookings.size() / pageable.getPageSize());

        return DancerBookingPageResponse.builder()
                .pageNo(pageable.getPageNumber() + 1)
                .pageSize(pageable.getPageSize())
                .totalPage(totalPages)
                .totalElements(allBookings.size())
                .items(responses)
                .build();
    }

    @Override
    @Transactional(readOnly = true)
    public List<DancerBookingScheduleResponse> getDancerBookingSchedulesForCustomer() {
        User user = authService.getCurrentUser();
        List<Booking> bookings = bookingRepository.findDancerBookingsByCustomerUserId(user.getId());
        return DancerBookingScheduleResponse.fromBookings(bookings);
    }

    @Override
    @Transactional
    public DancerBookingCreateResponse createBookingForDancer(DancerBookingCreateRequest request) {
        User user = authService.getCurrentUser();

        // Fetch dancer with crewDanceGroups
        Dancer dancer = dancerRepository
                .findDancerDetailById(request.getDancerId())
                .orElseThrow(() -> new ApplicationException(ErrorConstant.DANCER_NOT_FOUND));

        // Kiểm tra giới hạn booking ngay khi tạo
        // Sử dụng PROVIDER_BOOKING_LIMIT_EXCEEDED vì đây là khách hàng đặt booking cho dancer
        if (dancer.getUser() != null && !bookingLimitService.canAcceptNewBooking(dancer.getUser())) {
            throw new ApplicationException(ErrorConstant.PROVIDER_BOOKING_LIMIT_EXCEEDED);
        }

        Area area = areaRepository
                .findById(request.getAreaId())
                .orElseThrow(() -> new ApplicationException(ErrorConstant.AREA_NOT_FOUND));

        // Validate and get BookingGoal if goalId provided (for DANCER)
        BookingGoal goal = null;
        if (request.getGoalId() != null) {
            goal = bookingGoalRepository
                    .findById(request.getGoalId())
                    .orElseThrow(() -> new ApplicationException(ErrorConstant.EXTRA_SERVICE_NOT_FOUND));
            // Validate goal is for DANCER
            if (goal.getProviderType() != capstone.dhop.site.model.enums.JobProviderType.DANCER) {
                throw new ApplicationException(ErrorConstant.PROVIDER_TYPE_MISMATCH);
            }
            // Validate goal is active
            if (!goal.getIsActive()) {
                throw new ApplicationException(ErrorConstant.INVALID_STATUS);
            }
        }

        // Validate and get DanceTypes if danceTypeIds provided
        Set<DanceType> danceTypes = new LinkedHashSet<>();
        if (request.getDanceTypeIds() != null && !request.getDanceTypeIds().isEmpty()) {
            for (Long danceTypeId : request.getDanceTypeIds()) {
                DanceType danceType = danceTypeRepository
                        .findById(danceTypeId)
                        .orElseThrow(() -> new ApplicationException(ErrorConstant.DANCE_TYPE_NOT_FOUND));
                // Validate dance type is active
                if (danceType.getStatus() != null
                        && !StatusEnum.DANCE_TYPE_ACTIVE
                                .getName()
                                .equals(danceType.getStatus().getStatusName())) {
                    throw new ApplicationException(ErrorConstant.INVALID_STATUS);
                }
                danceTypes.add(danceType);
            }
        }

        // Validation: bookingNature should be STANDARD or URGENT if provided
        String bookingNature = null;
        if (request.getBookingNature() != null) {
            bookingNature = request.getBookingNature().toUpperCase();
            if (!bookingNature.equals("STANDARD") && !bookingNature.equals("URGENT")) {
                throw new ApplicationException(ErrorConstant.INVALID_STATUS);
            }
        }

        // ====== Validation: bookingDate + time không trong quá khứ, và khoảng thời gian hợp lệ ======
        java.time.LocalDateTime startDateTime = request.getBookingDate().atTime(request.getStartTime());
        java.time.LocalDateTime endDateTime = request.getBookingDate().atTime(request.getEndTime());

        // Nếu endTime < startTime (ví dụ: 23:00 - 01:00), coi như qua ngày hôm sau
        if (request.getEndTime().isBefore(request.getStartTime())) {
            endDateTime = request.getBookingDate().plusDays(1).atTime(request.getEndTime());
        }

        // Không cho phép start trong quá khứ (so với thời điểm hiện tại)
        LocalDateTime now = LocalDateTime.now(DateTimeUtils.VN_ZONE);
        if (startDateTime.isBefore(now)) {
            throw new ApplicationException(ErrorConstant.BOOKING_DATE_IN_PAST);
        }

        // Sau khi xử lý qua ngày, đảm bảo start < end
        if (!startDateTime.isBefore(endDateTime)) {
            throw new ApplicationException(ErrorConstant.INVALID_TIME_RANGE);
        }

        // ====== Validation theo bookingNature ======
        if (bookingNature != null) {
            if ("URGENT".equals(bookingNature)) {
                // URGENT: phải đặt trước 16 tiếng khi bắt đầu buổi diễn
                LocalDateTime minTime = now.plusHours(16);
                LocalDateTime maxTime = now.plusHours(48);
                if (startDateTime.isBefore(minTime)) {
                    throw new ApplicationException(ErrorConstant.SHOW_URGENT_MIN);
                }
                if (startDateTime.isAfter(maxTime)) {
                    throw new ApplicationException(ErrorConstant.SHOW_URGENT_MAX);
                }
            } else if ("STANDARD".equals(bookingNature)) {
                // STANDARD: chỉ được đặt sau 1 tuần kể từ thời điểm hiện tại
                LocalDateTime minStartTime = now.plusWeeks(1);
                if (startDateTime.isBefore(minStartTime)) {
                    throw new ApplicationException(ErrorConstant.SHOW_STANDARD_MIN);
                }
            }
        }

        // ====== Validation cho callTime ======
        if (request.getCallTime() != null) {
            LocalDateTime callTime = request.getCallTime();

            // callTime không được quá 30 phút trước startDateTime
            LocalDateTime minCallTime = startDateTime.minusMinutes(30);
            if (callTime.isAfter(minCallTime) && callTime.isBefore(startDateTime)) {
                throw new ApplicationException(ErrorConstant.CALL_TIME_TOO_EARLY);
            }

            // callTime không được sau startDateTime
            if (callTime.isAfter(startDateTime)) {
                throw new ApplicationException(ErrorConstant.CALL_TIME_AFTER_START);
            }
        }

        // Convert LocalDateTime sang Instant (sử dụng VN timezone để nhất quán)
        Instant startInstant = startDateTime.atZone(DateTimeUtils.VN_ZONE).toInstant();
        Instant endInstant = endDateTime.atZone(DateTimeUtils.VN_ZONE).toInstant();

        // ====== Validate: Dancer không unavailable vào ngày booking ======
        LocalDate bookingDate = request.getBookingDate();
        if (dancer.getUser() != null
                && userUnavailableService.isUserUnavailable(dancer.getUser().getId(), bookingDate)) {
            throw new ApplicationException(ErrorConstant.USER_UNAVAILABLE_ON_DATE);
        }

        // ====== Kiểm tra số lượng thành viên có đủ không ======
        if (request.getNumberOfPeople() == null || request.getNumberOfPeople() <= 0) {
            throw new ApplicationException(ErrorConstant.CREW_MEMBER_NOT_NULL);
        }
        // todo
        long activeCrewCount = 0;
        for (CrewDanceGroup crew : dancer.getCrewDanceGroups()) {
            if (canAcceptNewBooking(crew.getId())) {
                activeCrewCount++;
            }
            ;
        }
        // ====== THAY ĐỔI MỚI: Customer CHỈ chọn số lượng, KHÔNG chọn crew cụ thể ======
        // Dancer sẽ assign crew khi accept booking (PENDING → ACTIVATE)
        // Kiểm tra xem có đủ crew members available không (không trùng lịch + chưa full 3 booking)
        if (activeCrewCount < request.getNumberOfPeople()) {
            throw new ApplicationException(ErrorConstant.CREW_MEMBERS_INSUFFICIENT_WITH_USER_DEMAND);
        }

        // Sử dụng CrewAvailabilityService để check availability chi tiết
        // Nếu không đủ crew available → báo lỗi sớm
        CrewAvailabilityResponse availability =
                crewAvailabilityService.getCrewAvailability(dancer.getId(), startInstant, endInstant);

        if (availability.getAvailableCrewMembers() < request.getNumberOfPeople()) {
            throw new ApplicationException(ErrorConstant.INSUFFICIENT_AVAILABLE_CREW_MEMBERS);
        }

        Booking booking = Booking.builder()
                .address(request.getLocation())
                .detail(request.getDetail())
                .area(area)
                .bookingDate(Instant.now()) // Ngày đặt đơn (thời gian tạo booking)
                .performanceDate(request.getBookingDate()) // Ngày diễn (từ request)
                .customer(user)
                .dancer(dancer)
                .status(statusHelperService.get(StatusEnum.BOOKING_PENDING))
                .previousStatus(
                        null) // Không set previousStatus khi tạo booking mới (booking mới chưa có status trước đó)
                .startTime(startInstant) // Giờ bắt đầu show (đã kết hợp ngày + giờ)
                .endTime(endInstant) // Giờ kết thúc show (đã kết hợp ngày + giờ)
                .numberOfTeamMember(request.getNumberOfPeople())
                // Goal (dùng chung cho cả DANCER và CHOREOGRAPHER)
                .goal(goal) // Set goal từ goalId
                .danceTypes(danceTypes) // Set danceTypes từ danceTypeIds
                .bookingNature(request.getBookingNature()) // Set bookingNature
                .callTime(
                        request.getCallTime() != null
                                ? request.getCallTime()
                                        .atZone(DateTimeUtils.VN_ZONE)
                                        .toInstant()
                                : null)
                .build();

        // ====== Map act items (kịch bản từng tiết mục) nếu có ======
        if (request.getActItems() != null && !request.getActItems().isEmpty()) {
            Set<BookingActItem> actItems = new LinkedHashSet<>();
            int totalDuration = 0;

            for (ActItemRequest actRequest : request.getActItems()) {
                if (actRequest == null) {
                    continue;
                }
                DanceType actDanceType = danceTypeRepository
                        .findById(actRequest.getDanceTypeId())
                        .orElseThrow(() -> new ApplicationException(ErrorConstant.DANCE_TYPE_NOT_FOUND));

                Integer durationMinutes = actRequest.getDurationMinutes();
                if (durationMinutes != null) {
                    totalDuration += durationMinutes;
                }

                BookingActItem actItem = BookingActItem.builder()
                        .booking(booking)
                        .danceType(actDanceType)
                        .songName(actRequest.getSongName())
                        .durationMinutes(durationMinutes)
                        .description(actRequest.getDescription())
                        .referenceLink(actRequest.getReferenceLink())
                        .orderIndex(actRequest.getOrderIndex())
                        .build();
                actItems.add(actItem);
            }

            booking.setActItems(actItems);

            // Lưu tổng thời lượng buổi diễn (phút) để dễ truy vấn/filter
            booking.setPerformanceDurationMinutes(totalDuration);
        } else {
            // Backward compatibility: nếu chưa dùng actItems, giữ nguyên behavior cũ
            booking.setPerformanceDurationMinutes(request.getPerformanceDurationMinutes());
        }

        // ====== Tính giá theo thời gian ======
        // Công thức: (Giá 1 người/giờ × Số lượng người) × Số giờ thuê
        BigDecimal dancerPrice = dancer.getPrice() != null ? dancer.getPrice() : BigDecimal.ZERO;
        Integer numberOfPeople = request.getNumberOfPeople() != null ? request.getNumberOfPeople() : 1;
        long durationMinutes =
                java.time.Duration.between(startInstant, endInstant).toMinutes();
        BigDecimal durationHours =
                BigDecimal.valueOf(durationMinutes).divide(BigDecimal.valueOf(60), 2, RoundingMode.HALF_UP);
        // Nhân với số lượng người: giá/người/giờ × số người × số giờ
        BigDecimal bookingTotal =
                dancerPrice.multiply(BigDecimal.valueOf(numberOfPeople)).multiply(durationHours);

        // ====== Xử lý Extra Services ======
        BigDecimal serviceTotal = BigDecimal.ZERO;
        if (request.getBookingExtraServiceRequests() != null
                && !request.getBookingExtraServiceRequests().isEmpty()) {
            Set<BookingExtraService> extraServices = new HashSet<>();

            for (BookingExtraServiceRequest req : request.getBookingExtraServiceRequests()) {
                ExtraService extra = extraServiceRepository
                        .findById(req.getExtraServiceId())
                        .orElseThrow(() -> new ApplicationException(ErrorConstant.EXTRA_SERVICE_NOT_FOUND));

                // Cộng tổng tiền dịch vụ
                BigDecimal extraCost = extra.getPrice().multiply(BigDecimal.valueOf(req.getQuantity()));
                serviceTotal = serviceTotal.add(extraCost);

                BookingExtraService service = new BookingExtraService();
                service.setBooking(booking);
                service.setExtraService(extra);
                service.setQuantity(req.getQuantity());
                service.setStatus(statusHelperService.get(StatusEnum.ACTIVE));
                extraServices.add(service);
            }

            booking.setBookingExtraServices(extraServices);
        }

        // ====== BỎ LOGIC GẮN CREW KHI TẠO BOOKING ======
        // Crew sẽ được assign khi dancer accept booking (PENDING → ACTIVATE)
        // Không gắn crew trực tiếp nữa, sử dụng bảng trung gian BookingCrewAssignment

        // ====== Tính giá tổng (basePrice) ======
        BigDecimal basePrice = bookingTotal.add(serviceTotal); // ví dụ: 6_000_000

        // ====== Tính thêm 50% nếu booking URGENT ======
        if (bookingNature != null && "URGENT".equals(bookingNature)) {
            BigDecimal urgentSurcharge = basePrice.multiply(new BigDecimal("0.5")); // 50% phụ phí
            basePrice = basePrice.add(urgentSurcharge); // Tổng giá = giá gốc + 50%
        }

        // ====== Tính platform fee và suggested price ======
        // Platform fee = 20% của basePrice (để tính suggestedPrice)
        BigDecimal platformFee = platformFeeService.calculatePlatformFee(basePrice);
        BigDecimal suggestedPrice = basePrice.add(platformFee); // Suggested price = basePrice + platformFee

        // ====== Lấy customerPrice từ request ======
        BigDecimal customerPrice = request.getCustomerPrice();
        if (customerPrice == null) {
            throw new ApplicationException(ErrorConstant.INVALID_STATUS); // customerPrice bắt buộc
        }

        // ====== Tính platform fee cho customerPrice ======
        // CustomerPrice là tổng giá customer muốn trả
        // Platform fee = 20% của customerPrice (KHÔNG phải 20% của basePrice)
        // BasePrice = customerPrice - platformFee (số tiền provider sẽ nhận)
        BigDecimal customerPlatformFee = platformFeeService.calculatePlatformFee(customerPrice);
        BigDecimal customerBasePrice = customerPrice.subtract(customerPlatformFee);

        // ====== Gán giá vào booking ======
        booking.setPrice(customerPrice); // Price = customerPrice (sẽ dùng khi thanh toán)
        booking.setBasePrice(customerBasePrice); // Base price = customerPrice - platformFee (tiền provider nhận)
        booking.setPlatformFee(customerPlatformFee); // Platform fee = 20% của customerPrice
        booking.setSuggestedPrice(suggestedPrice); // Giá gợi ý của hệ thống
        booking.setCustomerPrice(customerPrice); // Giá customer muốn trả
        booking.setIsPaid(false); // Chưa thanh toán
        booking.setPaidAt(null); // Chưa thanh toán

        // ====== KHÔNG trừ tiền khi tạo booking ======
        // Tiền sẽ được trừ khi customer gọi API thanh toán

        // ====== Lưu booking ======
        Booking saved = bookingRepository.save(booking);

        // ====== Convert sang response ======
        // Check null để tránh NPE
        if (booking.getDancer() == null || booking.getDancer().getUser() == null) {
            throw new ApplicationException(ErrorConstant.DANCER_NOT_FOUND);
        }
        String targetUserUUID = booking.getDancer().getUser().getUserUUID();
        applicationEventPublisher.publishEvent(new NotificationEvent(
                this,
                targetUserUUID,
                NEW_BOOKING,
                NotificationMapper.customerCreateNewBookingForDancer(booking.getId(), targetUserUUID)));
        return DancerBookingCreateResponse.convert(saved);
    }

    private boolean canAcceptNewBooking(Long crewId) {
        long activeCount = bookingCrewAssignmentRepository.countActiveBookingsForCrew(crewId);
        return activeCount < 3;
    }

    @Override
    @Transactional(readOnly = true)
    public List<BookingResponse> getAllBooking(Long bookingId) {
        // Use optimized minimal query (no collections)
        List<Booking> allBookings = bookingRepository.findAllBookingsWithDetails();

        List<Booking> bookings = allBookings;
        if (bookingId != null) {
            bookings = allBookings.stream()
                    .filter(bf -> bf.getId().equals(bookingId))
                    .toList();
        }

        // Load collections separately to avoid Cartesian product
        loadAndMapCollectionsToBookings(bookings);

        // Only update session status if there are bookings with training sessions
        if (!bookings.isEmpty()) {
            List<Long> sessionIds = bookings.stream()
                    .flatMap(b -> b.getTrainingSessions() != null
                            ? b.getTrainingSessions().stream()
                            : java.util.stream.Stream.empty())
                    .map(TrainingSession::getId)
                    .filter(id -> id != null)
                    .distinct()
                    .toList();
            if (!sessionIds.isEmpty()) {
                trainingSessionService.updateStatusTrainingSession(sessionIds);
            }
        }

        // List view doesn't need profiles/performances - use includeDetails = false for performance
        List<BookingResponse> responses = new ArrayList<>();
        for (Booking booking : bookings) {
            BookingResponse response =
                    BookingResponse.convert(booking, false); // List view - không load performances/profiles
            responses.add(response);
        }
        return responses;
    }

    @Override
    @Transactional
    public BookingResponse createChoreographyBooking(ChoreographyBookingRequest request) {
        User user = authService.getCurrentUser();

        Choreography choreography = choreographyRepository
                .findByUserId(request.getChoreographerId())
                .orElseThrow(() -> new ApplicationException(ErrorConstant.USER_NOT_FOUND));

        // Kiểm tra giới hạn booking ngay khi tạo
        // Sử dụng PROVIDER_BOOKING_LIMIT_EXCEEDED vì đây là khách hàng đặt booking cho choreographer
        if (choreography.getUser() != null && !bookingLimitService.canAcceptNewBooking(choreography.getUser())) {
            throw new ApplicationException(ErrorConstant.PROVIDER_BOOKING_LIMIT_EXCEEDED);
        }

        // ====== Validate: Choreographer không unavailable vào các ngày session ======
        if (request.getTrainingSessionRequests() != null
                && !request.getTrainingSessionRequests().isEmpty()) {
            LocalDateTime now = LocalDateTime.now(DateTimeUtils.VN_ZONE);
            for (TrainingSessionRequest sessionReq : request.getTrainingSessionRequests()) {
                if (sessionReq.getScheduledTime() != null) {
                    // Validation: scheduledTime không được trong quá khứ
                    if (sessionReq.getScheduledTime().isBefore(now)) {
                        throw new ApplicationException(ErrorConstant.BOOKING_DATE_IN_PAST);
                    }

                    LocalDate sessionDate = sessionReq.getScheduledTime().toLocalDate();
                    if (userUnavailableService.isUserUnavailable(
                            choreography.getUser().getId(), sessionDate)) {
                        throw new ApplicationException(ErrorConstant.USER_UNAVAILABLE_ON_DATE);
                    }
                }
                LocalDateTime newStart = sessionReq.getScheduledTime();
                LocalDateTime newEnd = newStart.plusMinutes(sessionReq.getDurationMinutes());
                LocalDate date = newStart.toLocalDate();

                // Lấy buổi trong DB của biên đạo theo ngày
                List<TrainingSession> existingSessions =
                        trainingSessionRepository.findByChoreographerIdAndDate(request.getChoreographerId(), date);

                for (TrainingSession exist : existingSessions) {
                    // Bỏ qua những buổi nằm trong chính booking đang tạo
                    // Kiểm tra booking có tồn tại và có ID hợp lệ
                    if (exist.getBooking() == null || exist.getBooking().getId() == null) {
                        continue;
                    }

                    LocalDateTime existStart = exist.getScheduledTime();
                    LocalDateTime existEnd = existStart.plusMinutes(exist.getDurationMinutes());

                    // Điều kiện overlap hoặc cách < 30 phút
                    boolean overlap =
                            newStart.isBefore(existEnd.plusMinutes(30)) && newEnd.isAfter(existStart.minusMinutes(30));

                    if (overlap) {
                        throw new ApplicationException(ErrorConstant.TRAINING_SESSION_UNAVAILABLE);
                    }
                }
            }
        }

        Area area = areaRepository
                .findById(request.getAreaId())
                .orElseThrow(() -> new ApplicationException(ErrorConstant.AREA_NOT_FOUND));

        // Get BookingGoal if goalId provided
        BookingGoal goal = null;
        if (request.getGoalId() != null) {
            goal = bookingGoalRepository
                    .findById(request.getGoalId())
                    .orElseThrow(() -> new ApplicationException(ErrorConstant.EXTRA_SERVICE_NOT_FOUND));
            // Validate goal is for CHOREOGRAPHER
            if (goal.getProviderType() != JobProviderType.CHOREOGRAPHER) {
                throw new ApplicationException(ErrorConstant.PROVIDER_TYPE_MISMATCH);
            }
            // Validate goal is active
            if (!goal.getIsActive()) {
                throw new ApplicationException(ErrorConstant.INVALID_STATUS);
            }
        }

        // Get StudentLevel if studentLevelId provided
        StudentLevel studentLevel = null;
        if (request.getStudentLevelId() != null) {
            studentLevel = studentLevelRepository
                    .findById(request.getStudentLevelId())
                    .orElseThrow(() -> new ApplicationException(ErrorConstant.STUDENT_LEVEL_NOT_FOUND));
            // Validate studentLevel is active
            if (!studentLevel.getIsActive()) {
                throw new ApplicationException(ErrorConstant.STUDENT_LEVEL_INVALID);
            }
        }

        // Validation: numberOfStudents should equal numberOfMaleStudents + numberOfFemaleStudents if both are provided
        if (request.getNumberOfStudents() != null
                && request.getNumberOfMaleStudents() != null
                && request.getNumberOfFemaleStudents() != null) {
            Integer totalGenderStudents = request.getNumberOfMaleStudents() + request.getNumberOfFemaleStudents();
            if (!totalGenderStudents.equals(request.getNumberOfStudents())) {
                throw new ApplicationException(ErrorConstant.INVALID_STATUS);
            }
        }

        // Validation: numberOfMaleStudents and numberOfFemaleStudents should not be negative
        if (request.getNumberOfMaleStudents() != null && request.getNumberOfMaleStudents() < 0) {
            throw new ApplicationException(ErrorConstant.INVALID_STATUS);
        }
        if (request.getNumberOfFemaleStudents() != null && request.getNumberOfFemaleStudents() < 0) {
            throw new ApplicationException(ErrorConstant.INVALID_STATUS);
        }

        // Validation: bookingNature should be STANDARD or URGENT if provided
        String bookingNature = null;
        if (request.getBookingNature() != null) {
            bookingNature = request.getBookingNature().toUpperCase();
            if (!bookingNature.equals("STANDARD") && !bookingNature.equals("URGENT")) {
                throw new ApplicationException(ErrorConstant.INVALID_STATUS);
            }
        }

        Booking booking = Booking.builder()
                .address(request.getLocation())
                .detail(request.getDetail())
                .area(area)
                .bookingDate(Instant.now()) // Ngày đặt đơn (thời gian tạo booking)
                .customer(user)
                .choreography(choreography)
                .status(statusHelperService.get(StatusEnum.BOOKING_PENDING))
                .previousStatus(statusHelperService.get(StatusEnum.BOOKING_PENDING)) // Thêm previousStatus
                // Choreographer booking fields
                .goal(goal) // Set goal từ goalId
                .numberOfStudents(request.getNumberOfStudents())
                .numberOfDays(request.getTrainingSessionRequests().size())
                .numberOfMaleStudents(request.getNumberOfMaleStudents())
                .numberOfFemaleStudents(request.getNumberOfFemaleStudents())
                .averageAge(request.getAverageAge())
                .studentLevel(studentLevel) // Set studentLevel từ studentLevelId
                .studentGender(request.getStudentGender())
                .bookingNature(request.getBookingNature())
                .build();

        BigDecimal trainingTotal = BigDecimal.ZERO;

        // ====== Xử lý Training Sessions ======
        if (trainingSessionService.checkSessionAvailable(
                request.getChoreographerId(), request.getTrainingSessionRequests())) {
            AtomicInteger counter = new AtomicInteger(1);
            Set<TrainingSession> sessions = new LinkedHashSet<>();

            List<TrainingSessionRequest> sortedRequests = request.getTrainingSessionRequests().stream()
                    .sorted(Comparator.comparing(TrainingSessionRequest::getScheduledTime))
                    .toList();

            LocalDateTime now = LocalDateTime.now(DateTimeUtils.VN_ZONE);

            // Validation theo bookingNature cho buổi tập đầu tiên
            if (!sortedRequests.isEmpty()) {
                TrainingSessionRequest firstSession = sortedRequests.get(0);
                LocalDateTime firstSessionTime = firstSession.getScheduledTime();

                if (bookingNature != null) {
                    if ("URGENT".equals(bookingNature)) {
                        // URGENT: buổi tập gần nhất phải bắt đầu sau ít nhất 16 tiếng nhưng không quá 48 tiếng
                        LocalDateTime minTime = now.plusHours(16);
                        LocalDateTime maxTime = now.plusHours(48);
                        if (firstSessionTime.isBefore(minTime)) {
                            throw new ApplicationException(ErrorConstant.TRAINING_SESSION_URGENT_MIN);
                        }
                        if (firstSessionTime.isAfter(maxTime)) {
                            throw new ApplicationException(ErrorConstant.TRAINING_SESSION_URGENT_MAX);
                        }
                    } else if ("STANDARD".equals(bookingNature)) {
                        // STANDARD: buổi tập gần nhất phải bắt đầu sau ít nhất 1 tuần
                        LocalDateTime minTime = now.plusWeeks(1);
                        if (firstSessionTime.isBefore(minTime)) {
                            throw new ApplicationException(ErrorConstant.TRAINING_SESSION_TOO_SOON_STANDARD);
                        }
                    }
                } else {
                    // Default: Session phải diễn ra sau ít nhất 48 giờ kể từ thời điểm đặt đơn
                    if (firstSessionTime.isBefore(now.plusHours(48))) {
                        throw new ApplicationException(ErrorConstant.TRAINING_SESSION_TOO_SOON);
                    }
                }
            }

            // Validation: Kiểm tra khoảng cách giữa các buổi tập không quá 1 tuần
            for (int i = 0; i < sortedRequests.size() - 1; i++) {
                LocalDateTime currentSessionTime = sortedRequests.get(i).getScheduledTime();
                LocalDateTime nextSessionTime = sortedRequests.get(i + 1).getScheduledTime();
                long daysBetween = java.time.Duration.between(currentSessionTime, nextSessionTime)
                        .toDays();
                if (daysBetween > 7) {
                    throw new ApplicationException(ErrorConstant.TIME_RANGE_BETWEEN_TWO_SESSION);
                }
            }

            for (TrainingSessionRequest req : sortedRequests) {

                BigDecimal durationHours = BigDecimal.valueOf(req.getDurationMinutes())
                        .divide(BigDecimal.valueOf(60), 2, RoundingMode.HALF_UP);

                // Cộng tổng tiền theo số giờ
                trainingTotal = trainingTotal.add(choreography.getPrice().multiply(durationHours));

                TrainingSession session = TrainingSession.builder()
                        .scheduledTime(req.getScheduledTime())
                        .durationMinutes(req.getDurationMinutes())
                        .booking(booking)
                        .choreography(choreography)
                        .sessionNo(counter.getAndIncrement())
                        .status(statusHelperService.get(StatusEnum.SESSION_NOT_STARTED))
                        .choreographerChecked(false)
                        .customerChecked(false)
                        .build();

                sessions.add(session);
            }

            booking.setTrainingSessions(sessions);
            // Validate numberOfTrainingSessions khớp với số lượng sessions thực tế
            int actualSessionCount = sessions.size();
            int calculatedCount = counter.get() - 1;
            if (actualSessionCount != calculatedCount) {
                log.warn(
                        "Mismatch between actual session count ({}) and calculated count ({}) for booking. Using actual count.",
                        actualSessionCount,
                        calculatedCount);
            }
            booking.setNumberOfTrainingSessions(actualSessionCount);

            // Set performance_date từ training session đầu tiên (sớm nhất)
            if (!sortedRequests.isEmpty()) {
                TrainingSessionRequest firstSession = sortedRequests.get(0);
                if (firstSession.getScheduledTime() != null) {
                    LocalDate performanceDate = firstSession
                            .getScheduledTime()
                            .atZone(DateTimeUtils.VN_ZONE)
                            .toLocalDate();
                    booking.setPerformanceDate(performanceDate);
                }
            }
        } else throw new ApplicationException(ErrorConstant.TRAINING_SESSION_UNAVAILABLE);

        // ====== Xử lý Extra Services ======
        BigDecimal serviceTotal = BigDecimal.ZERO;
        if (request.getBookingExtraServiceRequests() != null
                && !request.getBookingExtraServiceRequests().isEmpty()) {
            Set<BookingExtraService> extraServices = new HashSet<>();

            for (BookingExtraServiceRequest req : request.getBookingExtraServiceRequests()) {
                ExtraService extra = extraServiceRepository
                        .findById(req.getExtraServiceId())
                        .orElseThrow(() -> new ApplicationException(ErrorConstant.EXTRA_SERVICE_NOT_FOUND));

                // Cộng tổng tiền dịch vụ
                BigDecimal extraCost = extra.getPrice().multiply(BigDecimal.valueOf(req.getQuantity()));
                serviceTotal = serviceTotal.add(extraCost);

                BookingExtraService service = new BookingExtraService();
                service.setBooking(booking);
                service.setExtraService(extra);
                service.setQuantity(req.getQuantity());
                service.setStatus(statusHelperService.get(StatusEnum.ACTIVE));
                extraServices.add(service);
            }

            booking.setBookingExtraServices(extraServices);
        }

        // ====== TÍNH TỔNG TIỀN KHÁCH PHẢI TRẢ (đã bao gồm dịch vụ, CHƯA trừ phí nền tảng) ======
        BigDecimal totalPrice = trainingTotal.add(serviceTotal); // ví dụ: 6_000_000

        // ====== Tính thêm 50% nếu booking URGENT ======
        if (bookingNature != null && "URGENT".equals(bookingNature)) {
            BigDecimal urgentSurcharge = totalPrice.multiply(new BigDecimal("0.5")); // 50% phụ phí
            totalPrice = totalPrice.add(urgentSurcharge); // Tổng giá = giá gốc + 50%
        }

        // ====== Gán giá vào booking ======
        // Lưu ý: Đối với choreography booking, logic khác với dancer booking
        // Ở đây totalPrice đã là giá customer trả (đã bao gồm platform fee trong logic cũ)
        // Giữ nguyên logic cũ cho choreography để không ảnh hưởng đến flow hiện tại
        booking.setPrice(totalPrice); // Tổng bill khách trả
        booking.setBasePrice(totalPrice); // Base price = tổng bill (giữ nguyên logic cũ cho choreography)
        
        // Tính platform fee = 20% của totalPrice (cho choreography)
        BigDecimal platformFee = platformFeeService.calculatePlatformFee(totalPrice);
        booking.setPlatformFee(platformFee); // Phí nền tảng

        // ====== Kiểm tra số dư ví (so với tổng bill khách phải trả) ======
        if (user.getWallet().getBalance().compareTo(totalPrice) < 0) {
            throw new ApplicationException(ErrorConstant.INSUFFICIENT_BALLANCE);
        }

        // ====== Trừ tiền từ ví (tổng bill khách phải trả, đã bao gồm phí nền tảng) ======
        booking.getCustomer()
                .getWallet()
                .setBalance(user.getWallet().getBalance().subtract(totalPrice));
        Status successStatus = statusHelperService.get(StatusEnum.WALLET_STATUS_BOOKING_HOLDING);
        WalletTransaction holdTransaction = WalletTransaction.builder()
                .wallet(user.getWallet())
                .booking(booking)
                .type(WalletTransactionType.HOLDING)
                .amount(totalPrice)
                .description("Giữ tiền đơn hàng choreography (tổng bill đã bao gồm platform fee)")
                .status(successStatus)
                .build();
        booking.getCustomer().getWallet().getTransactions().add(holdTransaction);
        BookingTransaction bookingTransaction = BookingTransaction.builder()
                .booking(booking)
                .price(totalPrice)
                .type("Đơn hàng đã thanh toán tiền đang chờ xác nhận của biên đạo")
                .status(statusHelperService.get(StatusEnum.BOOKING_TRANSACTION_PENDING))
                .build();
        booking.getBookingTransactions().add(bookingTransaction);

        Booking saved = bookingRepository.save(booking);

        String targetUserUUID = booking.getChoreography().getUser().getUserUUID();
        applicationEventPublisher.publishEvent(new NotificationEvent(
                this,
                targetUserUUID,
                NEW_BOOKING,
                NotificationMapper.customerCreateNewBookingForChoreographer(booking.getId(), targetUserUUID)));
        BookingResponse response = BookingResponse.convert(saved);
        boolean canAccept =
                choreography.getUser() != null && bookingLimitService.canAcceptNewBooking(choreography.getUser());
        response.setCanAcceptNewBooking(canAccept);
        response.setCanAcceptBooking(canAccept);
        return response;
    }

    @Override
    @Transactional
    public BookingCancelResponse cancelWhenPending(Long bookingId) {
        Booking booking = bookingRepository
                .findBookingById(bookingId)
                .orElseThrow(() -> new ApplicationException(ErrorConstant.BOOKING_NOT_FOUND));

        if (!booking.getStatus().getStatusName().equals(StatusEnum.BOOKING_PENDING.getName())) {
            throw new ApplicationException(ErrorConstant.BOOKING_STATUS_INVALID);
        }

        // Cập nhật trạng thái booking
        Status cancelledStatus = statusHelperService.get(StatusEnum.BOOKING_CANCELLED);
        booking.setStatus(cancelledStatus);

        // Cập nhật trạng thái tất cả TrainingSession thành CANCELLED để release lịch
        Status sessionCancelledStatus = statusHelperService.get(StatusEnum.SESSION_CANCELLED);
        if (booking.getTrainingSessions() != null
                && !booking.getTrainingSessions().isEmpty()) {
            for (TrainingSession session : booking.getTrainingSessions()) {
                session.setStatus(sessionCancelledStatus);
            }
        }

        // Cập nhật status của crew assignments về CANCELLED (nếu có - cho dancer booking)
        // ✅ Sử dụng BookingCrewAssignment và cập nhật status dựa trên số booking còn lại
        List<BookingCrewAssignment> assignments =
                bookingCrewAssignmentRepository.findByBookingIdWithDetails(booking.getId());
        Status cancelStatus = statusHelperService.get(StatusEnum.BOOKING_CANCELLED);
        for (BookingCrewAssignment assignment : assignments) {
            // Update assignment status về CANCELLED
            assignment.setStatus(cancelStatus);

            // ✅ Cập nhật work status của crew dựa trên số booking còn lại
            CrewDanceGroup crew = assignment.getCrew();
            if (crew != null) {
                long activeBookingCount = crewAvailabilityService.countActiveBookings(crew.getId());
                // Trừ 1 vì booking này đang bị cancel
                long remainingBookings = activeBookingCount > 0 ? activeBookingCount - 1 : 0;
                updateCrewWorkStatus(crew, remainingBookings);
                log.info(
                        "Cancel booking: Crew ID {} work status updated (remaining active bookings: {})",
                        crew.getId(),
                        remainingBookings);
            }
        }
        bookingCrewAssignmentRepository.saveAll(assignments);

        // Cộng lại tiền vào ví
        Wallet wallet = booking.getCustomer().getWallet();
        BigDecimal refundAmount = booking.getPrice();
        wallet.setBalance(wallet.getBalance().add(refundAmount));

        // Ghi nhận transaction hoàn tiền
        Status successStatus = statusHelperService.get(StatusEnum.BOOKING_TRANSACTION_REFUNDED);
        WalletTransaction refundTransaction = WalletTransaction.builder()
                .wallet(wallet)
                .booking(booking)
                .type(WalletTransactionType.REFUND)
                .amount(refundAmount)
                .description("Trả lại tiền sau khi huỷ đơn #" + booking.getId())
                .status(successStatus)
                .build();

        wallet.getTransactions().add(refundTransaction);

        // Không set bookingDate = null để tránh ảnh hưởng đến query/filter
        // Giữ nguyên bookingDate để có thể track lịch sử

        // ============================================================
        // FE NOTE: Job Post Lifecycle khi Booking bị Cancel
        // ============================================================
        // Nếu booking này được tạo từ Job Post (booking.getJobPost() != null):
        // - Job Post sẽ GIỮ NGUYÊN status CLOSED (không được reopen)
        // - Lý do: Một job post chỉ accept một lần, giữ lịch sử rõ ràng
        // - Nếu customer muốn tìm ứng viên khác sau khi cancel:
        //   → Customer cần tạo job post MỚI (không reuse job post cũ)
        // - FE có thể check booking.getJobPost() để biết booking có từ job post không
        // ============================================================

        bookingRepository.save(booking);

        Set<TrainingSessionResponse> trainingSessionResponses = new LinkedHashSet<>();
        if (booking.getTrainingSessions() != null
                && !booking.getTrainingSessions().isEmpty()) {
            for (TrainingSession session : booking.getTrainingSessions()) {
                trainingSessionResponses.add(TrainingSessionResponse.builder()
                        .id(session.getId())
                        .scheduledTime(DateTimeUtils.format(session.getScheduledTime()))
                        .durationMinutes(session.getDurationMinutes())
                        .endTime(DateTimeUtils.format(
                                session.getScheduledTime().plusMinutes(session.getDurationMinutes())))
                        .sessionNo(session.getSessionNo())
                        .statusCode(session.getStatus().getStatusName())
                        .statusName(session.getStatus().getDescription())
                        .build());
            }
        }

        String targetUserUUID = booking.getCustomer().getUserUUID();
        applicationEventPublisher.publishEvent(new NotificationEvent(
                this,
                targetUserUUID,
                BOOKING_CANCELLED,
                NotificationMapper.bookingCancelled(booking.getId(), targetUserUUID)));
        return BookingCancelResponse.builder()
                .bookingId(booking.getId())
                .bookingStatusCode(booking.getStatus().getStatusName())
                .bookingStatusDescription(booking.getStatus().getDescription())
                .trainingSessions(trainingSessionResponses)
                .message("Booking cancelled successfully")
                .build();
    }

    @Override
    @Transactional
    public BookingCancelResponse choreographyCancelWhenPending(Long bookingId) {
        Booking booking = bookingRepository
                .findBookingById(bookingId)
                .orElseThrow(() -> new ApplicationException(ErrorConstant.BOOKING_NOT_FOUND));

        if (!booking.getStatus().getStatusName().equals(StatusEnum.BOOKING_PENDING.getName())) {
            throw new ApplicationException(ErrorConstant.BOOKING_STATUS_INVALID);
        }
        Choreography choreography = choreographyRepository
                .findByUserUUID(
                        SecurityContextHolder.getContext().getAuthentication().getName())
                .orElseThrow(() -> new ApplicationException(ErrorConstant.CHOREOGRAPHER_NOT_FOUND));

        // 4. Validate dancer có quyền reject booking này
        if (booking.getChoreography() == null
                || !booking.getChoreography().getId().equals(choreography.getId())) {
            throw new ApplicationException(ErrorConstant.ACCESS_DENIED_);
        }
        // Cập nhật trạng thái booking
        Status cancelledStatus = statusHelperService.get(StatusEnum.BOOKING_CANCELLED);
        booking.setStatus(cancelledStatus);

        // Cập nhật trạng thái tất cả TrainingSession thành CANCELLED để release lịch
        Status sessionCancelledStatus = statusHelperService.get(StatusEnum.SESSION_CANCELLED);
        if (booking.getTrainingSessions() != null
                && !booking.getTrainingSessions().isEmpty()) {
            for (TrainingSession session : booking.getTrainingSessions()) {
                session.setStatus(sessionCancelledStatus);
            }
        }

        // Cộng lại tiền vào ví
        Wallet wallet = booking.getCustomer().getWallet();
        BigDecimal refundAmount = booking.getPrice();
        wallet.setBalance(wallet.getBalance().add(refundAmount));

        // Ghi nhận transaction hoàn tiền
        Status successStatus = statusHelperService.get(StatusEnum.BOOKING_TRANSACTION_REFUNDED);
        WalletTransaction refundTransaction = WalletTransaction.builder()
                .wallet(wallet)
                .booking(booking)
                .type(WalletTransactionType.REFUND)
                .amount(refundAmount)
                .description("Trả lại tiền sau khi biên đạo huỷ đơn #" + booking.getId())
                .status(successStatus)
                .build();

        wallet.getTransactions().add(refundTransaction);

        bookingRepository.save(booking);

        Set<TrainingSessionResponse> trainingSessionResponses = new LinkedHashSet<>();
        if (booking.getTrainingSessions() != null
                && !booking.getTrainingSessions().isEmpty()) {
            for (TrainingSession session : booking.getTrainingSessions()) {
                trainingSessionResponses.add(TrainingSessionResponse.builder()
                        .id(session.getId())
                        .scheduledTime(DateTimeUtils.format(session.getScheduledTime()))
                        .durationMinutes(session.getDurationMinutes())
                        .endTime(DateTimeUtils.format(
                                session.getScheduledTime().plusMinutes(session.getDurationMinutes())))
                        .sessionNo(session.getSessionNo())
                        .statusCode(session.getStatus().getStatusName())
                        .statusName(session.getStatus().getDescription())
                        .build());
            }
        }

        String targetUserUUID = booking.getCustomer().getUserUUID();
        applicationEventPublisher.publishEvent(new NotificationEvent(
                this,
                targetUserUUID,
                BOOKING_CANCELLED,
                NotificationMapper.bookingCancelled(booking.getId(), targetUserUUID)));
        return BookingCancelResponse.builder()
                .bookingId(booking.getId())
                .bookingStatusCode(booking.getStatus().getStatusName())
                .bookingStatusDescription(booking.getStatus().getDescription())
                .trainingSessions(trainingSessionResponses)
                .message("Booking cancelled successfully")
                .build();
    }

    @Override
    @Transactional(readOnly = true)
    public Booking getBookingById(Long bookingId) {
        return bookingRepository
                .findBookingById(bookingId)
                .orElseThrow(() -> new ApplicationException(ErrorConstant.BOOKING_NOT_FOUND));
    }

    @Override
    @Transactional(readOnly = true)
    public BookingResponse getBookingDetailById(Long bookingId) {
        Booking booking = bookingRepository
                .findBookingById(bookingId)
                .orElseThrow(() -> new ApplicationException(ErrorConstant.BOOKING_NOT_FOUND));

        // Initialize lazy collections within transaction to avoid LazyInitializationException
        // This ensures all data is loaded before the transaction ends and Jackson serializes
        if (booking.getDancer() != null) {
            Hibernate.initialize(booking.getDancer().getProfiles());
            Hibernate.initialize(booking.getDancer().getPerformances());
            if (booking.getDancer().getProfiles() != null) {
                booking.getDancer().getProfiles().forEach(profile -> {
                    // Access ElementCollection fields to force initialization
                    profile.getVideos().size(); // Force load videos collection
                    profile.getImages().size(); // Force load images collection
                    profile.getAchievements().size(); // Force load achievements collection
                    profile.getExperiences().size(); // Force load experiences collection
                });
            }
            if (booking.getDancer().getPerformances() != null) {
                booking.getDancer().getPerformances().forEach(performance -> {
                    performance.getVideos().size(); // Force load videos collection
                    performance.getImages().size(); // Force load images collection
                });
            }
        }

        // Initialize actItems collection for DANCER bookings
        if (booking.getActItems() != null) {
            Hibernate.initialize(booking.getActItems());
            booking.getActItems().forEach(actItem -> {
                if (actItem.getDanceType() != null) {
                    Hibernate.initialize(actItem.getDanceType());
                }
            });
        }

        // Map sang DTO trong transactional context để tránh LazyInitializationException
        BookingResponse response = BookingResponse.convert(booking);

        // Xác định provider (dancer/choreographer) để set cờ canAccept*
        User providerUser = null;
        if (booking.getDancer() != null && booking.getDancer().getUser() != null) {
            providerUser = booking.getDancer().getUser();
        } else if (booking.getChoreography() != null
                && booking.getChoreography().getUser() != null) {
            providerUser = booking.getChoreography().getUser();
        }

        if (providerUser != null) {
            boolean canAccept = bookingLimitService.canAcceptNewBooking(providerUser);
            response.setCanAcceptNewBooking(canAccept);
            response.setCanAcceptBooking(canAccept);
        }

        return response;
    }

    @Override
    public TotalPriceResponse getChoreographerBookingTotalPrice(ChoreographyBookingRequest request) {
        TotalPriceResponse totalPriceResponse = new TotalPriceResponse();
        Choreography choreography = choreographyRepository
                .findByUserId(request.getChoreographerId())
                .orElseThrow(() -> new ApplicationException(ErrorConstant.USER_NOT_FOUND));

        BigDecimal trainingTotal = BigDecimal.ZERO;
        if (request.getTrainingSessionRequests() != null
                && !request.getTrainingSessionRequests().isEmpty()) {
            Set<TrainingSessionResponse> sessions = new LinkedHashSet<>();

            List<TrainingSessionRequest> sortedRequests = request.getTrainingSessionRequests().stream()
                    .sorted(Comparator.comparing(TrainingSessionRequest::getScheduledTime))
                    .toList();

            LocalDateTime now = LocalDateTime.now(DateTimeUtils.VN_ZONE);
            String bookingNature = request.getBookingNature() != null
                    ? request.getBookingNature().toUpperCase()
                    : null;

            // Validation theo bookingNature cho buổi tập đầu tiên
            if (!sortedRequests.isEmpty()) {
                TrainingSessionRequest firstSession = sortedRequests.get(0);
                LocalDateTime firstSessionTime = firstSession.getScheduledTime();

                if (bookingNature != null) {
                    if ("URGENT".equals(bookingNature)) {
                        // URGENT: buổi tập gần nhất phải bắt đầu sau ít nhất 16 tiếng nhưng không quá 48 tiếng
                        LocalDateTime minTime = now.plusHours(16);
                        LocalDateTime maxTime = now.plusHours(48);
                        if (firstSessionTime.isBefore(minTime)) {
                            throw new ApplicationException(ErrorConstant.TRAINING_SESSION_URGENT_MIN);
                        }
                        if (firstSessionTime.isAfter(maxTime)) {
                            throw new ApplicationException(ErrorConstant.TRAINING_SESSION_URGENT_MAX);
                        }
                    } else if ("STANDARD".equals(bookingNature)) {
                        // STANDARD: buổi tập gần nhất phải bắt đầu sau ít nhất 1 tuần
                        LocalDateTime minTime = now.plusWeeks(1);
                        if (firstSessionTime.isBefore(minTime)) {
                            throw new ApplicationException(ErrorConstant.TRAINING_SESSION_TOO_SOON_STANDARD);
                        }
                    }
                } else {
                    // Default: Session phải diễn ra sau ít nhất 48 giờ kể từ thời điểm đặt đơn
                    if (firstSessionTime.isBefore(now.plusHours(48))) {
                        throw new ApplicationException(ErrorConstant.TRAINING_SESSION_TOO_SOON);
                    }
                }
            }

            // Validation: Kiểm tra khoảng cách giữa các buổi tập không quá 1 tuần
            for (int i = 0; i < sortedRequests.size() - 1; i++) {
                LocalDateTime currentSessionTime = sortedRequests.get(i).getScheduledTime();
                LocalDateTime nextSessionTime = sortedRequests.get(i + 1).getScheduledTime();
                long daysBetween = java.time.Duration.between(currentSessionTime, nextSessionTime)
                        .toDays();
                if (daysBetween > 7) {
                    throw new ApplicationException(ErrorConstant.INVALID_TIME_RANGE);
                }
            }

            for (TrainingSessionRequest req : sortedRequests) {
                BigDecimal durationHours = BigDecimal.valueOf(req.getDurationMinutes())
                        .divide(BigDecimal.valueOf(60), 2, RoundingMode.HALF_UP);
                trainingTotal = trainingTotal.add(choreography.getPrice().multiply(durationHours));
                TrainingSessionResponse session = TrainingSessionResponse.builder()
                        .scheduledTime(DateTimeUtils.format(req.getScheduledTime()))
                        .durationMinutes(req.getDurationMinutes())
                        .totalPrice(choreography.getPrice().multiply(durationHours))
                        .endTime(DateTimeUtils.format(req.getScheduledTime().plusMinutes(req.getDurationMinutes())))
                        .build();
                sessions.add(session);
            }
            totalPriceResponse.setTrainingSessions(sessions);
        }
        BigDecimal serviceTotal = BigDecimal.ZERO;
        if (request.getBookingExtraServiceRequests() != null
                && !request.getBookingExtraServiceRequests().isEmpty()) {
            Set<ExtraServiceResponse> extraServices = new LinkedHashSet<>();
            boolean hasStudioPackage = false;

            for (BookingExtraServiceRequest req : request.getBookingExtraServiceRequests()) {
                ExtraService extra = extraServiceRepository
                        .findById(req.getExtraServiceId())
                        .orElseThrow(() -> new ApplicationException(ErrorConstant.EXTRA_SERVICE_NOT_FOUND));
                if (extra.getName().toLowerCase().contains("phòng tập")) {
                    hasStudioPackage = true;
                }
                BigDecimal extraCost = extra.getPrice().multiply(BigDecimal.valueOf(req.getQuantity()));
                serviceTotal = serviceTotal.add(extraCost);
                ExtraServiceResponse service = ExtraServiceResponse.builder()
                        .price(extra.getPrice())
                        .name(extra.getName())
                        .description(extra.getDescription())
                        .quantity(req.getQuantity())
                        .build();
                extraServices.add(service);
            }
            totalPriceResponse.setExtraServices(extraServices);
            if (hasStudioPackage) {
                // Nếu người dùng chọn gói tập tại phòng → không được nhập location
                if (request.getLocation() != null && !request.getLocation().isBlank()) {
                    throw new ApplicationException(ErrorConstant.EXTRA_SERVICE_LOCATION);
                }
            } else {
                // Nếu không chọn gói tập tại phòng → location bắt buộc
                if (request.getLocation() == null || request.getLocation().isBlank()) {
                    throw new ApplicationException(ErrorConstant.LOCATION_IS_NOT_NULL);
                }
            }
        }
        trainingTotal = trainingTotal.add(serviceTotal);

        // ====== Tính thêm 50% nếu booking URGENT ======
        BigDecimal finalTotalPrice = trainingTotal;
        if (request.getBookingNature() != null && "URGENT".equals(request.getBookingNature())) {
            BigDecimal urgentSurcharge = trainingTotal.multiply(new BigDecimal("0.5")); // 50% phụ phí
            finalTotalPrice = trainingTotal.add(urgentSurcharge); // Tổng giá = giá gốc + 50%
        }
        // ====== Tính suggestedPrice và platform fee ======
        // Logic: Khi customer trả suggestedPrice, platformFee = 20% của suggestedPrice
        // Vậy: suggestedPrice = finalTotalPrice / 0.8 = finalTotalPrice × 1.25
        BigDecimal suggestedPrice = finalTotalPrice.divide(new BigDecimal("0.8"), 2, RoundingMode.HALF_UP);
        
        // Platform fee = 20% của suggestedPrice
        BigDecimal platformFee = platformFeeService.calculatePlatformFee(suggestedPrice);
        
        // BasePrice = suggestedPrice - platformFee (số tiền provider sẽ nhận)
        BigDecimal basePrice = suggestedPrice.subtract(platformFee);
        
        totalPriceResponse.setTotalPrice(finalTotalPrice);
        totalPriceResponse.setPricePerHour(choreography.getPrice());
        totalPriceResponse.setBasePrice(basePrice); // Base price = suggestedPrice - platformFee (tiền provider nhận)
        totalPriceResponse.setPlatformFee(platformFee); // Phí nền tảng = 20% của suggestedPrice
        totalPriceResponse.setSuggestedPrice(suggestedPrice); // Giá gợi ý = finalTotalPrice × 1.25
        totalPriceResponse.setProviderAmount(basePrice); // Số tiền provider nhận = basePrice
        totalPriceResponse.setExtraServicesTotal(serviceTotal);

        return totalPriceResponse;
    }

    @Override
    public TotalPriceResponse getDancerBookingTotalPrice(DancerBookingPriceRequest request) {
        // Fetch dancer
        Dancer dancer = dancerRepository
                .findDancerDetailById(request.getDancerId())
                .orElseThrow(() -> new ApplicationException(ErrorConstant.DANCER_NOT_FOUND));

        // Kết hợp bookingDate + startTime/endTime thành LocalDateTime
        java.time.LocalDateTime startDateTime = request.getBookingDate().atTime(request.getStartTime());
        java.time.LocalDateTime endDateTime = request.getBookingDate().atTime(request.getEndTime());

        // Nếu endTime < startTime, có thể là qua ngày hôm sau
        if (request.getEndTime().isBefore(request.getStartTime())) {
            endDateTime = request.getBookingDate().plusDays(1).atTime(request.getEndTime());
        }

        // Validation theo bookingNature
        LocalDateTime now = LocalDateTime.now(DateTimeUtils.VN_ZONE);
        String bookingNature =
                request.getBookingNature() != null ? request.getBookingNature().toUpperCase() : null;

        if (bookingNature != null) {
            if ("URGENT".equals(bookingNature)) {
                // URGENT: phải đặt trước 16 tiếng khi bắt đầu buổi diễn
                LocalDateTime minTime = now.plusHours(16);
                LocalDateTime maxTime = now.plusHours(48);
                if (startDateTime.isBefore(minTime)) {
                    throw new ApplicationException(ErrorConstant.SHOW_URGENT_MIN);
                }
                if (startDateTime.isAfter(maxTime)) {
                    throw new ApplicationException(ErrorConstant.SHOW_URGENT_MAX);
                }
            } else if ("STANDARD".equals(bookingNature)) {
                // STANDARD: chỉ được đặt sau 1 tuần kể từ thời điểm hiện tại
                LocalDateTime minStartTime = now.plusWeeks(1);
                if (startDateTime.isBefore(minStartTime)) {
                    throw new ApplicationException(ErrorConstant.SHOW_STANDARD_MIN);
                }
            }
        }

        // Convert LocalDateTime sang Instant (sử dụng VN timezone để nhất quán)
        Instant startInstant = startDateTime.atZone(DateTimeUtils.VN_ZONE).toInstant();
        Instant endInstant = endDateTime.atZone(DateTimeUtils.VN_ZONE).toInstant();

        // Tính giá theo thời gian
        // Công thức: (Giá 1 người/giờ × Số lượng người) × Số giờ thuê
        BigDecimal dancerPrice = dancer.getPrice() != null ? dancer.getPrice() : BigDecimal.ZERO;
        Integer numberOfPeople = request.getNumberOfPeople() != null ? request.getNumberOfPeople() : 1;
        long durationMinutes =
                java.time.Duration.between(startInstant, endInstant).toMinutes();
        BigDecimal durationHours =
                BigDecimal.valueOf(durationMinutes).divide(BigDecimal.valueOf(60), 2, RoundingMode.HALF_UP);
        // Nhân với số lượng người: giá/người/giờ × số người × số giờ
        BigDecimal bookingTotal =
                dancerPrice.multiply(BigDecimal.valueOf(numberOfPeople)).multiply(durationHours);

        // Xử lý Extra Services
        BigDecimal serviceTotal = BigDecimal.ZERO;
        Set<ExtraServiceResponse> extraServices = new LinkedHashSet<>();
        if (request.getBookingExtraServiceRequests() != null
                && !request.getBookingExtraServiceRequests().isEmpty()) {
            for (BookingExtraServiceRequest req : request.getBookingExtraServiceRequests()) {
                ExtraService extra = extraServiceRepository
                        .findById(req.getExtraServiceId())
                        .orElseThrow(() -> new ApplicationException(ErrorConstant.EXTRA_SERVICE_NOT_FOUND));
                BigDecimal extraCost = extra.getPrice().multiply(BigDecimal.valueOf(req.getQuantity()));
                serviceTotal = serviceTotal.add(extraCost);

                ExtraServiceResponse service = ExtraServiceResponse.builder()
                        .price(extra.getPrice())
                        .name(extra.getName())
                        .description(extra.getDescription())
                        .quantity(req.getQuantity())
                        .build();
                extraServices.add(service);
            }
        }

        // ====== Tính tổng tiền KHÁCH PHẢI TRẢ (đã bao gồm dịch vụ, CHƯA trừ phí nền tảng) ======
        BigDecimal totalPrice = bookingTotal.add(serviceTotal); // ví dụ: 6_000_000

        // ====== Tính thêm 50% nếu booking URGENT ======
        if (bookingNature != null && "URGENT".equals(bookingNature)) {
            BigDecimal urgentSurcharge = totalPrice.multiply(new BigDecimal("0.5")); // 50% phụ phí
            totalPrice = totalPrice.add(urgentSurcharge); // Tổng giá = giá gốc + 50%
        }

        // ====== Tính suggestedPrice và platform fee ======
        // Logic: Khi customer trả suggestedPrice, platformFee = 20% của suggestedPrice
        // Vậy: suggestedPrice = totalPrice + platformFee = totalPrice + (suggestedPrice × 20%)
        // Giải phương trình: suggestedPrice = totalPrice / 0.8 = totalPrice × 1.25
        BigDecimal suggestedPrice = totalPrice.divide(new BigDecimal("0.8"), 2, RoundingMode.HALF_UP);
        
        // Platform fee = 20% của suggestedPrice (tổng tiền customer sẽ trả)
        BigDecimal platformFee = platformFeeService.calculatePlatformFee(suggestedPrice);
        
        // BasePrice = suggestedPrice - platformFee (số tiền provider sẽ nhận)
        BigDecimal basePrice = suggestedPrice.subtract(platformFee);
        
        // ProviderAmount = basePrice (vì basePrice đã = suggestedPrice - platformFee)
        BigDecimal providerAmount = basePrice;

        TotalPriceResponse totalPriceResponse = new TotalPriceResponse();
        totalPriceResponse.setTotalPrice(
                totalPrice); // Tổng bill khách phải trả (bao gồm booking + extra services, chưa trừ platform fee)
        totalPriceResponse.setPricePerHour(dancerPrice);
        totalPriceResponse.setDurationHours(durationHours);
        totalPriceResponse.setBasePrice(basePrice); // Base price = suggestedPrice - platformFee (tiền provider nhận)
        totalPriceResponse.setExtraServicesTotal(serviceTotal); // Tổng giá extra services
        totalPriceResponse.setPlatformFee(platformFee); // Phí nền tảng = 20% của suggestedPrice
        totalPriceResponse.setSuggestedPrice(suggestedPrice); // Giá gợi ý = totalPrice × 1.2
        totalPriceResponse.setProviderAmount(providerAmount); // Số tiền provider nhận = basePrice
        totalPriceResponse.setExtraServices(extraServices);

        return totalPriceResponse;
    }

    @Override
    @Transactional(readOnly = true)
    public BookingQrCodeResponse generateQrCodeForWorkCompletion(Long bookingId) {
        // Lấy user hiện tại
        String userUUID = SecurityContextHolder.getContext().getAuthentication().getName();
        User customer = bookingRepository
                .findBookingById(bookingId)
                .map(Booking::getCustomer)
                .orElseThrow(() -> new ApplicationException(ErrorConstant.BOOKING_NOT_FOUND));

        // Kiểm tra quyền sở hữu booking
        if (!customer.getUserUUID().equals(userUUID)) {
            throw new ApplicationException(ErrorConstant.UNAUTHORIZED);
        }

        // Tạo QR code
        String qrCodeData = qrCodeService.generateBookingQr(bookingId);

        return BookingQrCodeResponse.builder()
                .bookingId(bookingId)
                .qrCodeData(qrCodeData)
                .message("QR code đã được tạo thành công")
                .build();
    }

    @Override
    @Transactional
    public BookingConfirmCompletionResponse confirmBookingCompletion(BookingConfirmCompletionRequest request) {
        // Lấy user hiện tại
        String userUUID = SecurityContextHolder.getContext().getAuthentication().getName();
        User customer = bookingRepository
                .findBookingById(request.getBookingId())
                .map(Booking::getCustomer)
                .orElseThrow(() -> new ApplicationException(ErrorConstant.BOOKING_NOT_FOUND));

        // Kiểm tra quyền sở hữu booking
        if (!customer.getUserUUID().equals(userUUID)) {
            throw new ApplicationException(ErrorConstant.UNAUTHORIZED);
        }

        // Lấy booking
        Booking booking = bookingRepository
                .findBookingById(request.getBookingId())
                .orElseThrow(() -> new ApplicationException(ErrorConstant.BOOKING_NOT_FOUND));

        // Kiểm tra trạng thái booking phải là BOOKING_WORK_DONE
        if (!StatusEnum.BOOKING_WORK_DONE.getName().equals(booking.getStatus().getStatusName())) {
            throw new ApplicationException(ErrorConstant.BOOKING_STATUS_INVALID);
        }

        // Chuyển trạng thái booking thành COMPLETE
        Status completeStatus = statusHelperService.get(StatusEnum.BOOKING_COMPLETE);
        booking.setStatus(completeStatus);

        // Trả trạng thái crew về ACTIVE
        releaseCrewToActive(booking);

        // ====== Xử lý chuyển tiền khi booking hoàn thành ======
        // Validate đầy đủ các field cần thiết trước khi payout
        if (booking.getDancer() != null
                && booking.getPrice() != null
                && booking.getBasePrice() != null
                && booking.getPlatformFee() != null) {
            // Dancer booking
            bookingPayoutService.payDancerForBooking(booking);
        } else if (booking.getChoreography() != null
                && booking.getPrice() != null
                && booking.getBasePrice() != null
                && booking.getPlatformFee() != null) {
            // Choreographer booking
            bookingPayoutService.payChoreographerForBooking(booking);
        }

        // ============================================================
        // FE NOTE: Job Post Lifecycle khi Booking Complete
        // ============================================================
        // Nếu booking này được tạo từ Job Post (booking.getJobPost() != null):
        // - Job Post sẽ GIỮ NGUYÊN status CLOSED (đã đóng từ khi accept application)
        // - Job Post không thay đổi status khi booking complete
        // - Lý do: Giữ lịch sử rõ ràng, một job post chỉ accept một lần
        // ============================================================

        // Lưu booking
        bookingRepository.save(booking);

        String targetUserUUID = booking.getCustomer().getUserUUID();
        applicationEventPublisher.publishEvent(new NotificationEvent(
                this,
                targetUserUUID,
                BOOKING_COMPLETED,
                NotificationMapper.bookingCompleted(booking.getId(), targetUserUUID)));

        return BookingConfirmCompletionResponse.builder()
                .bookingId(booking.getId())
                .statusCode(completeStatus.getStatusName())
                .statusName(completeStatus.getDescription())
                .message("Xác nhận hoàn thành booking thành công")
                .build();
    }

    /**
     * Release crew assignments sau khi booking kết thúc/hủy.
     * ✅ Kiểm tra < 3 booking trước khi set crew status ACTIVE
     */
    private void releaseCrewToActive(Booking booking) {
        // Lấy tất cả assignments của booking
        List<BookingCrewAssignment> assignments =
                bookingCrewAssignmentRepository.findByBookingIdWithDetails(booking.getId());

        if (assignments.isEmpty()) {
            return;
        }

        Status completedStatus = statusHelperService.get(StatusEnum.BOOKING_COMPLETE);

        // Update assignment status thành COMPLETED
        for (BookingCrewAssignment assignment : assignments) {
            assignment.setStatus(completedStatus);

            // ✅ Cập nhật work status của crew dựa trên số booking còn lại
            CrewDanceGroup crew = assignment.getCrew();
            if (crew != null) {
                long activeBookingCount = crewAvailabilityService.countActiveBookings(crew.getId());
                // Trừ 1 vì booking này đang complete
                long remainingBookings = activeBookingCount > 0 ? activeBookingCount - 1 : 0;
                updateCrewWorkStatus(crew, remainingBookings);
                log.info(
                        "Release crew: Crew ID {} work status updated (remaining active bookings: {})",
                        crew.getId(),
                        remainingBookings);
            }
        }

        bookingCrewAssignmentRepository.saveAll(assignments);
    }

    /**
     * ✅ Helper method: Cập nhật work status của crew dựa trên số booking active
     */
    private void updateCrewWorkStatus(CrewDanceGroup crew, long activeBookingCount) {
        Status newWorkStatus;
        if (activeBookingCount == 0) {
            newWorkStatus = statusHelperService.get(StatusEnum.DANCE_CREW_AVAILABLE);
        } else if (activeBookingCount < 3) {
            newWorkStatus = statusHelperService.get(StatusEnum.DANCE_CREW_BUSY);
        } else {
            newWorkStatus = statusHelperService.get(StatusEnum.DANCE_CREW_FULL);
        }
        crew.setWorkStatus(newWorkStatus);
    }

    @Override
    @Transactional
    public BookingResponse updateDancerBooking(Long bookingId, DancerBookingUpdateRequest request) {
        // Validate booking
        Booking booking = bookingRepository
                .findBookingById(bookingId)
                .orElseThrow(() -> new ApplicationException(ErrorConstant.BOOKING_NOT_FOUND));

        // Validate: booking phải là dancer booking
        if (booking.getDancer() == null) {
            throw new ApplicationException(ErrorConstant.INVALID_STATUS);
        }

        // Validate: booking phải ở trạng thái PENDING và chưa thanh toán
        if (!StatusEnum.BOOKING_PENDING.getName().equals(booking.getStatus().getStatusName())) {
            throw new ApplicationException(ErrorConstant.BOOKING_STATUS_INVALID);
        }
        if (booking.getIsPaid() != null && booking.getIsPaid()) {
            throw new ApplicationException(ErrorConstant.INVALID_STATUS); // Đã thanh toán, không thể update
        }

        // Validate quyền: chỉ customer owner mới update được
        User currentUser = authService.getCurrentUser();
        if (!booking.getCustomer().getId().equals(currentUser.getId())) {
            throw new ApplicationException(ErrorConstant.ACCESS_DENIED_);
        }

        // Update các field nếu được gửi
        if (request.getLocation() != null) {
            booking.setAddress(request.getLocation());
        }
        if (request.getDetail() != null) {
            booking.setDetail(request.getDetail());
        }
        if (request.getNumberOfPeople() != null) {
            booking.setNumberOfTeamMember(request.getNumberOfPeople());
        }
        if (request.getBookingDate() != null && request.getStartTime() != null && request.getEndTime() != null) {
            java.time.LocalDateTime startDateTime = request.getBookingDate().atTime(request.getStartTime());
            java.time.LocalDateTime endDateTime = request.getBookingDate().atTime(request.getEndTime());
            Instant startInstant = startDateTime.atZone(DateTimeUtils.VN_ZONE).toInstant();
            Instant endInstant = endDateTime.atZone(DateTimeUtils.VN_ZONE).toInstant();
            booking.setPerformanceDate(request.getBookingDate());
            booking.setStartTime(startInstant);
            booking.setEndTime(endInstant);
        }
        if (request.getCallTime() != null) {
            booking.setCallTime(
                    request.getCallTime().atZone(DateTimeUtils.VN_ZONE).toInstant());
        }
        if (request.getBookingNature() != null) {
            booking.setBookingNature(request.getBookingNature().toUpperCase());
        }
        if (request.getGoalId() != null) {
            BookingGoal goal = bookingGoalRepository
                    .findById(request.getGoalId())
                    .orElseThrow(() -> new ApplicationException(ErrorConstant.EXTRA_SERVICE_NOT_FOUND));
            booking.setGoal(goal);
        }

        // Update actItems nếu được gửi
        if (request.getActItems() != null && !request.getActItems().isEmpty()) {
            // Xóa actItems cũ
            booking.getActItems().clear();
            // Thêm actItems mới
            Set<BookingActItem> newActItems = new LinkedHashSet<>();
            int totalDuration = 0;
            for (int i = 0; i < request.getActItems().size(); i++) {
                ActItemRequest actReq = request.getActItems().get(i);
                DanceType danceType = danceTypeRepository
                        .findById(actReq.getDanceTypeId())
                        .orElseThrow(() -> new ApplicationException(ErrorConstant.DANCE_TYPE_NOT_FOUND));
                BookingActItem actItem = BookingActItem.builder()
                        .booking(booking)
                        .danceType(danceType)
                        .songName(actReq.getSongName())
                        .durationMinutes(actReq.getDurationMinutes())
                        .description(actReq.getDescription())
                        .referenceLink(actReq.getReferenceLink())
                        .orderIndex(actReq.getOrderIndex() != null ? actReq.getOrderIndex() : i + 1)
                        .build();
                newActItems.add(actItem);
                totalDuration += actReq.getDurationMinutes() != null ? actReq.getDurationMinutes() : 0;
            }
            booking.setActItems(newActItems);
            booking.setPerformanceDurationMinutes(totalDuration);
        }

        // Update extra services nếu được gửi
        if (request.getBookingExtraServiceRequests() != null) {
            booking.getBookingExtraServices().clear();
            if (!request.getBookingExtraServiceRequests().isEmpty()) {
                Set<BookingExtraService> extraServices = new HashSet<>();
                for (BookingExtraServiceRequest req : request.getBookingExtraServiceRequests()) {
                    ExtraService extra = extraServiceRepository
                            .findById(req.getExtraServiceId())
                            .orElseThrow(() -> new ApplicationException(ErrorConstant.EXTRA_SERVICE_NOT_FOUND));
                    BookingExtraService service = new BookingExtraService();
                    service.setBooking(booking);
                    service.setExtraService(extra);
                    service.setQuantity(req.getQuantity());
                    service.setStatus(statusHelperService.get(StatusEnum.ACTIVE));
                    extraServices.add(service);
                }
                booking.setBookingExtraServices(extraServices);
            }
        }

        // Tính lại suggestedPrice dựa trên thông tin mới
        BigDecimal dancerPrice =
                booking.getDancer().getPrice() != null ? booking.getDancer().getPrice() : BigDecimal.ZERO;
        Integer numberOfPeople = booking.getNumberOfTeamMember() != null ? booking.getNumberOfTeamMember() : 1;
        long durationMinutes = booking.getStartTime() != null && booking.getEndTime() != null
                ? java.time.Duration.between(booking.getStartTime(), booking.getEndTime())
                        .toMinutes()
                : 0;
        BigDecimal durationHours =
                BigDecimal.valueOf(durationMinutes).divide(BigDecimal.valueOf(60), 2, RoundingMode.HALF_UP);
        BigDecimal bookingTotal =
                dancerPrice.multiply(BigDecimal.valueOf(numberOfPeople)).multiply(durationHours);

        BigDecimal serviceTotal = BigDecimal.ZERO;
        if (booking.getBookingExtraServices() != null
                && !booking.getBookingExtraServices().isEmpty()) {
            for (BookingExtraService extra : booking.getBookingExtraServices()) {
                BigDecimal extraCost =
                        extra.getExtraService().getPrice().multiply(BigDecimal.valueOf(extra.getQuantity()));
                serviceTotal = serviceTotal.add(extraCost);
            }
        }

        BigDecimal basePrice = bookingTotal.add(serviceTotal);
        if (booking.getBookingNature() != null && "URGENT".equals(booking.getBookingNature())) {
            BigDecimal urgentSurcharge = basePrice.multiply(new BigDecimal("0.5"));
            basePrice = basePrice.add(urgentSurcharge);
        }

        BigDecimal platformFee = platformFeeService.calculatePlatformFee(basePrice);
        BigDecimal suggestedPrice = basePrice.add(platformFee);
        booking.setSuggestedPrice(suggestedPrice);

        // Update customerPrice nếu được gửi
        if (request.getCustomerPrice() != null) {
            BigDecimal customerPrice = request.getCustomerPrice();
            // Platform fee = 20% của customerPrice (KHÔNG phải 20% của basePrice)
            BigDecimal customerPlatformFee = platformFeeService.calculatePlatformFee(customerPrice);
            // BasePrice = customerPrice - platformFee (số tiền provider sẽ nhận)
            BigDecimal customerBasePrice = customerPrice.subtract(customerPlatformFee);
            booking.setCustomerPrice(customerPrice);
            booking.setPrice(customerPrice);
            booking.setBasePrice(customerBasePrice);
            booking.setPlatformFee(customerPlatformFee);
        }

        bookingRepository.save(booking);

        // Gửi notification cho Dancer
        if (booking.getDancer() != null && booking.getDancer().getUser() != null) {
            String dancerUUID = booking.getDancer().getUser().getUserUUID();
            applicationEventPublisher.publishEvent(new NotificationEvent(
                    this,
                    dancerUUID,
                    BOOKING_UPDATED,
                    NotificationMapper.bookingUpdatedForDancer(booking.getId(), dancerUUID)));
        }

        log.info("Customer updated booking {}", bookingId);
        return BookingResponse.convert(booking);
    }

    @Override
    @Transactional
    public BookingResponse payBooking(BookingPaymentRequest request) {
        // Validate booking
        Booking booking = bookingRepository
                .findBookingById(request.getBookingId())
                .orElseThrow(() -> new ApplicationException(ErrorConstant.BOOKING_NOT_FOUND));

        // Validate: booking phải ở trạng thái PENDING và chưa thanh toán
        if (!StatusEnum.BOOKING_PENDING.getName().equals(booking.getStatus().getStatusName())) {
            throw new ApplicationException(ErrorConstant.BOOKING_STATUS_INVALID);
        }
        if (booking.getIsPaid() != null && booking.getIsPaid()) {
            throw new ApplicationException(ErrorConstant.INVALID_STATUS); // Đã thanh toán rồi
        }

        // Validate quyền: chỉ customer owner mới thanh toán được
        User currentUser = authService.getCurrentUser();
        if (!booking.getCustomer().getId().equals(currentUser.getId())) {
            throw new ApplicationException(ErrorConstant.ACCESS_DENIED_);
        }

        // Validate customerPrice phải có
        if (booking.getCustomerPrice() == null) {
            throw new ApplicationException(ErrorConstant.INVALID_STATUS); // customerPrice bắt buộc
        }

        BigDecimal customerPrice = booking.getCustomerPrice();

        // Kiểm tra số dư ví
        Wallet wallet = booking.getCustomer().getWallet();
        if (wallet.getBalance().compareTo(customerPrice) < 0) {
            throw new ApplicationException(ErrorConstant.INSUFFICIENT_BALLANCE);
        }

        // Trừ tiền từ ví
        wallet.setBalance(wallet.getBalance().subtract(customerPrice));

        // Tạo WalletTransaction HOLDING
        Status holdStatus = statusHelperService.get(StatusEnum.WALLET_STATUS_BOOKING_HOLDING);
        WalletTransaction holdTransaction = WalletTransaction.builder()
                .wallet(wallet)
                .booking(booking)
                .type(WalletTransactionType.HOLDING)
                .amount(customerPrice)
                .description("Giữ tiền đơn hàng dancer (tổng bill đã bao gồm platform fee)")
                .status(holdStatus)
                .build();
        walletTransactionRepository.save(holdTransaction);

        // Tạo BookingTransaction
        BookingTransaction bookingTransaction = BookingTransaction.builder()
                .booking(booking)
                .price(customerPrice)
                .type("Đơn hàng đã thanh toán tiền đang chờ xác nhận của dancer")
                .status(statusHelperService.get(StatusEnum.BOOKING_TRANSACTION_PENDING))
                .build();
        booking.getBookingTransactions().add(bookingTransaction);

        // Cập nhật booking
        booking.setIsPaid(true);
        booking.setPaidAt(Instant.now());
        bookingRepository.save(booking);

        // Gửi notification cho Dancer
        if (booking.getDancer() != null && booking.getDancer().getUser() != null) {
            String dancerUUID = booking.getDancer().getUser().getUserUUID();
            applicationEventPublisher.publishEvent(new NotificationEvent(
                    this,
                    dancerUUID,
                    BOOKING_PAID,
                    NotificationMapper.bookingPaidForDancer(booking.getId(), dancerUUID)));
        }

        log.info("Customer paid booking {} with amount {}", booking.getId(), customerPrice);
        return BookingResponse.convert(booking);
    }

    @Override
    @Transactional
    public BookingResponse rejectDancerBooking(DancerBookingRejectRequest request) {
        // Validate booking
        Booking booking = bookingRepository
                .findBookingById(request.getBookingId())
                .orElseThrow(() -> new ApplicationException(ErrorConstant.BOOKING_NOT_FOUND));

        // Validate: booking phải là dancer booking
        if (booking.getDancer() == null) {
            throw new ApplicationException(ErrorConstant.INVALID_STATUS);
        }

        // Validate: booking phải ở trạng thái PENDING
        if (!StatusEnum.BOOKING_PENDING.getName().equals(booking.getStatus().getStatusName())) {
            throw new ApplicationException(ErrorConstant.BOOKING_STATUS_INVALID);
        }

        // Validate quyền: chỉ dancer owner mới reject được
        User currentUser = authService.getCurrentUser();
        Long dancerUserId = booking.getDancer().getUser() != null
                ? booking.getDancer().getUser().getId()
                : null;
        if (dancerUserId == null || !dancerUserId.equals(currentUser.getId())) {
            throw new ApplicationException(ErrorConstant.ACCESS_DENIED_);
        }

        // Nếu đã thanh toán, refund 100%
        if (booking.getIsPaid() != null && booking.getIsPaid() && booking.getCustomerPrice() != null) {
            Wallet customerWallet = booking.getCustomer().getWallet();
            BigDecimal refundAmount = booking.getCustomerPrice();

            // Cộng tiền lại vào wallet
            customerWallet.setBalance(customerWallet.getBalance().add(refundAmount));
            walletRepository.save(customerWallet);

            // Tạo WalletTransaction REFUND
            Status refundStatus = statusHelperService.get(StatusEnum.WALLET_STATUS_BOOKING_HOLDING);
            WalletTransaction refundTransaction = WalletTransaction.builder()
                    .wallet(customerWallet)
                    .booking(booking)
                    .type(WalletTransactionType.REFUND)
                    .amount(refundAmount)
                    .description("Hoàn tiền do Dancer reject booking: " + refundAmount + " VNĐ")
                    .status(refundStatus)
                    .build();
            walletTransactionRepository.save(refundTransaction);

            log.info("Refunded {} VNĐ to customer for rejected booking {}", refundAmount, booking.getId());
        }

        // Cập nhật status sang CANCELLED
        Status cancelledStatus = statusHelperService.get(StatusEnum.BOOKING_CANCELLED);
        booking.setStatus(cancelledStatus);
        bookingRepository.save(booking);

        // Gửi notification cho Customer
        String customerUUID = booking.getCustomer().getUserUUID();
        applicationEventPublisher.publishEvent(new NotificationEvent(
                this,
                customerUUID,
                BOOKING_REJECTED,
                NotificationMapper.bookingRejectedForCustomer(booking.getId(), customerUUID)));

        log.info("Dancer rejected booking {}", booking.getId());
        return BookingResponse.convert(booking);
    }
}
