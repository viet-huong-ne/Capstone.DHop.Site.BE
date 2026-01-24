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

        List<BookingFeedback> feedbacks = bookingRepository.findFeedbacksByBookingIds(bookingIds);
        List<TrainingSession> sessions = bookingRepository.findSessionsByBookingIds(bookingIds);
        List<BookingCrewAssignment> crewAssignments = bookingRepository.findCrewAssignmentsByBookingIds(bookingIds);
        List<BookingExtraService> extraServices = bookingRepository.findExtraServicesByBookingIds(bookingIds);

        Map<Long, List<BookingFeedback>> feedbacksMap = feedbacks.stream()
                .collect(Collectors.groupingBy(bf -> bf.getBooking().getId()));

        Map<Long, List<TrainingSession>> sessionsMap = sessions.stream()
                .collect(Collectors.groupingBy(ts -> ts.getBooking().getId()));

        Map<Long, List<BookingCrewAssignment>> crewMap = crewAssignments.stream()
                .collect(Collectors.groupingBy(cd -> cd.getBooking().getId()));

        Map<Long, List<BookingExtraService>> servicesMap = extraServices.stream()
                .collect(Collectors.groupingBy(be -> be.getBooking().getId()));

        for (Booking booking : bookings) {
            Long bookingId = booking.getId();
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
        log.info("Accepting dancer booking - BookingId: {}, CrewIds: {}", request.getBookingId(), request.getCrewIds());

        try {
            Booking booking = bookingRepository
                    .findBookingById(request.getBookingId())
                    .orElseThrow(() -> new ApplicationException(ErrorConstant.BOOKING_NOT_FOUND));

            if (booking.getDancer() == null) {
                log.error("Booking is not dancer booking - BookingId: {}", request.getBookingId());
                throw new ApplicationException(ErrorConstant.BOOKING_NOT_DANCER_BOOKING);
            }

            if (!StatusEnum.BOOKING_PENDING.getName().equals(booking.getStatus().getStatusName())) {
                log.warn(
                        "Booking status invalid for accept - BookingId: {}, Status: {}",
                        request.getBookingId(),
                        booking.getStatus().getStatusName());
                throw new ApplicationException(ErrorConstant.BOOKING_STATUS_INVALID);
            }

            if (booking.getIsPaid() == null || !booking.getIsPaid()) {
                log.warn("Booking not paid - BookingId: {}, IsPaid: {}", request.getBookingId(), booking.getIsPaid());
                throw new ApplicationException(ErrorConstant.BOOKING_NOT_PAID);
            }

            User currentUser = authService.getCurrentUser();
            Long dancerUserId = booking.getDancer().getUser() != null
                    ? booking.getDancer().getUser().getId()
                    : null;
            if (dancerUserId == null || !dancerUserId.equals(currentUser.getId())) {
                log.warn(
                        "Access denied - BookingId: {}, DancerId: {}, CurrentUserId: {}",
                        request.getBookingId(),
                        dancerUserId,
                        currentUser.getId());
                throw new ApplicationException(ErrorConstant.ACCESS_DENIED_);
            }

            if (!bookingLimitService.canAcceptNewBooking(currentUser)) {
                log.warn(
                        "Booking limit exceeded - BookingId: {}, DancerId: {}",
                        request.getBookingId(),
                        currentUser.getId());
                throw new ApplicationException(ErrorConstant.BOOKING_LIMIT_EXCEEDED);
            }

            if (booking.getStartTime() != null) {
                LocalDateTime now = DateTimeUtils.getCurrentDateTime();
                LocalDateTime startTime = DateTimeUtils.toLocalDateTime(booking.getStartTime());
                String bookingNature = booking.getBookingNature() != null
                        ? booking.getBookingNature().toUpperCase()
                        : null;

                if (bookingNature != null) {
                    if ("URGENT".equals(bookingNature)) {
                        LocalDateTime minStartTime = now.plusHours(16);
                        LocalDateTime maxStartTime = now.plusHours(48);
                        if (startTime.isBefore(minStartTime)) {
                            throw new ApplicationException(ErrorConstant.TRAINING_SESSION_TOO_SOON);
                        }
                        if (startTime.isAfter(maxStartTime)) {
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

            if (request.getCrewIds() == null || request.getCrewIds().isEmpty()) {
                throw new ApplicationException(ErrorConstant.CREW_MEMBER_NOT_NULL);
            }
            if (request.getCrewIds().size() != booking.getNumberOfTeamMember()) {
                throw new ApplicationException(ErrorConstant.CREW_MEMBERS_IS_NOT_EQUAL_WITH_BOOKING);
            }

            Set<Long> seenCrewIds = new HashSet<>();
            List<BookingCrewAssignment> assignments = new ArrayList<>();

            for (Long crewId : request.getCrewIds()) {
                if (crewId == null) {
                    throw new ApplicationException(ErrorConstant.ID_NOT_NULL);
                }

                if (!seenCrewIds.add(crewId)) {
                    throw new ApplicationException(ErrorConstant.DUPLICATE_CREW_MEMBER_SELECTION);
                }

                CrewDanceGroup crew = crewDanceGroupRepository
                        .findByCrewId(crewId)
                        .orElseThrow(() -> new ApplicationException(ErrorConstant.CREW_MEMBER_NOT_FOUND));

                if (!crew.getDancer().getId().equals(booking.getDancer().getId())) {
                    throw new ApplicationException(ErrorConstant.ACCESS_DENIED_);
                }

                if (crew.getActivationStatus() == null
                        || !StatusEnum.DANCE_CREW_ACTIVATED
                                .getName()
                                .equals(crew.getActivationStatus().getStatusName())) {
                    throw new ApplicationException(ErrorConstant.CREW_MEMBERS_NOT_READY_TO_RECIVE_BOOKING);
                }

                if (crew.getWorkStatus() != null
                        && StatusEnum.DANCE_CREW_FULL
                                .getName()
                                .equals(crew.getWorkStatus().getStatusName())) {
                    throw new ApplicationException(ErrorConstant.CREW_SCHEDULE_WAS_FULL_BOOKING);
                }

                if (!crewAvailabilityService.canAcceptNewBooking(crewId)) {
                    throw new ApplicationException(ErrorConstant.CREW_SCHEDULE_WAS_FULL_BOOKING);
                }

                if (booking.getStartTime() != null && booking.getEndTime() != null) {
                    if (crewAvailabilityService.hasScheduleConflictExcludingBooking(
                            crewId, booking.getStartTime(), booking.getEndTime(), booking.getId())) {
                        throw new ApplicationException(ErrorConstant.CREW_SCHEDULE_CONFLICT);
                    }
                }

                BookingCrewAssignment assignment = BookingCrewAssignment.builder()
                        .booking(booking)
                        .crew(crew)
                        .status(statusHelperService.get(StatusEnum.BOOKING_ACTIVATE))
                        .assignedAt(Instant.now())
                        .assignedByUserId(currentUser.getId())
                        .build();
                assignments.add(assignment);
            }

            bookingCrewAssignmentRepository.saveAll(assignments);
            entityManager.flush();

            // ✅ FIX: Update booking status TRƯỚC KHI kiểm tra lại activeBookingCount
            // Đảm bảo query countActiveBookings sẽ đếm đúng booking vừa accept
            booking.setActivatedAt(Instant.now());
            Status activateStatus = statusHelperService.get(StatusEnum.BOOKING_ACTIVATE);
            booking.setStatus(activateStatus);
            bookingRepository.save(booking);
            entityManager.flush(); // ✅ Đảm bảo booking status được commit vào DB

            // ✅ Bây giờ mới kiểm tra lại activeBookingCount (sau khi booking status đã được update)
            // Nếu vượt quá 3, cần rollback và throw exception
            for (BookingCrewAssignment assignment : assignments) {
                CrewDanceGroup crew = assignment.getCrew();
                if (crew != null) {
                    long activeBookingCount = crewAvailabilityService.countActiveBookings(crew.getId());
                    if (activeBookingCount > 3) {
                        // ✅ Rollback: Nếu vượt quá 3, rollback booking status và xóa assignments
                        log.error(
                                "Crew {} exceeded booking limit after assignment - Active bookings: {}, BookingId: {}",
                                crew.getId(),
                                activeBookingCount,
                                booking.getId());

                        // Rollback booking status
                        booking.setStatus(statusHelperService.get(StatusEnum.BOOKING_PENDING));
                        booking.setActivatedAt(null);
                        bookingRepository.save(booking);

                        // Xóa assignments đã tạo
                        bookingCrewAssignmentRepository.deleteAll(assignments);
                        entityManager.flush();

                        throw new ApplicationException(ErrorConstant.CREW_SCHEDULE_WAS_FULL_BOOKING);
                    }
                    updateCrewWorkStatus(crew, activeBookingCount);
                    log.info(
                            "Accept booking: Crew ID {} work status updated (active bookings: {})",
                            crew.getId(),
                            activeBookingCount);
                }
            }

            List<CrewDanceGroup> crewsToSave = assignments.stream()
                    .map(BookingCrewAssignment::getCrew)
                    .filter(crew -> crew != null)
                    .distinct()
                    .collect(Collectors.toList());
            if (!crewsToSave.isEmpty()) {
                crewDanceGroupRepository.saveAll(crewsToSave);
            }
            String customerUUID = booking.getCustomer().getUserUUID();
            applicationEventPublisher.publishEvent(new NotificationEvent(
                    this,
                    customerUUID,
                    BOOKING_ACCEPTED,
                    NotificationMapper.dancerAcceptedBookingForCustomer(booking.getId(), customerUUID)));

            BookingResponse response = BookingResponse.convert(booking, false);
            boolean canAccept = bookingLimitService.canAcceptNewBooking(currentUser);
            response.setCanAcceptNewBooking(canAccept);
            response.setCanAcceptBooking(canAccept);

            log.info(
                    "Dancer booking accepted successfully - BookingId: {}, DancerId: {}, CrewCount: {}",
                    booking.getId(),
                    currentUser.getId(),
                    request.getCrewIds().size());
            return response;
        } catch (ApplicationException e) {
            log.error(
                    "Failed to accept dancer booking - BookingId: {}, Error: {}",
                    request.getBookingId(),
                    e.getMessage());
            throw e;
        } catch (Exception e) {
            log.error("Unexpected error accepting dancer booking - BookingId: {}", request.getBookingId(), e);
            throw e;
        }
    }

    @Override
    @Transactional
    public BookingResponse updateStatus(Long bookingId, String statusName) {
        log.info("Updating booking status - BookingId: {}, NewStatus: {}", bookingId, statusName);

        try {
            Booking booking = bookingRepository
                    .findBookingById(bookingId)
                    .orElseThrow(() -> new ApplicationException(ErrorConstant.BOOKING_NOT_FOUND));
            Status status = statusRepository
                    .findByStatusName(statusName)
                    .orElseThrow(() -> new ApplicationException(ErrorConstant.STATUS_NOT_FOUND));

            User currentUser = authService.getCurrentUser();
            Long providerUserId = null;
            if (booking.getDancer() != null && booking.getDancer().getUser() != null) {
                providerUserId = booking.getDancer().getUser().getId();
            } else if (booking.getChoreography() != null
                    && booking.getChoreography().getUser() != null) {
                providerUserId = booking.getChoreography().getUser().getId();
            }
            if (providerUserId != null && !providerUserId.equals(currentUser.getId())) {
                log.warn(
                        "Access denied for status update - BookingId: {}, ProviderId: {}, CurrentUserId: {}",
                        bookingId,
                        providerUserId,
                        currentUser.getId());
                throw new ApplicationException(ErrorConstant.ACCESS_DENIED_);
            }

            if (StatusEnum.BOOKING_PENDING.getName().equals(booking.getStatus().getStatusName())
                    && StatusEnum.BOOKING_ACTIVATE.getName().equals(statusName)) {

                if (booking.getIsPaid() == null || !booking.getIsPaid()) {
                    log.warn(
                            "Booking not paid when trying to activate - BookingId: {}, IsPaid: {}",
                            bookingId,
                            booking.getIsPaid());
                    throw new ApplicationException(ErrorConstant.BOOKING_NOT_PAID);
                }

                // Xác định user (dancer hoặc choreographer)
                User providerUser = null;
                if (booking.getDancer() != null && booking.getDancer().getUser() != null) {
                    providerUser = booking.getDancer().getUser();
                } else if (booking.getChoreography() != null
                        && booking.getChoreography().getUser() != null) {
                    providerUser = booking.getChoreography().getUser();
                }

                if (providerUser != null) {
                    if (!bookingLimitService.canAcceptNewBooking(providerUser)) {
                        throw new ApplicationException(ErrorConstant.BOOKING_LIMIT_EXCEEDED);
                    }
                }

                if (booking.getChoreography() != null
                        && booking.getTrainingSessions() != null
                        && !booking.getTrainingSessions().isEmpty()) {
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
                        LocalDateTime now = DateTimeUtils.getCurrentDateTime();
                        LocalDateTime sessionTime = firstSession.getScheduledTime();

                        if (sessionTime.isBefore(now)) {
                            log.warn(
                                    "Training session in past - BookingId: {}, SessionTime: {}",
                                    bookingId,
                                    sessionTime);
                            throw new ApplicationException(ErrorConstant.TRAINING_SESSION_UNAVAILABLE);
                        }

                        String bookingNature = booking.getBookingNature() != null
                                ? booking.getBookingNature().toUpperCase()
                                : null;
                        if (bookingNature != null) {
                            if ("URGENT".equals(bookingNature)) {
                                LocalDateTime minTime = now.plusHours(16);
                                LocalDateTime maxTime = now.plusHours(48);
                                if (sessionTime.isBefore(minTime)) {
                                    log.warn(
                                            "URGENT training session too soon - BookingId: {}, SessionTime: {}, MinTime: {}",
                                            bookingId,
                                            sessionTime,
                                            minTime);
                                    throw new ApplicationException(ErrorConstant.TRAINING_SESSION_TOO_SOON);
                                }
                                if (sessionTime.isAfter(maxTime)) {
                                    log.warn(
                                            "URGENT training session too late - BookingId: {}, SessionTime: {}, MaxTime: {}",
                                            bookingId,
                                            sessionTime,
                                            maxTime);
                                    throw new ApplicationException(ErrorConstant.TRAINING_SESSION_TOO_SOON);
                                }
                            } else if ("STANDARD".equals(bookingNature)) {
                                LocalDateTime minTime = now.plusWeeks(1);
                                if (sessionTime.isBefore(minTime)) {
                                    log.warn(
                                            "STANDARD training session too soon - BookingId: {}, SessionTime: {}, MinTime: {}",
                                            bookingId,
                                            sessionTime,
                                            minTime);
                                    throw new ApplicationException(ErrorConstant.TRAINING_SESSION_TOO_SOON);
                                }
                            }
                        } else {
                            if (sessionTime.isBefore(now.plusHours(48))) {
                                log.warn(
                                        "Training session too soon (default) - BookingId: {}, SessionTime: {}",
                                        bookingId,
                                        sessionTime);
                                throw new ApplicationException(ErrorConstant.TRAINING_SESSION_TOO_SOON);
                            }
                        }
                    }
                }

                if (booking.getDancer() != null && booking.getStartTime() != null) {
                    LocalDateTime now = DateTimeUtils.getCurrentDateTime();
                    LocalDateTime startTime = DateTimeUtils.toLocalDateTime(booking.getStartTime());
                    String bookingNature = booking.getBookingNature() != null
                            ? booking.getBookingNature().toUpperCase()
                            : null;

                    if (bookingNature != null) {
                        if ("URGENT".equals(bookingNature)) {
                            LocalDateTime minStartTime = now.plusHours(16);
                            if (startTime.isBefore(minStartTime)) {
                                log.warn(
                                        "URGENT dancer booking too soon - BookingId: {}, StartTime: {}, MinTime: {}",
                                        bookingId,
                                        startTime,
                                        minStartTime);
                                throw new ApplicationException(ErrorConstant.TRAINING_SESSION_TOO_SOON);
                            }
                        } else if ("STANDARD".equals(bookingNature)) {
                            LocalDateTime minStartTime = now.plusWeeks(1);
                            if (startTime.isBefore(minStartTime)) {
                                log.warn(
                                        "STANDARD dancer booking too soon - BookingId: {}, StartTime: {}, MinTime: {}",
                                        bookingId,
                                        startTime,
                                        minStartTime);
                                throw new ApplicationException(ErrorConstant.TRAINING_SESSION_TOO_SOON);
                            }
                        }
                    }
                }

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

            log.info(
                    "Booking status updated successfully - BookingId: {}, OldStatus: {}, NewStatus: {}, ProviderId: {}",
                    bookingId,
                    booking.getPreviousStatus() != null
                            ? booking.getPreviousStatus().getStatusName()
                            : "N/A",
                    statusName,
                    providerUserId);
            return response;
        } catch (ApplicationException e) {
            log.error(
                    "Failed to update booking status - BookingId: {}, StatusName: {}, Error: {}",
                    bookingId,
                    statusName,
                    e.getMessage());
            throw e;
        } catch (Exception e) {
            log.error(
                    "Unexpected error updating booking status - BookingId: {}, StatusName: {}",
                    bookingId,
                    statusName,
                    e);
            throw e;
        }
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
        log.info("Creating dancer booking - CustomerId: {}, DancerId: {}", user.getId(), request.getDancerId());

        try {
            Dancer dancer = dancerRepository
                    .findDancerDetailById(request.getDancerId())
                    .orElseThrow(() -> new ApplicationException(ErrorConstant.DANCER_NOT_FOUND));

            if (dancer.getUser() != null && !bookingLimitService.canAcceptNewBooking(dancer.getUser())) {
                log.warn(
                        "Dancer booking limit exceeded - DancerId: {}, CustomerId: {}",
                        request.getDancerId(),
                        user.getId());
                throw new ApplicationException(ErrorConstant.PROVIDER_BOOKING_LIMIT_EXCEEDED);
            }

            Area area = areaRepository
                    .findById(request.getAreaId())
                    .orElseThrow(() -> new ApplicationException(ErrorConstant.AREA_NOT_FOUND));

            BookingGoal goal = null;
            if (request.getGoalId() != null) {
                goal = bookingGoalRepository
                        .findById(request.getGoalId())
                        .orElseThrow(() -> new ApplicationException(ErrorConstant.EXTRA_SERVICE_NOT_FOUND));
                if (goal.getProviderType() != capstone.dhop.site.model.enums.JobProviderType.DANCER) {
                    log.warn(
                            "Provider type mismatch for goal - GoalId: {}, Expected: DANCER, CustomerId: {}",
                            request.getGoalId(),
                            user.getId());
                    throw new ApplicationException(ErrorConstant.PROVIDER_TYPE_MISMATCH);
                }
                if (!goal.getIsActive()) {
                    log.warn("Goal is not active - GoalId: {}, CustomerId: {}", request.getGoalId(), user.getId());
                    throw new ApplicationException(ErrorConstant.GOAL_INVALID);
                }
            }

            Set<DanceType> danceTypes = new LinkedHashSet<>();
            if (request.getDanceTypeIds() != null && !request.getDanceTypeIds().isEmpty()) {
                for (Long danceTypeId : request.getDanceTypeIds()) {
                    DanceType danceType = danceTypeRepository
                            .findById(danceTypeId)
                            .orElseThrow(() -> new ApplicationException(ErrorConstant.DANCE_TYPE_NOT_FOUND));
                    if (danceType.getStatus() != null
                            && !StatusEnum.DANCE_TYPE_ACTIVE
                                    .getName()
                                    .equals(danceType.getStatus().getStatusName())) {
                        log.warn(
                                "Dance type is not active - DanceTypeId: {}, CustomerId: {}",
                                danceTypeId,
                                user.getId());
                        throw new ApplicationException(ErrorConstant.DANCE_TYPE_INVALID);
                    }
                    danceTypes.add(danceType);
                }
            }

            String bookingNature = null;
            if (request.getBookingNature() != null) {
                bookingNature = request.getBookingNature().toUpperCase();
                if (!bookingNature.equals("STANDARD") && !bookingNature.equals("URGENT")) {
                    throw new ApplicationException(ErrorConstant.BOOKING_NATURE_INVALID);
                }
            }

            java.time.LocalDateTime startDateTime = request.getBookingDate().atTime(request.getStartTime());
            java.time.LocalDateTime endDateTime = request.getBookingDate().atTime(request.getEndTime());

            if (request.getEndTime().isBefore(request.getStartTime())) {
                endDateTime = request.getBookingDate().plusDays(1).atTime(request.getEndTime());
            }

            LocalDateTime now = DateTimeUtils.getCurrentDateTime();
            if (startDateTime.isBefore(now)) {
                log.warn(
                        "Booking date in past - DancerId: {}, StartTime: {}, CustomerId: {}",
                        request.getDancerId(),
                        startDateTime,
                        user.getId());
                throw new ApplicationException(ErrorConstant.BOOKING_DATE_IN_PAST);
            }

            if (!startDateTime.isBefore(endDateTime)) {
                log.warn(
                        "Invalid time range - DancerId: {}, StartTime: {}, EndTime: {}, CustomerId: {}",
                        request.getDancerId(),
                        startDateTime,
                        endDateTime,
                        user.getId());
                throw new ApplicationException(ErrorConstant.INVALID_TIME_RANGE);
            }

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
            Instant startInstant = DateTimeUtils.toInstant(startDateTime);
            Instant endInstant = DateTimeUtils.toInstant(endDateTime);

            LocalDate bookingDate = request.getBookingDate();
            if (dancer.getUser() != null
                    && userUnavailableService.isUserUnavailable(dancer.getUser().getId(), bookingDate)) {
                log.warn(
                        "Dancer unavailable on date - DancerId: {}, Date: {}, CustomerId: {}",
                        dancer.getUser().getId(),
                        bookingDate,
                        user.getId());
                throw new ApplicationException(ErrorConstant.USER_UNAVAILABLE_ON_DATE);
            }

            if (request.getNumberOfPeople() == null || request.getNumberOfPeople() <= 0) {
                log.warn(
                        "Invalid number of people - DancerId: {}, NumberOfPeople: {}, CustomerId: {}",
                        request.getDancerId(),
                        request.getNumberOfPeople(),
                        user.getId());
                throw new ApplicationException(ErrorConstant.CREW_MEMBER_NOT_NULL);
            }

            long activeCrewCount = 0;
            for (CrewDanceGroup crew : dancer.getCrewDanceGroups()) {
                if (canAcceptNewBooking(crew.getId())) {
                    activeCrewCount++;
                }
            }

            if (activeCrewCount < request.getNumberOfPeople()) {
                log.warn(
                        "Insufficient crew members - DancerId: {}, Required: {}, Available: {}, CustomerId: {}",
                        request.getDancerId(),
                        request.getNumberOfPeople(),
                        activeCrewCount,
                        user.getId());
                throw new ApplicationException(ErrorConstant.CREW_MEMBERS_INSUFFICIENT_WITH_USER_DEMAND);
            }

            CrewAvailabilityResponse availability =
                    crewAvailabilityService.getCrewAvailability(dancer.getId(), startInstant, endInstant);

            if (availability.getAvailableCrewMembers() < request.getNumberOfPeople()) {
                log.warn(
                        "Insufficient available crew members - DancerId: {}, Required: {}, Available: {}, CustomerId: {}",
                        request.getDancerId(),
                        request.getNumberOfPeople(),
                        availability.getAvailableCrewMembers(),
                        user.getId());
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
                    .previousStatus(null)
                    .startTime(startInstant)
                    .endTime(endInstant)
                    .numberOfTeamMember(request.getNumberOfPeople())
                    .goal(goal)
                    .danceTypes(danceTypes)
                    .bookingNature(request.getBookingNature())
                    .callTime(request.getCallTime() != null ? DateTimeUtils.toInstant(request.getCallTime()) : null)
                    .build();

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
                booking.setPerformanceDurationMinutes(totalDuration);
            } else {
                booking.setPerformanceDurationMinutes(request.getPerformanceDurationMinutes());
            }
            BigDecimal dancerPrice = dancer.getPrice() != null ? dancer.getPrice() : BigDecimal.ZERO;
            Integer numberOfPeople = request.getNumberOfPeople() != null ? request.getNumberOfPeople() : 1;
            long durationMinutes =
                    java.time.Duration.between(startInstant, endInstant).toMinutes();
            BigDecimal durationHours =
                    BigDecimal.valueOf(durationMinutes).divide(BigDecimal.valueOf(60), 2, RoundingMode.HALF_UP);
            // Nhân với số lượng người: giá/người/giờ × số người × số giờ
            BigDecimal bookingTotal =
                    dancerPrice.multiply(BigDecimal.valueOf(numberOfPeople)).multiply(durationHours);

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

            BigDecimal basePrice = bookingTotal.add(serviceTotal);

            if (bookingNature != null && "URGENT".equals(bookingNature)) {
                BigDecimal urgentSurcharge = basePrice.multiply(new BigDecimal("0.5"));
                basePrice = basePrice.add(urgentSurcharge);
            }

            // Mô hình mới: pricePerHour là giá khách trả (gross), suggestedPrice = basePrice (không markup)
            BigDecimal suggestedPrice = basePrice;
            BigDecimal customerPrice = request.getCustomerPrice();

            // Nếu khách không nhập giá -> dùng suggestedPrice làm giá áp dụng
            BigDecimal appliedPrice = customerPrice != null ? customerPrice : suggestedPrice;
            if (appliedPrice.compareTo(BigDecimal.ZERO) <= 0) {
                throw new ApplicationException(ErrorConstant.DESIRED_PRICE_MORE_THAN_ZERO);
            }
            BigDecimal appliedPlatformFee = platformFeeService.calculatePlatformFee(appliedPrice); // 20% applied price
            BigDecimal appliedNet = appliedPrice.subtract(appliedPlatformFee); // 80% applied price

            booking.setPrice(appliedPrice); // Tổng khách trả (gross)
            booking.setBasePrice(appliedNet); // Tiền provider thực nhận (net)
            booking.setPlatformFee(appliedPlatformFee); // Phí nền tảng dựa trên appliedPrice
            booking.setSuggestedPrice(suggestedPrice); // Giá gợi ý = tổng tiền khách nên trả
            booking.setCustomerPrice(appliedPrice); // Giá khách chọn (hoặc suggested nếu null)
            booking.setIsPaid(false);
            booking.setPaidAt(null);

            Booking saved = bookingRepository.save(booking);
            if (booking.getDancer() == null || booking.getDancer().getUser() == null) {
                log.error(
                        "Dancer or user is null after save - BookingId: {}, DancerId: {}",
                        saved.getId(),
                        request.getDancerId());
                throw new ApplicationException(ErrorConstant.DANCER_NOT_FOUND);
            }
            String targetUserUUID = booking.getDancer().getUser().getUserUUID();
            applicationEventPublisher.publishEvent(new NotificationEvent(
                    this,
                    targetUserUUID,
                    NEW_BOOKING,
                    NotificationMapper.customerCreateNewBookingForDancer(booking.getId(), targetUserUUID)));
            log.info(
                    "Dancer booking created successfully - BookingId: {}, DancerId: {}, CustomerId: {}, AppliedPrice: {}, IsPaid: false",
                    saved.getId(),
                    request.getDancerId(),
                    user.getId(),
                    appliedPrice);
            return DancerBookingCreateResponse.convert(saved);
        } catch (ApplicationException e) {
            log.error(
                    "Failed to create dancer booking - DancerId: {}, CustomerId: {}, Error: {}",
                    request.getDancerId(),
                    user.getId(),
                    e.getMessage());
            throw e;
        } catch (Exception e) {
            log.error(
                    "Unexpected error creating dancer booking - DancerId: {}, CustomerId: {}",
                    request.getDancerId(),
                    user.getId(),
                    e);
            throw e;
        }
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
        log.info(
                "Creating choreography booking - CustomerId: {}, ChoreographerId: {}",
                user.getId(),
                request.getChoreographerId());

        try {
            Choreography choreography = choreographyRepository
                    .findByUserId(request.getChoreographerId())
                    .orElseThrow(() -> new ApplicationException(ErrorConstant.USER_NOT_FOUND));

            if (choreography.getUser() != null && !bookingLimitService.canAcceptNewBooking(choreography.getUser())) {
                log.warn(
                        "Choreographer booking limit exceeded - ChoreographerId: {}, CustomerId: {}",
                        request.getChoreographerId(),
                        user.getId());
                throw new ApplicationException(ErrorConstant.PROVIDER_BOOKING_LIMIT_EXCEEDED);
            }

            if (request.getTrainingSessionRequests() != null
                    && !request.getTrainingSessionRequests().isEmpty()) {
                LocalDateTime now = DateTimeUtils.getCurrentDateTime();
                for (TrainingSessionRequest sessionReq : request.getTrainingSessionRequests()) {
                    if (sessionReq.getScheduledTime() != null) {
                        if (sessionReq.getScheduledTime().isBefore(now)) {
                            throw new ApplicationException(ErrorConstant.BOOKING_DATE_IN_PAST);
                        }

                        LocalDate sessionDate = sessionReq.getScheduledTime().toLocalDate();
                        if (userUnavailableService.isUserUnavailable(
                                choreography.getUser().getId(), sessionDate)) {
                            log.warn(
                                    "Choreographer unavailable on date - ChoreographerId: {}, Date: {}, CustomerId: {}",
                                    choreography.getUser().getId(),
                                    sessionDate,
                                    user.getId());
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
                        if (exist.getBooking() == null || exist.getBooking().getId() == null) {
                            continue;
                        }

                        LocalDateTime existStart = exist.getScheduledTime();
                        LocalDateTime existEnd = existStart.plusMinutes(exist.getDurationMinutes());

                        boolean overlap = newStart.isBefore(existEnd.plusMinutes(30))
                                && newEnd.isAfter(existStart.minusMinutes(30));

                        if (overlap) {
                            log.warn(
                                    "Training session conflict - ChoreographerId: {}, SessionTime: {}, ExistingBookingId: {}, CustomerId: {}",
                                    request.getChoreographerId(),
                                    newStart,
                                    exist.getBooking().getId(),
                                    user.getId());
                            throw new ApplicationException(ErrorConstant.TRAINING_SESSION_UNAVAILABLE);
                        }
                    }
                }
            }

            Area area = areaRepository
                    .findById(request.getAreaId())
                    .orElseThrow(() -> new ApplicationException(ErrorConstant.AREA_NOT_FOUND));

            BookingGoal goal = null;
            if (request.getGoalId() != null) {
                goal = bookingGoalRepository
                        .findById(request.getGoalId())
                        .orElseThrow(() -> new ApplicationException(ErrorConstant.EXTRA_SERVICE_NOT_FOUND));
                if (goal.getProviderType() != JobProviderType.CHOREOGRAPHER) {
                    log.warn(
                            "Provider type mismatch for goal - GoalId: {}, Expected: CHOREOGRAPHER, CustomerId: {}",
                            request.getGoalId(),
                            user.getId());
                    throw new ApplicationException(ErrorConstant.PROVIDER_TYPE_MISMATCH);
                }
                if (!goal.getIsActive()) {
                    log.warn("Goal is not active - GoalId: {}, CustomerId: {}", request.getGoalId(), user.getId());
                    throw new ApplicationException(ErrorConstant.GOAL_INVALID);
                }
            }

            StudentLevel studentLevel = null;
            if (request.getStudentLevelId() != null) {
                studentLevel = studentLevelRepository
                        .findById(request.getStudentLevelId())
                        .orElseThrow(() -> new ApplicationException(ErrorConstant.STUDENT_LEVEL_NOT_FOUND));
                if (!studentLevel.getIsActive()) {
                    log.warn(
                            "Student level is not active - StudentLevelId: {}, CustomerId: {}",
                            request.getStudentLevelId(),
                            user.getId());
                    throw new ApplicationException(ErrorConstant.STUDENT_LEVEL_INVALID);
                }
            }
            if (request.getNumberOfStudents() != null
                    && request.getNumberOfMaleStudents() != null
                    && request.getNumberOfFemaleStudents() != null) {
                Integer totalGenderStudents = request.getNumberOfMaleStudents() + request.getNumberOfFemaleStudents();
                if (!totalGenderStudents.equals(request.getNumberOfStudents())) {
                    throw new ApplicationException(ErrorConstant.STUDENT_COUNT_MISMATCH);
                }
            }

            if (request.getNumberOfMaleStudents() != null && request.getNumberOfMaleStudents() < 0) {
                throw new ApplicationException(ErrorConstant.STUDENT_COUNT_INVALID);
            }
            if (request.getNumberOfFemaleStudents() != null && request.getNumberOfFemaleStudents() < 0) {
                throw new ApplicationException(ErrorConstant.STUDENT_COUNT_INVALID);
            }

            String bookingNature = null;
            if (request.getBookingNature() != null) {
                bookingNature = request.getBookingNature().toUpperCase();
                if (!bookingNature.equals("STANDARD") && !bookingNature.equals("URGENT")) {
                    throw new ApplicationException(ErrorConstant.BOOKING_NATURE_INVALID);
                }
            }

            Booking booking = Booking.builder()
                    .address(request.getLocation())
                    .detail(request.getDetail())
                    .area(area)
                    .bookingDate(Instant.now())
                    .customer(user)
                    .choreography(choreography)
                    .status(statusHelperService.get(StatusEnum.BOOKING_PENDING))
                    .previousStatus(statusHelperService.get(StatusEnum.BOOKING_PENDING))
                    .goal(goal)
                    .numberOfStudents(request.getNumberOfStudents())
                    .numberOfDays(request.getTrainingSessionRequests().size())
                    .numberOfMaleStudents(request.getNumberOfMaleStudents())
                    .numberOfFemaleStudents(request.getNumberOfFemaleStudents())
                    .averageAge(request.getAverageAge())
                    .studentLevel(studentLevel)
                    .studentGender(request.getStudentGender())
                    .bookingNature(request.getBookingNature())
                    .build();

            BigDecimal trainingTotal = BigDecimal.ZERO;

            if (trainingSessionService.checkSessionAvailable(
                    request.getChoreographerId(), request.getTrainingSessionRequests())) {
                AtomicInteger counter = new AtomicInteger(1);
                Set<TrainingSession> sessions = new LinkedHashSet<>();

                List<TrainingSessionRequest> sortedRequests = request.getTrainingSessionRequests().stream()
                        .sorted(Comparator.comparing(TrainingSessionRequest::getScheduledTime))
                        .toList();

                LocalDateTime now = DateTimeUtils.getCurrentDateTime();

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
                        LocalDate performanceDate =
                                firstSession.getScheduledTime().toLocalDate();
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

            BigDecimal totalPrice = trainingTotal.add(serviceTotal);

            if (bookingNature != null && "URGENT".equals(bookingNature)) {
                BigDecimal urgentSurcharge = totalPrice.multiply(new BigDecimal("0.5"));
                totalPrice = totalPrice.add(urgentSurcharge);
            }

            // Mô hình mới: tổng tiền training + extra (+ urgent) chính là giá khách trả
            BigDecimal suggestedPrice = totalPrice;

            BigDecimal customerPrice = request.getCustomerPrice();
            // Nếu khách không nhập giá -> dùng suggestedPrice làm giá áp dụng
            BigDecimal appliedPrice = customerPrice != null ? customerPrice : suggestedPrice;
            if (appliedPrice.compareTo(BigDecimal.ZERO) <= 0) {
                throw new ApplicationException(ErrorConstant.DESIRED_PRICE_MORE_THAN_ZERO);
            }

            BigDecimal appliedPlatformFee = platformFeeService.calculatePlatformFee(appliedPrice);
            BigDecimal appliedNet = appliedPrice.subtract(appliedPlatformFee);

            booking.setPrice(appliedPrice); // Tổng khách trả (gross)
            booking.setBasePrice(appliedNet); // Provider nhận (net)
            booking.setPlatformFee(appliedPlatformFee);
            booking.setSuggestedPrice(suggestedPrice); // Giá gợi ý = tổng tiền khách nên trả
            booking.setCustomerPrice(appliedPrice);
            booking.setIsPaid(false);
            booking.setPaidAt(null);
            StringBuilder links = new StringBuilder();
            for (String x : request.getDesiredSongLinks()){
                links.append(x).append(",");
            }
            booking.setReferenceLink(links.toString());
            Booking saved = bookingRepository.save(booking);
            log.info(
                    "Choreography booking created successfully - BookingId: {}, ChoreographerId: {}, CustomerId: {}, CustomerPrice: {}, IsPaid: false",
                    saved.getId(),
                    request.getChoreographerId(),
                    user.getId(),
                    customerPrice);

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
        } catch (ApplicationException e) {
            log.error(
                    "Failed to create choreography booking - ChoreographerId: {}, CustomerId: {}, Error: {}",
                    request.getChoreographerId(),
                    user.getId(),
                    e.getMessage());
            throw e;
        } catch (Exception e) {
            log.error(
                    "Unexpected error creating choreography booking - ChoreographerId: {}, CustomerId: {}",
                    request.getChoreographerId(),
                    user.getId(),
                    e);
            throw e;
        }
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
        }
        bookingCrewAssignmentRepository.saveAll(assignments);

        entityManager.flush();

        List<CrewDanceGroup> crewsToUpdate = new ArrayList<>();
        for (BookingCrewAssignment assignment : assignments) {
            CrewDanceGroup crew = assignment.getCrew();
            if (crew != null) {
                long activeBookingCount = crewAvailabilityService.countActiveBookings(crew.getId());
                updateCrewWorkStatus(crew, activeBookingCount);
                crewsToUpdate.add(crew);
                log.info(
                        "Cancel booking: Crew ID {} work status updated (remaining active bookings: {})",
                        crew.getId(),
                        activeBookingCount);
            }
        }

        if (!crewsToUpdate.isEmpty()) {
            crewDanceGroupRepository.saveAll(crewsToUpdate);
        }

        Wallet wallet = booking.getCustomer().getWallet();
        BigDecimal refundAmount = booking.getPrice();
        wallet.setBalance(wallet.getBalance().add(refundAmount));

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

        // Initialize crew assignments để load đầy đủ thông tin
        if (booking.getCrewAssignments() != null) {
            Hibernate.initialize(booking.getCrewAssignments());
            booking.getCrewAssignments().forEach(assignment -> {
                if (assignment.getCrew() != null) {
                    Hibernate.initialize(assignment.getCrew());
                    if (assignment.getCrew().getActivationStatus() != null) {
                        Hibernate.initialize(assignment.getCrew().getActivationStatus());
                    }
                    if (assignment.getCrew().getWorkStatus() != null) {
                        Hibernate.initialize(assignment.getCrew().getWorkStatus());
                    }
                }
            });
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
        // ✅ Truyền crewAvailabilityService để có đầy đủ thông tin về crew (activationStatus, workStatus,
        // activeBookingCount)
        BookingResponse response = BookingResponse.convert(booking, true, crewAvailabilityService);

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

            LocalDateTime now = DateTimeUtils.getCurrentDateTime();
            String bookingNature = request.getBookingNature() != null
                    ? request.getBookingNature().toUpperCase()
                    : null;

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
        // ====== Tính suggestedPrice và platform fee (mô hình: khách trả = base, provider cắt 20%) ======
        // finalTotalPrice đã là tổng tiền khách phải trả (gross, gồm urgent & extra).
        BigDecimal suggestedPrice = finalTotalPrice; // Giá gợi ý = tổng bill khách trả

        // Platform fee = 20% của giá gợi ý
        BigDecimal platformFee = platformFeeService.calculatePlatformFee(suggestedPrice);

        // ProviderAmount = suggestedPrice - platformFee (số tiền provider sẽ nhận, ~80%)
        BigDecimal providerAmount = suggestedPrice.subtract(platformFee);

        totalPriceResponse.setTotalPrice(finalTotalPrice);
        totalPriceResponse.setPricePerHour(choreography.getPrice());
        totalPriceResponse.setPlatformFee(platformFee);
        totalPriceResponse.setSuggestedPrice(suggestedPrice);
        totalPriceResponse.setProviderAmount(providerAmount);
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
        LocalDateTime now = DateTimeUtils.getCurrentDateTime();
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
        Instant startInstant = DateTimeUtils.toInstant(startDateTime);
        Instant endInstant = DateTimeUtils.toInstant(endDateTime);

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

        // Mô hình mới: suggestedPrice = totalPrice (tổng bill khách trả)
        BigDecimal suggestedPrice = totalPrice;

        // Platform fee = 20% của suggestedPrice
        BigDecimal platformFee = platformFeeService.calculatePlatformFee(suggestedPrice);

        // ProviderAmount = suggestedPrice - platformFee (số tiền provider sẽ nhận)
        BigDecimal providerAmount = suggestedPrice.subtract(platformFee);

        TotalPriceResponse totalPriceResponse = new TotalPriceResponse();
        totalPriceResponse.setTotalPrice(totalPrice);
        totalPriceResponse.setPricePerHour(dancerPrice);
        totalPriceResponse.setDurationHours(durationHours);
        totalPriceResponse.setExtraServicesTotal(serviceTotal);
        totalPriceResponse.setPlatformFee(platformFee);
        totalPriceResponse.setSuggestedPrice(suggestedPrice);
        totalPriceResponse.setProviderAmount(providerAmount); // Số tiền provider nhận = suggestedPrice - platformFee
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
        log.info("Confirming booking completion - BookingId: {}", request.getBookingId());

        try {
            String userUUID =
                    SecurityContextHolder.getContext().getAuthentication().getName();
            User customer = bookingRepository
                    .findBookingById(request.getBookingId())
                    .map(Booking::getCustomer)
                    .orElseThrow(() -> new ApplicationException(ErrorConstant.BOOKING_NOT_FOUND));

            if (!customer.getUserUUID().equals(userUUID)) {
                log.warn("Unauthorized - BookingId: {}, UserUUID: {}", request.getBookingId(), userUUID);
                throw new ApplicationException(ErrorConstant.UNAUTHORIZED);
            }

            Booking booking = bookingRepository
                    .findBookingById(request.getBookingId())
                    .orElseThrow(() -> new ApplicationException(ErrorConstant.BOOKING_NOT_FOUND));

            if (!StatusEnum.BOOKING_WORK_DONE
                    .getName()
                    .equals(booking.getStatus().getStatusName())) {
                log.warn(
                        "Booking status invalid for completion - BookingId: {}, Status: {}",
                        request.getBookingId(),
                        booking.getStatus().getStatusName());
                throw new ApplicationException(ErrorConstant.BOOKING_STATUS_INVALID);
            }

            Status completeStatus = statusHelperService.get(StatusEnum.BOOKING_COMPLETE);
            booking.setStatus(completeStatus);

            releaseCrewToActive(booking);

            if (booking.getDancer() != null
                    && booking.getPrice() != null
                    && booking.getBasePrice() != null
                    && booking.getPlatformFee() != null) {
                bookingPayoutService.payDancerForBooking(booking);
            } else if (booking.getChoreography() != null
                    && booking.getPrice() != null
                    && booking.getBasePrice() != null
                    && booking.getPlatformFee() != null) {
                bookingPayoutService.payChoreographerForBooking(booking);
            }

            bookingRepository.save(booking);

            String targetUserUUID = booking.getCustomer().getUserUUID();
            applicationEventPublisher.publishEvent(new NotificationEvent(
                    this,
                    targetUserUUID,
                    BOOKING_COMPLETED,
                    NotificationMapper.bookingCompleted(booking.getId(), targetUserUUID)));

            log.info(
                    "Booking completion confirmed successfully - BookingId: {}, CustomerId: {}",
                    booking.getId(),
                    customer.getId());
            return BookingConfirmCompletionResponse.builder()
                    .bookingId(booking.getId())
                    .statusCode(completeStatus.getStatusName())
                    .statusName(completeStatus.getDescription())
                    .message("Xác nhận hoàn thành booking thành công")
                    .build();
        } catch (ApplicationException e) {
            log.error(
                    "Failed to confirm booking completion - BookingId: {}, Error: {}",
                    request.getBookingId(),
                    e.getMessage());
            throw e;
        } catch (Exception e) {
            log.error("Unexpected error confirming booking completion - BookingId: {}", request.getBookingId(), e);
            throw e;
        }
    }

    /**
     * Release crew assignments sau khi booking kết thúc/hủy.
     * ✅ Cập nhật work status dựa trên số booking active còn lại (sau khi booking complete)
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
        }
        bookingCrewAssignmentRepository.saveAll(assignments);

        // ✅ Flush để đảm bảo changes được persist trước khi count
        entityManager.flush();

        // ✅ Cập nhật work status của crew SAU KHI đã flush (count sẽ tự động exclude booking này)
        List<CrewDanceGroup> crewsToUpdate = new ArrayList<>();
        for (BookingCrewAssignment assignment : assignments) {
            CrewDanceGroup crew = assignment.getCrew();
            if (crew != null) {
                // ✅ Count sau khi đã flush (sẽ tự động exclude booking này vì status đã là COMPLETE)
                long activeBookingCount = crewAvailabilityService.countActiveBookings(crew.getId());
                updateCrewWorkStatus(crew, activeBookingCount);
                crewsToUpdate.add(crew);
                log.info(
                        "Release crew: Crew ID {} work status updated (remaining active bookings: {})",
                        crew.getId(),
                        activeBookingCount);
            }
        }

        // Save lại các crew đã được cập nhật work status
        if (!crewsToUpdate.isEmpty()) {
            crewDanceGroupRepository.saveAll(crewsToUpdate);
        }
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
        log.info("Updating dancer booking - BookingId: {}", bookingId);

        try {
            Booking booking = bookingRepository
                    .findBookingById(bookingId)
                    .orElseThrow(() -> new ApplicationException(ErrorConstant.BOOKING_NOT_FOUND));

            if (booking.getDancer() == null) {
                log.error("Booking is not dancer booking - BookingId: {}", bookingId);
                throw new ApplicationException(ErrorConstant.BOOKING_NOT_DANCER_BOOKING);
            }

            if (!StatusEnum.BOOKING_PENDING.getName().equals(booking.getStatus().getStatusName())) {
                log.warn(
                        "Booking status invalid for update - BookingId: {}, Status: {}",
                        bookingId,
                        booking.getStatus().getStatusName());
                throw new ApplicationException(ErrorConstant.BOOKING_STATUS_INVALID);
            }
            if (booking.getIsPaid() != null && booking.getIsPaid()) {
                log.warn("Booking already paid, cannot update - BookingId: {}", bookingId);
                throw new ApplicationException(ErrorConstant.BOOKING_ALREADY_PAID);
            }

            User currentUser = authService.getCurrentUser();
            if (!booking.getCustomer().getId().equals(currentUser.getId())) {
                log.warn(
                        "Access denied for update - BookingId: {}, CustomerId: {}, CurrentUserId: {}",
                        bookingId,
                        booking.getCustomer().getId(),
                        currentUser.getId());
                throw new ApplicationException(ErrorConstant.ACCESS_DENIED_);
            }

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
                Instant startInstant = DateTimeUtils.toInstant(startDateTime);
                Instant endInstant = DateTimeUtils.toInstant(endDateTime);
                booking.setPerformanceDate(request.getBookingDate());
                booking.setStartTime(startInstant);
                booking.setEndTime(endInstant);
            }
            if (request.getCallTime() != null) {
                booking.setCallTime(DateTimeUtils.toInstant(request.getCallTime()));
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

            if (request.getActItems() != null && !request.getActItems().isEmpty()) {
                booking.getActItems().clear();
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

            // suggestedPrice = tổng bill khách trả với cấu hình hiện tại
            BigDecimal suggestedPrice = basePrice;
            booking.setSuggestedPrice(suggestedPrice);

            if (request.getCustomerPrice() != null) {
                BigDecimal customerPrice = request.getCustomerPrice();
                BigDecimal customerPlatformFee = platformFeeService.calculatePlatformFee(customerPrice);
                BigDecimal customerBasePrice = customerPrice.subtract(customerPlatformFee);
                booking.setCustomerPrice(customerPrice);
                booking.setPrice(customerPrice);
                booking.setBasePrice(customerBasePrice);
                booking.setPlatformFee(customerPlatformFee);
            }

            bookingRepository.save(booking);

            if (booking.getDancer() != null && booking.getDancer().getUser() != null) {
                String dancerUUID = booking.getDancer().getUser().getUserUUID();
                applicationEventPublisher.publishEvent(new NotificationEvent(
                        this,
                        dancerUUID,
                        BOOKING_UPDATED,
                        NotificationMapper.bookingUpdatedForDancer(booking.getId(), dancerUUID)));
            }

            log.info(
                    "Dancer booking updated successfully - BookingId: {}, CustomerId: {}",
                    bookingId,
                    currentUser.getId());
            return BookingResponse.convert(booking, true, crewAvailabilityService);
        } catch (ApplicationException e) {
            log.error("Failed to update dancer booking - BookingId: {}, Error: {}", bookingId, e.getMessage());
            throw e;
        } catch (Exception e) {
            log.error("Unexpected error updating dancer booking - BookingId: {}", bookingId, e);
            throw e;
        }
    }

    @Override
    @Transactional
    public BookingResponse updateChoreographyBooking(Long bookingId, ChoreographyBookingUpdateRequest request) {
        log.info("Updating choreography booking - BookingId: {}", bookingId);

        try {
            Booking booking = bookingRepository
                    .findBookingById(bookingId)
                    .orElseThrow(() -> new ApplicationException(ErrorConstant.BOOKING_NOT_FOUND));

            if (booking.getChoreography() == null) {
                log.error("Booking is not choreography booking - BookingId: {}", bookingId);
                throw new ApplicationException(ErrorConstant.BOOKING_NOT_CHOREOGRAPHY_BOOKING);
            }

            if (!StatusEnum.BOOKING_PENDING.getName().equals(booking.getStatus().getStatusName())) {
                log.warn(
                        "Booking status invalid for update - BookingId: {}, Status: {}",
                        bookingId,
                        booking.getStatus().getStatusName());
                throw new ApplicationException(ErrorConstant.BOOKING_STATUS_INVALID);
            }
            if (booking.getIsPaid() != null && booking.getIsPaid()) {
                log.warn("Booking already paid, cannot update - BookingId: {}", bookingId);
                throw new ApplicationException(ErrorConstant.BOOKING_ALREADY_PAID);
            }

            User currentUser = authService.getCurrentUser();
            if (!booking.getCustomer().getId().equals(currentUser.getId())) {
                log.warn(
                        "Access denied for update - BookingId: {}, CustomerId: {}, CurrentUserId: {}",
                        bookingId,
                        booking.getCustomer().getId(),
                        currentUser.getId());
                throw new ApplicationException(ErrorConstant.ACCESS_DENIED_);
            }

            if (request.getLocation() != null) {
                booking.setAddress(request.getLocation());
            }
            if (request.getDetail() != null) {
                booking.setDetail(request.getDetail());
            }

            if (request.getNumberOfStudents() != null) {
                booking.setNumberOfStudents(request.getNumberOfStudents());
            }
            if (request.getNumberOfMaleStudents() != null) {
                if (request.getNumberOfMaleStudents() < 0) {
                    log.warn(
                            "Invalid number of male students - BookingId: {}, NumberOfMaleStudents: {}",
                            bookingId,
                            request.getNumberOfMaleStudents());
                    throw new ApplicationException(ErrorConstant.STUDENT_COUNT_INVALID);
                }
                booking.setNumberOfMaleStudents(request.getNumberOfMaleStudents());
            }
            if (request.getNumberOfFemaleStudents() != null) {
                if (request.getNumberOfFemaleStudents() < 0) {
                    log.warn(
                            "Invalid number of female students - BookingId: {}, NumberOfFemaleStudents: {}",
                            bookingId,
                            request.getNumberOfFemaleStudents());
                    throw new ApplicationException(ErrorConstant.STUDENT_COUNT_INVALID);
                }
                booking.setNumberOfFemaleStudents(request.getNumberOfFemaleStudents());
            }
            if (request.getAverageAge() != null) {
                booking.setAverageAge(request.getAverageAge());
            }
            if (request.getStudentLevelId() != null) {
                StudentLevel studentLevel = studentLevelRepository
                        .findById(request.getStudentLevelId())
                        .orElseThrow(() -> new ApplicationException(ErrorConstant.STUDENT_LEVEL_NOT_FOUND));
                if (!studentLevel.getIsActive()) {
                    log.warn(
                            "Student level is not active - BookingId: {}, StudentLevelId: {}",
                            bookingId,
                            request.getStudentLevelId());
                    throw new ApplicationException(ErrorConstant.STUDENT_LEVEL_INVALID);
                }
                booking.setStudentLevel(studentLevel);
            }
            if (request.getStudentGender() != null) {
                booking.setStudentGender(request.getStudentGender());
            }

            if (booking.getNumberOfStudents() != null
                    && booking.getNumberOfMaleStudents() != null
                    && booking.getNumberOfFemaleStudents() != null) {
                Integer totalGenderStudents = booking.getNumberOfMaleStudents() + booking.getNumberOfFemaleStudents();
                if (!totalGenderStudents.equals(booking.getNumberOfStudents())) {
                    log.warn(
                            "Number of students mismatch - BookingId: {}, Total: {}, Male: {}, Female: {}",
                            bookingId,
                            booking.getNumberOfStudents(),
                            booking.getNumberOfMaleStudents(),
                            booking.getNumberOfFemaleStudents());
                    throw new ApplicationException(ErrorConstant.STUDENT_COUNT_MISMATCH);
                }
            }

            BigDecimal trainingTotal = BigDecimal.ZERO;
            if (booking.getTrainingSessions() != null
                    && !booking.getTrainingSessions().isEmpty()) {
                Choreography choreography = booking.getChoreography();
                if (choreography != null && choreography.getPrice() != null) {
                    for (TrainingSession session : booking.getTrainingSessions()) {
                        if (session.getDurationMinutes() != null) {
                            BigDecimal durationHours = BigDecimal.valueOf(session.getDurationMinutes())
                                    .divide(BigDecimal.valueOf(60), 2, RoundingMode.HALF_UP);
                            trainingTotal =
                                    trainingTotal.add(choreography.getPrice().multiply(durationHours));
                        }
                    }
                }
            }

            BigDecimal serviceTotal = BigDecimal.ZERO;
            if (booking.getBookingExtraServices() != null
                    && !booking.getBookingExtraServices().isEmpty()) {
                for (BookingExtraService extra : booking.getBookingExtraServices()) {
                    if (extra.getExtraService() != null
                            && extra.getExtraService().getPrice() != null) {
                        BigDecimal extraCost = extra.getExtraService()
                                .getPrice()
                                .multiply(BigDecimal.valueOf(extra.getQuantity() != null ? extra.getQuantity() : 1));
                        serviceTotal = serviceTotal.add(extraCost);
                    }
                }
            }

            BigDecimal totalPrice = trainingTotal.add(serviceTotal);
            String bookingNature = booking.getBookingNature();
            if (bookingNature != null && "URGENT".equals(bookingNature)) {
                BigDecimal urgentSurcharge = totalPrice.multiply(new BigDecimal("0.5"));
                totalPrice = totalPrice.add(urgentSurcharge);
            }

            // suggestedPrice = tổng bill khách trả với cấu hình hiện tại
            BigDecimal suggestedPrice = totalPrice;
            booking.setSuggestedPrice(suggestedPrice);

            if (request.getCustomerPrice() != null) {
                BigDecimal customerPrice = request.getCustomerPrice();
                BigDecimal customerPlatformFee = platformFeeService.calculatePlatformFee(customerPrice);
                BigDecimal customerBasePrice = customerPrice.subtract(customerPlatformFee);
                booking.setCustomerPrice(customerPrice);
                booking.setPrice(customerPrice);
                booking.setBasePrice(customerBasePrice);
                booking.setPlatformFee(customerPlatformFee);
            }

            bookingRepository.save(booking);

            if (booking.getChoreography() != null && booking.getChoreography().getUser() != null) {
                String choreographerUUID = booking.getChoreography().getUser().getUserUUID();
                applicationEventPublisher.publishEvent(new NotificationEvent(
                        this,
                        choreographerUUID,
                        BOOKING_UPDATED,
                        NotificationMapper.bookingUpdatedForChoreographer(booking.getId(), choreographerUUID)));
            }

            log.info(
                    "Choreography booking updated successfully - BookingId: {}, CustomerId: {}",
                    bookingId,
                    currentUser.getId());
            return BookingResponse.convert(booking, true);
        } catch (ApplicationException e) {
            log.error("Failed to update choreography booking - BookingId: {}, Error: {}", bookingId, e.getMessage());
            throw e;
        } catch (Exception e) {
            log.error("Unexpected error updating choreography booking - BookingId: {}", bookingId, e);
            throw e;
        }
    }

    @Override
    @Transactional
    public BookingResponse payBooking(Long bookingId) {
        log.info("Paying booking - BookingId: {}", bookingId);

        try {
            Booking booking = bookingRepository
                    .findBookingById(bookingId)
                    .orElseThrow(() -> new ApplicationException(ErrorConstant.BOOKING_NOT_FOUND));

            if (!StatusEnum.BOOKING_PENDING.getName().equals(booking.getStatus().getStatusName())) {
                log.warn(
                        "Booking status invalid for payment - BookingId: {}, Status: {}",
                        bookingId,
                        booking.getStatus().getStatusName());
                throw new ApplicationException(ErrorConstant.BOOKING_STATUS_INVALID);
            }
            if (booking.getIsPaid() != null && booking.getIsPaid()) {
                log.warn("Booking already paid - BookingId: {}", bookingId);
                throw new ApplicationException(ErrorConstant.BOOKING_ALREADY_PAID);
            }

            User currentUser = authService.getCurrentUser();
            if (!booking.getCustomer().getId().equals(currentUser.getId())) {
                log.warn(
                        "Access denied for payment - BookingId: {}, CustomerId: {}, CurrentUserId: {}",
                        bookingId,
                        booking.getCustomer().getId(),
                        currentUser.getId());
                throw new ApplicationException(ErrorConstant.ACCESS_DENIED_);
            }

            if (booking.getCustomerPrice() == null) {
                log.error("Customer price is null - BookingId: {}", bookingId);
                throw new ApplicationException(ErrorConstant.CUSTOMER_PRICE_NULL);
            }

            BigDecimal customerPrice = booking.getCustomerPrice();
            Wallet wallet = booking.getCustomer().getWallet();
            if (wallet.getBalance().compareTo(customerPrice) < 0) {
                log.warn(
                        "Insufficient balance - BookingId: {}, CustomerId: {}, Required: {}, Balance: {}",
                        bookingId,
                        currentUser.getId(),
                        customerPrice,
                        wallet.getBalance());
                throw new ApplicationException(ErrorConstant.INSUFFICIENT_BALLANCE);
            }

            // Trừ tiền từ ví
            wallet.setBalance(wallet.getBalance().subtract(customerPrice));

            // Tạo WalletTransaction HOLDING
            Status holdStatus = statusHelperService.get(StatusEnum.WALLET_STATUS_BOOKING_HOLDING);
            String transactionDescription = booking.getDancer() != null
                    ? "Giữ tiền đơn hàng nhóm nhảy (tổng bill đã bao gồm phí nền tảng)"
                    : "Giữ tiền đơn hàng biên đạo (tổng bill đã bao gồm phí nền tảng)";
            WalletTransaction holdTransaction = WalletTransaction.builder()
                    .wallet(wallet)
                    .booking(booking)
                    .type(WalletTransactionType.HOLDING)
                    .amount(customerPrice)
                    .description(transactionDescription)
                    .status(holdStatus)
                    .build();
            walletTransactionRepository.save(holdTransaction);

            // Tạo BookingTransaction
            String bookingTransactionType = booking.getDancer() != null
                    ? "Đơn hàng đã thanh toán tiền đang chờ xác nhận của dancer"
                    : "Đơn hàng đã thanh toán tiền đang chờ xác nhận của choreographer";
            BookingTransaction bookingTransaction = BookingTransaction.builder()
                    .booking(booking)
                    .price(customerPrice)
                    .type(bookingTransactionType)
                    .status(statusHelperService.get(StatusEnum.BOOKING_TRANSACTION_PENDING))
                    .build();
            booking.getBookingTransactions().add(bookingTransaction);

            // Cập nhật booking
            booking.setIsPaid(true);
            booking.setPaidAt(Instant.now());
            bookingRepository.save(booking);

            // Gửi notification cho Dancer hoặc Choreographer
            if (booking.getDancer() != null && booking.getDancer().getUser() != null) {
                String dancerUUID = booking.getDancer().getUser().getUserUUID();
                applicationEventPublisher.publishEvent(new NotificationEvent(
                        this,
                        dancerUUID,
                        BOOKING_PAID,
                        NotificationMapper.bookingPaidForDancer(booking.getId(), dancerUUID)));
            } else if (booking.getChoreography() != null
                    && booking.getChoreography().getUser() != null) {
                String choreographerUUID = booking.getChoreography().getUser().getUserUUID();
                applicationEventPublisher.publishEvent(new NotificationEvent(
                        this,
                        choreographerUUID,
                        BOOKING_PAID,
                        NotificationMapper.bookingPaidForChoreographer(booking.getId(), choreographerUUID)));
            }

            log.info(
                    "Booking paid successfully - BookingId: {}, CustomerId: {}, Amount: {}",
                    bookingId,
                    currentUser.getId(),
                    customerPrice);
            return BookingResponse.convert(booking, true, crewAvailabilityService);
        } catch (ApplicationException e) {
            log.error("Failed to pay booking - BookingId: {}, Error: {}", bookingId, e.getMessage());
            throw e;
        } catch (Exception e) {
            log.error("Unexpected error paying booking - BookingId: {}", bookingId, e);
            throw e;
        }
    }

    @Override
    @Transactional
    public BookingResponse rejectDancerBooking(DancerBookingRejectRequest request) {
        log.info("Rejecting dancer booking - BookingId: {}", request.getBookingId());

        try {
            Booking booking = bookingRepository
                    .findBookingById(request.getBookingId())
                    .orElseThrow(() -> new ApplicationException(ErrorConstant.BOOKING_NOT_FOUND));

            if (booking.getDancer() == null) {
                log.error("Booking is not dancer booking - BookingId: {}", request.getBookingId());
                throw new ApplicationException(ErrorConstant.BOOKING_NOT_DANCER_BOOKING);
            }

            if (!StatusEnum.BOOKING_PENDING.getName().equals(booking.getStatus().getStatusName())) {
                log.warn(
                        "Booking status invalid for reject - BookingId: {}, Status: {}",
                        request.getBookingId(),
                        booking.getStatus().getStatusName());
                throw new ApplicationException(ErrorConstant.BOOKING_STATUS_INVALID);
            }

            User currentUser = authService.getCurrentUser();
            Long dancerUserId = booking.getDancer().getUser() != null
                    ? booking.getDancer().getUser().getId()
                    : null;
            if (dancerUserId == null || !dancerUserId.equals(currentUser.getId())) {
                log.warn(
                        "Access denied for reject - BookingId: {}, DancerId: {}, CurrentUserId: {}",
                        request.getBookingId(),
                        dancerUserId,
                        currentUser.getId());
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

            log.info(
                    "Dancer booking rejected successfully - BookingId: {}, DancerId: {}, IsPaid: {}, Refunded: {}",
                    booking.getId(),
                    currentUser.getId(),
                    booking.getIsPaid(),
                    booking.getIsPaid() != null && booking.getIsPaid() ? booking.getCustomerPrice() : BigDecimal.ZERO);
            return BookingResponse.convert(booking, true, crewAvailabilityService);
        } catch (ApplicationException e) {
            log.error(
                    "Failed to reject dancer booking - BookingId: {}, Error: {}",
                    request.getBookingId(),
                    e.getMessage());
            throw e;
        } catch (Exception e) {
            log.error("Unexpected error rejecting dancer booking - BookingId: {}", request.getBookingId(), e);
            throw e;
        }
    }
}
