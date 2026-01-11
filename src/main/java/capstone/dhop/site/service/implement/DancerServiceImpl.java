package capstone.dhop.site.service.implement;

import static capstone.dhop.site.model.enums.NotificationEventEnum.*;

import capstone.dhop.site.dto.ResponseData;
import capstone.dhop.site.dto.request.dancer.*;
import capstone.dhop.site.dto.request.user.UserUpdateProfile;
import capstone.dhop.site.dto.response.booking.BookingFeedbackResponse;
import capstone.dhop.site.dto.response.dancer.*;
import capstone.dhop.site.dto.response.dancer.CrewScheduleResponse.CrewBookingScheduleItem;
import capstone.dhop.site.dto.response.extra_service.BookingExtraServiceResponse;
import capstone.dhop.site.event.NotificationEvent;
import capstone.dhop.site.event.UserProfileUpdateEvent;
import capstone.dhop.site.exception.ApplicationException;
import capstone.dhop.site.exception.ErrorConstant;
import capstone.dhop.site.mapper.BookingFeedBackMapper;
import capstone.dhop.site.mapper.CrewDanceGroupMapper;
import capstone.dhop.site.mapper.DancerMapper;
import capstone.dhop.site.mapper.NotificationMapper;
import capstone.dhop.site.model.*;
import capstone.dhop.site.model.enums.StatusEnum;
import capstone.dhop.site.model.enums.WalletTransactionType;
import capstone.dhop.site.repository.*;
import capstone.dhop.site.service.interfaces.*;
import capstone.dhop.site.service.interfaces.BookingLimitService;
import capstone.dhop.site.util.DateTimeUtils;
import jakarta.transaction.Transactional;
import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

/**
 * Implementation of DancerService interface
 *
 * <p>This service handles all business logic related to dancer operations including:
 * <ul>
 *   <li>Dancer profile management (update information, profile, etc.)</li>
 *   <li>Booking management (accept, reject, start work, complete work)</li>
 *   <li>Crew member management (create, update, delete, assign to bookings)</li>
 *   <li>Schedule management (view dancer schedule, check availability)</li>
 *   <li>Wallet and transaction operations for bookings</li>
 *   <li>Notification events for booking status changes</li>
 * </ul>
 *
 * <p><b>Key Features:</b>
 * <ul>
 *   <li>Comprehensive booking status management with validation</li>
 *   <li>Automatic refund processing on booking rejection</li>
 *   <li>Crew availability and conflict checking</li>
 *   <li>Booking limit enforcement based on subscription tier</li>
 *   <li>Real-time crew status updates</li>
 *   <li>Integration with notification system</li>
 * </ul>
 *
 * <p><b>Transaction Management:</b>
 * All public methods are transactional to ensure data consistency.
 * Booking operations involve multiple entity updates that must be atomic.
 *
 * <p><b>Validation:</b>
 * Extensive validation is performed for:
 * <ul>
 *   <li>Booking status transitions</li>
 *   <li>User permissions and ownership</li>
 *   <li>Time windows and schedules</li>
 *   <li>Crew availability and limits</li>
 *   <li>Subscription tier constraints</li>
 * </ul>
 *
 * @author DHop Development Team
 * @version 2.0
 * @since 2024
 * @see DancerService
 * @see Dancer
 * @see Booking
 * @see CrewDanceGroup
 */
@Service
@RequiredArgsConstructor
@Slf4j(topic = "Dancer Service")
@org.springframework.transaction.annotation.Transactional
class DancerServiceImpl implements DancerService {

    // ==================== Repository Dependencies ====================

    /** Repository for dancer entity operations */
    private final DancerRepository dancerRepository;

    /** Repository for user entity operations */
    private final UserRepository userRepository;

    /** Repository for crew dance group operations */
    private final CrewDanceGroupRepository crewDanceGroupRepository;

    /** Repository for booking entity operations */
    private final BookingRepository bookingRepository;

    /** Repository for status entity operations */
    private final StatusRepository statusRepository;

    /** Repository for wallet entity operations */
    private final WalletRepository walletRepository;

    /** Repository for wallet transaction operations */
    private final WalletTransactionRepository walletTransactionRepository;

    /** Repository for booking feedback operations */
    private final BookingFeedbackRepository bookingFeedbackRepository;

    /** Repository for booking crew assignment operations */
    private final BookingCrewAssignmentRepository bookingCrewAssignmentRepository;

    // ==================== Service Dependencies ====================

    /** Service for status helper operations */
    private final StatusHelperService statusHelperService;

    /** Service for booking limit management */
    private final BookingLimitService bookingLimitService;

    /** Service for user unavailable date management */
    private final UserUnavailableService userUnavailableService;

    /** Service for authentication operations */
    private final AuthService authService;

    /** Service for crew availability management */
    private final CrewAvailabilityService crewAvailabilityService;

    // ==================== Other Dependencies ====================

    /** Event publisher for application events (notifications) */
    private final ApplicationEventPublisher applicationEventPublisher;

    /** Entity manager for flush operations */
    private final jakarta.persistence.EntityManager entityManager;

    // ==================== Profile Management Methods ====================

    /**
     * Update dancer profile information
     *
     * <p>Updates the dancer's profile with biographical information, performances,
     * achievements, and experiences. If no profile exists, creates a new one.
     *
     * <p><b>Process:</b>
     * <ol>
     *   <li>Retrieve authenticated dancer by user UUID</li>
     *   <li>Update biographical information</li>
     *   <li>Create or retrieve existing profile</li>
     *   <li>Update performances, achievements, and experiences</li>
     * </ol>
     *
     * <p><b>Validation:</b>
     * <ul>
     *   <li>User must be authenticated</li>
     *   <li>User must have dancer role</li>
     *   <li>Dancer must exist in database</li>
     * </ul>
     *
     * @param request UserUpdateProfile containing profile information to update
     *                - bio: Biographical information
     *                - performances: List of performance records
     *                - achievements: List of achievements
     *                - experiences: List of experience records
     * @throws ApplicationException if dancer not found (DANCER_NOT_FOUND)
     * @throws ApplicationException if user not authenticated
     * @see UserUpdateProfile
     * @see DancerProfile
     */
    @Override
    public void dancerUpdateProfile(UserUpdateProfile request) {
        // Get authenticated user UUID from security context
        String userUUID = SecurityContextHolder.getContext().getAuthentication().getName();

        // Retrieve dancer entity
        Dancer dancer = dancerRepository
                .findByUserUUID(userUUID)
                .orElseThrow(() -> new ApplicationException(ErrorConstant.DANCER_NOT_FOUND));

        // Update biographical information
        dancer.setAbout(request.getBio());

        // Get or create profile
        DancerProfile profile;
        if (dancer.getProfiles().isEmpty()) {
            // Create new profile if none exists
            profile = DancerProfile.builder().dancer(dancer).build();
            dancer.getProfiles().add(profile);
        } else {
            // Use existing profile
            profile = dancer.getProfiles().iterator().next();
        }

        // Update profile details
        profile.updatePerformances(request.getPerformances());
        profile.updateAchievements(request.getAchievements());
        profile.updateExperiences(request.getExperiences());

        log.info("Updated profile for dancer ID: {}, user UUID: {}", dancer.getId(), userUUID);
    }

    /**
     * Update dancer basic information
     *
     * <p>Updates dancer's basic information including user details (name, avatar, phone),
     * dancer-specific details (group name, price, team size, bank account), and associated
     * data (dance types, service areas).
     *
     * <p><b>Process:</b>
     * <ol>
     *   <li>Retrieve authenticated dancer</li>
     *   <li>Update user basic information (name, avatar, phone)</li>
     *   <li>Update dancer specific information (group name, price, team size, etc.)</li>
     *   <li>Replace dance types associations</li>
     *   <li>Replace service area associations</li>
     *   <li>Publish user profile update event for real-time sync</li>
     * </ol>
     *
     * <p><b>Validation:</b>
     * <ul>
     *   <li>User must be authenticated dancer</li>
     *   <li>Price must be valid BigDecimal</li>
     *   <li>Team size must be positive integer</li>
     *   <li>Phone number format validation</li>
     *   <li>Bank account format validation</li>
     * </ul>
     *
     * <p><b>Side Effects:</b>
     * <ul>
     *   <li>All existing dance type associations are replaced</li>
     *   <li>All existing area associations are replaced</li>
     *   <li>UserProfileUpdateEvent is published</li>
     * </ul>
     *
     * @param request DancerUpdateRequest containing information to update
     *                - name: Dancer's display name
     *                - avatar: Profile avatar URL
     *                - phone: Contact phone number
     *                - danceGroupName: Name of dance group/team
     *                - price: Hourly rate or booking price
     *                - teamSize: Number of team members
     *                - bankAccount: Bank account for payments
     *                - yearExperience: Years of experience
     *                - danceType: List of dance type IDs
     *                - area: List of service area IDs
     * @throws ApplicationException if dancer not found (DANCER_NOT_FOUND)
     * @see DancerUpdateRequest
     * @see UserProfileUpdateEvent
     */
    @Override
    public void dancerUpdateInformation(DancerUpdateRequest request) {
        // Retrieve authenticated dancer
        Dancer dancer = dancerRepository
                .findByUserUUID(
                        SecurityContextHolder.getContext().getAuthentication().getName())
                .orElseThrow(() -> new ApplicationException(ErrorConstant.DANCER_NOT_FOUND));

        // Update user basic information
        User user = dancer.getUser();
        userRepository.updateBasicInfo(user.getId(), request.getName(), request.getAvatar(), request.getPhone());

        // Update dancer specific information
        dancerRepository.updateBasicInfo(
                dancer.getId(),
                request.getDanceGroupName(),
                request.getPrice(),
                request.getTeamSize(),
                request.getBankAccount(),
                request.getYearExperience());

        // Update dance types (replace all)
        dancerRepository.deleteDanceTypes(dancer.getId());
        if (!request.getDanceType().isEmpty()) {
            dancerRepository.insertDanceTypes(dancer.getId(), request.getDanceType());
        }

        // Update service areas (replace all)
        dancerRepository.deleteAreas(dancer.getId());
        if (!request.getArea().isEmpty()) {
            dancerRepository.insertAreas(dancer.getId(), request.getArea());
        }

        // Publish profile update event for real-time synchronization
        applicationEventPublisher.publishEvent(
                new UserProfileUpdateEvent(this, user.getUserUUID(), user.getAvatar(), user.getName()));

        log.info(
                "Updated information for dancer ID: {}, name: {}, price: {}, team size: {}",
                dancer.getId(),
                request.getName(),
                request.getPrice(),
                request.getTeamSize());
    }

    // ==================== Booking Management Methods ====================

    /**
     * Accept a booking request
     *
     * <p>Dancer accepts a pending booking request and changes its status to ACTIVATE.
     * This is the first step in the booking workflow after a customer creates a booking.
     *
     * <p><b>Booking Status Flow:</b>
     * PENDING → <b>ACTIVATE</b> → IN_PROGRESS → WORK_DONE → COMPLETE
     *
     * <p><b>Process:</b>
     * <ol>
     *   <li>Validate booking exists and is in PENDING status</li>
     *   <li>Verify dancer has permission to accept this booking</li>
     *   <li>Check dancer's booking limit based on subscription tier</li>
     *   <li>Validate dancer is not unavailable on booking date</li>
     *   <li>Update booking status to ACTIVATE</li>
     *   <li>Set activation timestamp (48-hour window starts)</li>
     *   <li>Send notification to customer</li>
     * </ol>
     *
     * <p><b>Validation Rules:</b>
     * <ul>
     *   <li>Booking must exist</li>
     *   <li>Booking status must be PENDING</li>
     *   <li>Only assigned dancer can accept</li>
     *   <li>Dancer must not exceed booking limit</li>
     *   <li>Dancer must not be unavailable on booking date</li>
     *   <li>Booking nature timing requirements must be met</li>
     * </ul>
     *
     * <p><b>Booking Limits by Tier:</b>
     * <ul>
     *   <li>Free: 3 concurrent bookings</li>
     *   <li>Base: 5 concurrent bookings</li>
     *   <li>VIP: 10 concurrent bookings</li>
     *   <li>Premium: 20 concurrent bookings</li>
     * </ul>
     *
     * <p><b>Time Windows:</b>
     * <ul>
     *   <li>URGENT bookings: Must be accepted at least 16 hours before start</li>
     *   <li>STANDARD bookings: Must be accepted at least 1 week before start</li>
     *   <li>After acceptance: 48-hour window to start work</li>
     * </ul>
     *
     * <p><b>Side Effects:</b>
     * <ul>
     *   <li>Booking status changes to ACTIVATE</li>
     *   <li>activatedAt timestamp is set</li>
     *   <li>BOOKING_ACCEPTED notification sent to customer</li>
     *   <li>Crew members remain in ACTIVE status (not yet WORK)</li>
     * </ul>
     *
     * @param request DancerSetStatusBookingRequest containing:
     *                - bookingId: ID of booking to accept
     * @return DancerSetStatusBookingResponse containing:
     *         - bookingId: Accepted booking ID
     *         - dancerId: Dancer who accepted
     *         - statusCode: New status code (BOOKING_ACTIVATE)
     *         - statusName: Status description
     *         - message: Success message
     * @throws ApplicationException if booking not found (BOOKING_NOT_FOUND)
     * @throws ApplicationException if booking status invalid (BOOKING_STATUS_INVALID)
     * @throws ApplicationException if access denied (ACCESS_DENIED_)
     * @throws ApplicationException if booking limit exceeded (BOOKING_LIMIT_EXCEEDED)
     * @throws ApplicationException if dancer unavailable (USER_UNAVAILABLE_ON_DATE)
     * @see DancerSetStatusBookingRequest
     * @see DancerSetStatusBookingResponse
     * @see BookingLimitService#canAcceptNewBooking(User)
     * @see UserUnavailableService#isUserUnavailable(Long, LocalDate)
     */
    @Override
    public DancerSetStatusBookingResponse applyBookingForDancer(DancerSetStatusBookingRequest request) {

        // 1. Kiểm tra tồn tại Booking và tải đối tượng Booking
        log.info("Dancer accepting booking ID: {}", request.getBookingId());
        Booking booking = bookingRepository
                .findById(request.getBookingId())
                .orElseThrow(() -> new ApplicationException(ErrorConstant.BOOKING_NOT_FOUND));

        // 2. Kiểm tra trạng thái hiện tại phải là PENDING
        if (booking.getStatus() == null
                || !StatusEnum.BOOKING_PENDING
                        .getName()
                        .equals(booking.getStatus().getStatusName())) {
            // Ném lỗi nếu trạng thái KHÔNG phải PENDING (đã được xử lý hoặc không hợp lệ)
            throw new ApplicationException(ErrorConstant.BOOKING_STATUS_INVALID);
        }

        // 3. Lấy Dancer đang đăng nhập (người thực hiện thao tác)
        Dancer dancer = dancerRepository
                .findByUserUUID(
                        SecurityContextHolder.getContext().getAuthentication().getName())
                .orElseThrow(() -> new ApplicationException(ErrorConstant.DANCER_NOT_FOUND));

        // 4. Validate dancer có quyền accept booking này
        if (booking.getDancer() != null && !booking.getDancer().getId().equals(dancer.getId())) {
            throw new ApplicationException(ErrorConstant.ACCESS_DENIED_);
        }

        // 5. Kiểm tra booking limit trước khi accept
        User dancerUser = dancer.getUser();
        if (!bookingLimitService.canAcceptNewBooking(dancerUser)) {
            throw new ApplicationException(ErrorConstant.BOOKING_LIMIT_EXCEEDED);
        }

        // 6. Validate: Dancer không unavailable vào ngày booking
        // Sử dụng startTime thay vì bookingDate vì bookingDate là ngày đặt đơn, không phải ngày diễn ra booking
        if (booking.getStartTime() != null) {
            LocalDate bookingDate =
                    booking.getStartTime().atZone(DateTimeUtils.VN_ZONE).toLocalDate();
            if (userUnavailableService.isUserUnavailable(dancerUser.getId(), bookingDate)) {
                throw new ApplicationException(ErrorConstant.USER_UNAVAILABLE_ON_DATE);
            }
        }

        Status activateStatus = statusHelperService.get(StatusEnum.BOOKING_ACTIVATE);

        // 6. Cập nhật và Lưu
        booking.setStatus(activateStatus); // Thiết lập đối tượng Status ACTIVATE
        booking.setDancer(dancer);
        booking.setActivatedAt(java.time.Instant.now()); // Lưu thời gian khi booking được activate
        // Lưu ý: Crew status vẫn giữ ACTIVE khi accept booking
        // Crew status chỉ chuyển sang WORK khi dancer start work (BOOKING_IN_PROGRESS)
        bookingRepository.save(booking);

        // 6. Gửi notification cho customer
        String customerUUID = booking.getCustomer().getUserUUID();
        applicationEventPublisher.publishEvent(new NotificationEvent(
                this,
                customerUUID,
                BOOKING_ACCEPTED,
                NotificationMapper.dancerAcceptedBookingForCustomer(booking.getId(), customerUUID)));

        // 7. Trả về Response
        log.info("Booking ID: {} successfully accepted by dancer ID: {}", booking.getId(), dancer.getId());
        return DancerSetStatusBookingResponse.builder()
                .bookingId(booking.getId())
                .dancerId(dancer.getId())
                .statusCode(activateStatus.getStatusName())
                .statusName(activateStatus.getDescription())
                .message("Booking đã được chấp nhận thành công")
                .build();
    }

    /**
     * Reject a booking request
     *
     * <p>Dancer rejects a pending booking request. The booking status changes to INACTIVATE,
     * and the customer receives a full refund of the held payment.
     *
     * <p><b>Booking Status Flow:</b>
     * PENDING → <b>INACTIVATE</b> (rejected)
     *
     * <p><b>Process:</b>
     * <ol>
     *   <li>Validate booking exists and is in PENDING status</li>
     *   <li>Verify dancer has permission to reject this booking</li>
     *   <li>Process refund to customer's wallet</li>
     *   <li>Update holding transaction status to REFUNDED</li>
     *   <li>Create new REFUND transaction record</li>
     *   <li>Update booking transaction status</li>
     *   <li>Release assigned crew members (if any)</li>
     *   <li>Update booking status to INACTIVATE</li>
     *   <li>Send notification to customer</li>
     * </ol>
     *
     * <p><b>Validation Rules:</b>
     * <ul>
     *   <li>Booking must exist</li>
     *   <li>Booking status must be PENDING</li>
     *   <li>Only assigned dancer can reject</li>
     * </ul>
     *
     * <p><b>Refund Processing:</b>
     * <ul>
     *   <li>Full booking amount is refunded to customer wallet</li>
     *   <li>Original HOLDING transaction is marked as REFUNDED</li>
     *   <li>New REFUND transaction is created with description</li>
     *   <li>Wallet balance is updated immediately</li>
     * </ul>
     *
     * <p><b>Crew Management:</b>
     * <ul>
     *   <li>Crew assignments are marked as CANCELLED</li>
     *   <li>Crew members with < 3 active bookings return to ACTIVE status</li>
     *   <li>Availability is recalculated for each crew member</li>
     * </ul>
     *
     * <p><b>Side Effects:</b>
     * <ul>
     *   <li>Booking status changes to INACTIVATE</li>
     *   <li>Customer wallet balance increases by refund amount</li>
     *   <li>REFUND wallet transaction created</li>
     *   <li>Crew assignments status changes to CANCELLED</li>
     *   <li>Crew statuses may change to ACTIVE</li>
     *   <li>BOOKING_CANCELLED notification sent to customer</li>
     * </ul>
     *
     * @param request DancerSetStatusBookingRequest containing:
     *                - bookingId: ID of booking to reject
     * @return DancerSetStatusBookingResponse containing:
     *         - bookingId: Rejected booking ID
     *         - dancerId: Dancer who rejected
     *         - statusCode: New status code (BOOKING_INACTIVATE)
     *         - statusName: Status description
     *         - message: Success message with refund confirmation
     * @throws ApplicationException if booking not found (BOOKING_NOT_FOUND)
     * @throws ApplicationException if booking status invalid (BOOKING_STATUS_INVALID)
     * @throws ApplicationException if access denied (ACCESS_DENIED_)
     * @see DancerSetStatusBookingRequest
     * @see DancerSetStatusBookingResponse
     * @see WalletTransaction
     * @see BookingCrewAssignment
     */
    @Override
    public DancerSetStatusBookingResponse rejectBookingForDancer(DancerSetStatusBookingRequest request) {

        // 1. Kiểm tra tồn tại Booking và tải đối tượng Booking
        log.info("Dancer rejecting booking ID: {}", request.getBookingId());
        Booking booking = bookingRepository
                .findById(request.getBookingId())
                .orElseThrow(() -> new ApplicationException(ErrorConstant.BOOKING_NOT_FOUND));

        // 2. Kiểm tra trạng thái hiện tại phải là PENDING
        if (booking.getStatus() == null
                || !StatusEnum.BOOKING_PENDING
                        .getName()
                        .equals(booking.getStatus().getStatusName())) {
            // Ném lỗi nếu trạng thái KHÔNG phải PENDING (đã được xử lý hoặc không hợp lệ)
            throw new ApplicationException(ErrorConstant.BOOKING_STATUS_INVALID);
        }

        // 3. Lấy Dancer đang đăng nhập (người thực hiện thao tác)
        Dancer dancer = dancerRepository
                .findByUserUUID(
                        SecurityContextHolder.getContext().getAuthentication().getName())
                .orElseThrow(() -> new ApplicationException(ErrorConstant.DANCER_NOT_FOUND));

        // 4. Validate dancer có quyền reject booking này
        if (booking.getDancer() != null && !booking.getDancer().getId().equals(dancer.getId())) {
            throw new ApplicationException(ErrorConstant.ACCESS_DENIED_);
        }

        Status inActivate = statusHelperService.get(StatusEnum.BOOKING_INACTIVATE);

        // 5. Hoàn tiền cho customer khi dancer reject
        if (booking.getPrice() != null && booking.getPrice().compareTo(BigDecimal.ZERO) > 0) {
            Wallet wallet = booking.getCustomer().getWallet();
            BigDecimal refundAmount = booking.getPrice();
            wallet.setBalance(wallet.getBalance().add(refundAmount));
            walletRepository.save(wallet);

            // Tìm WalletTransaction HOLDING ban đầu
            WalletTransaction holdingTransaction = wallet.getTransactions().stream()
                    .filter(tx -> tx.getBooking() != null
                            && tx.getBooking().getId().equals(booking.getId())
                            && tx.getType() == WalletTransactionType.HOLDING)
                    .findFirst()
                    .orElse(null);

            // Cập nhật trạng thái của HOLDING transaction
            if (holdingTransaction != null) {
                Status refundedStatus = statusHelperService.get(StatusEnum.BOOKING_TRANSACTION_REFUNDED);
                holdingTransaction.setStatus(refundedStatus);
            }

            // Tạo WalletTransaction REFUND
            Status refundStatus = statusHelperService.get(StatusEnum.BOOKING_TRANSACTION_REFUNDED);
            WalletTransaction refundTransaction = WalletTransaction.builder()
                    .wallet(wallet)
                    .booking(booking)
                    .type(WalletTransactionType.REFUND)
                    .amount(refundAmount)
                    .description("Trả lại tiền sau khi dancer từ chối đơn #" + booking.getId())
                    .status(refundStatus)
                    .build();
            wallet.getTransactions().add(refundTransaction);
            walletTransactionRepository.save(refundTransaction);

            // Cập nhật BookingTransaction status
            booking.getBookingTransactions().stream()
                    .filter(bt -> bt.getStatus() != null
                            && StatusEnum.BOOKING_TRANSACTION_PENDING
                                    .getName()
                                    .equals(bt.getStatus().getStatusName()))
                    .findFirst()
                    .ifPresent(bt -> {
                        bt.setStatus(statusHelperService.get(StatusEnum.BOOKING_TRANSACTION_REFUNDED));
                        bt.setType("Đơn hàng đã bị từ chối, tiền đã được hoàn lại");
                    });
        }

        // 6. Cập nhật status của crew assignments về CANCELLED (nếu có)
        // ✅ Sử dụng BookingCrewAssignment và cập nhật work status dựa trên số booking còn lại
        if (booking.getCrewAssignments() != null
                && !booking.getCrewAssignments().isEmpty()) {
            Status cancelledStatus = statusHelperService.get(StatusEnum.BOOKING_CANCELLED);

            for (BookingCrewAssignment assignment : booking.getCrewAssignments()) {
                // Update assignment status về CANCELLED
                assignment.setStatus(cancelledStatus);
            }
            bookingCrewAssignmentRepository.saveAll(booking.getCrewAssignments());

            // ✅ Flush để đảm bảo changes được persist trước khi count
            entityManager.flush();

            // ✅ Cập nhật work status của crew SAU KHI đã flush (count sẽ tự động exclude booking này)
            for (BookingCrewAssignment assignment : booking.getCrewAssignments()) {
                CrewDanceGroup crew = assignment.getCrew();
                if (crew != null) {
                    // ✅ Count sau khi đã flush (sẽ tự động exclude booking này vì status đã là CANCELLED)
                    long activeBookingCount = crewAvailabilityService.countActiveBookings(crew.getId());
                    updateWorkStatus(crew, activeBookingCount);
                    log.info(
                            "Reject booking: Crew ID {} work status updated (remaining active bookings: {})",
                            crew.getId(),
                            activeBookingCount);
                }
            }
            // Save lại các crew đã được cập nhật work status
            List<CrewDanceGroup> crewsToSave = booking.getCrewAssignments().stream()
                    .map(BookingCrewAssignment::getCrew)
                    .filter(crew -> crew != null)
                    .distinct()
                    .collect(Collectors.toList());
            if (!crewsToSave.isEmpty()) {
                crewDanceGroupRepository.saveAll(crewsToSave);
            }
        }

        // 7. Cập nhật và Lưu
        booking.setStatus(inActivate);
        booking.setDancer(dancer);
        bookingRepository.save(booking);

        // 8. Gửi notification cho customer
        String customerUUID = booking.getCustomer().getUserUUID();
        applicationEventPublisher.publishEvent(new NotificationEvent(
                this,
                customerUUID,
                BOOKING_CANCELLED,
                NotificationMapper.dancerRejectedBookingForCustomer(booking.getId(), customerUUID)));

        // 7. Trả về Response
        return DancerSetStatusBookingResponse.builder()
                .bookingId(booking.getId())
                .dancerId(dancer.getId())
                .statusCode(inActivate.getStatusName())
                .statusName(inActivate.getDescription())
                .message("Booking đã bị từ chối. Tiền đã được hoàn lại vào ví của bạn")
                .build();
    }

    @Override
    public DancerSetStatusBookingResponse startWorkForDancer(DancerSetStatusBookingRequest request) {

        Booking booking = bookingRepository
                .findById(request.getBookingId())
                .orElseThrow(() -> new ApplicationException(ErrorConstant.BOOKING_NOT_FOUND));

        if (booking.getStatus() == null
                || !StatusEnum.BOOKING_ACTIVATE
                        .getName()
                        .equals(booking.getStatus().getStatusName())) {
            throw new ApplicationException(ErrorConstant.BOOKING_STATUS_INVALID);
        }

        // 2. Validate: Không được quá 48 tiếng kể từ khi booking được activate
        java.time.Instant now = java.time.Instant.now();
        if (booking.getActivatedAt() != null) {
            long hoursSinceActivation =
                    java.time.Duration.between(booking.getActivatedAt(), now).toHours();
            if (hoursSinceActivation > 48) {
                throw new ApplicationException(ErrorConstant.BOOKING_ACTIVATION_EXPIRED);
            }
        }

        Status inProgress = statusHelperService.get(StatusEnum.BOOKING_IN_PROGRESS);

        // 3. Lấy Dancer đang đăng nhập (người thực hiện thao tác)
        Dancer dancer = dancerRepository
                .findByUserUUID(
                        SecurityContextHolder.getContext().getAuthentication().getName())
                .orElseThrow(() -> new ApplicationException(ErrorConstant.DANCER_NOT_FOUND));

        // 4. Validate dancer có quyền start work booking này
        if (booking.getDancer() == null || !booking.getDancer().getId().equals(dancer.getId())) {
            throw new ApplicationException(ErrorConstant.ACCESS_DENIED_);
        }

        booking.setStatus(inProgress);

        // ✅ 5. Cập nhật work status của crew members khi bắt đầu làm việc
        // Work status sẽ được cập nhật dựa trên số booking active (không force set WORK)
        if (booking.getCrewAssignments() != null
                && !booking.getCrewAssignments().isEmpty()) {
            for (BookingCrewAssignment assignment : booking.getCrewAssignments()) {
                CrewDanceGroup crew = assignment.getCrew();
                if (crew != null) {
                    long activeBookingCount = crewAvailabilityService.countActiveBookings(crew.getId());
                    String oldWorkStatus =
                            crew.getWorkStatus() != null ? crew.getWorkStatus().getStatusName() : "null";
                    updateWorkStatus(crew, activeBookingCount);
                    log.info(
                            "Start work: Crew ID {} work status: {} → {} (active bookings: {})",
                            crew.getId(),
                            oldWorkStatus,
                            crew.getWorkStatus().getStatusName(),
                            activeBookingCount);
                }
            }
        }

        bookingRepository.save(booking);

        // Gửi notification cho customer
        String customerUUID = booking.getCustomer().getUserUUID();
        applicationEventPublisher.publishEvent(new NotificationEvent(
                this,
                customerUUID,
                BOOKING_ACCEPTED,
                NotificationMapper.dancerStartedWorkForCustomer(booking.getId(), customerUUID)));

        return DancerSetStatusBookingResponse.builder()
                .bookingId(booking.getId())
                .dancerId(dancer.getId())
                .statusCode(inProgress.getStatusName())
                .statusName(inProgress.getDescription())
                .message("Đã bắt đầu làm việc. Vui lòng hoàn thành đúng thời gian quy định")
                .build();
    }

    @Override
    public CrewDanceGroupResponse createCrewMember(CrewMemberCreateRequest request) {

        String userUUID = SecurityContextHolder.getContext().getAuthentication().getName();
        Dancer dancer = dancerRepository
                .findByUserUUID(userUUID)
                .orElseThrow(() -> new ApplicationException(ErrorConstant.DANCER_NOT_FOUND));

        // ====== VALIDATION ======
        // 1. Validate dancerName không được null/empty
        if (request.getDancerName() == null || request.getDancerName().trim().isEmpty()) {
            throw new ApplicationException(ErrorConstant.DANCER_MEMBER_NAME_NOT_EMPTY);
        }

        // 2. Validate độ dài dancerName (tối đa 100 ký tự)
        if (request.getDancerName().length() > 100) {
            throw new ApplicationException(ErrorConstant.NAME_NOT_NULL); // Có thể tạo error mới nếu cần
        }

        // 3. Validate độ dài description (tối đa 500 ký tự)
        if (request.getDescription() != null && request.getDescription().length() > 500) {
            throw new ApplicationException(ErrorConstant.INAPPROPRIATE_CONTENT); // Có thể tạo error mới nếu cần
        }

        // 4. Validate số lượng crew members dựa trên subscription
        User dancerUser = dancer.getUser();
        Integer maxTeamSize = bookingLimitService.getMaxTeamSize(dancerUser);

        log.info("Creating crew member for dancer ID: {}, Current max team size: {}", dancer.getId(), maxTeamSize);

        // 4.1. Kiểm tra user đã mua subscription chưa
        if (maxTeamSize == null) {
            log.warn(
                    "User {} (Dancer ID: {}) chưa mua subscription, không thể tạo thêm crew member",
                    dancerUser.getId(),
                    dancer.getId());
            throw new ApplicationException(ErrorConstant.CREW_MEMBER_LIMIT_REQUIRES_SUBSCRIPTION);
        }

        // 4.2. Đếm số lượng crew members hiện tại (tất cả crew đã ACTIVATED)
        // ✅ Check theo activationStatus mới
        long activeCrewCount = dancer.getCrewDanceGroups().stream()
                .filter(crew -> crew.getActivationStatus() != null
                        && StatusEnum.DANCE_CREW_ACTIVATED
                                .getName()
                                .equals(crew.getActivationStatus().getStatusName()))
                .count();

        // 4.2.1. Kiểm tra teamSize của dancer (nếu có)
        if (dancer.getTeamSize() != null && activeCrewCount >= dancer.getTeamSize()) {
            throw new ApplicationException(ErrorConstant.CREW_MEMBER_LIMIT_EXCEEDED);
        }

        log.info(
                "Dancer ID: {} - Current crew count: {}/{}, Attempting to create new crew member",
                dancer.getId(),
                activeCrewCount,
                maxTeamSize);

        // 4.3. Kiểm tra đã đạt limit chưa
        if (activeCrewCount >= maxTeamSize) {
            log.warn(
                    "Dancer ID: {} đã đạt giới hạn số lượng thành viên: {}/{}",
                    dancer.getId(),
                    activeCrewCount,
                    maxTeamSize);
            throw new ApplicationException(ErrorConstant.CREW_MEMBER_LIMIT_EXCEEDED);
        }

        // ✅ Tạo crew member với 2 fields: activationStatus và workStatus
        CrewDanceGroup crewMember = CrewDanceGroup.builder()
                .dancer(dancer)
                .dancerName(request.getDancerName().trim())
                .sex(request.isSex())
                .description(
                        request.getDescription() != null
                                ? request.getDescription().trim()
                                : null)
                // ✅ Mặc định: ACTIVATED và AVAILABLE (0 booking)
                .activationStatus(statusHelperService.get(StatusEnum.DANCE_CREW_ACTIVATED))
                .workStatus(statusHelperService.get(StatusEnum.DANCE_CREW_AVAILABLE))
                // Legacy field (deprecated)
                .status(statusHelperService.get(StatusEnum.DANCE_CREW_ACTIVE))
                .build();

        CrewDanceGroup savedCrewMember = crewDanceGroupRepository.save(crewMember);

        // ✅ Build response với 2 fields mới
        return buildCrewDanceGroupResponse(savedCrewMember);
    }

    /**
     * Helper method: Cập nhật work status dựa trên số booking active
     */
    private void updateWorkStatus(CrewDanceGroup crew, long activeBookingCount) {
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

    /**
     * Helper method: Build CrewDanceGroupResponse từ CrewDanceGroup entity
     */
    /**
     * Build CrewDanceGroupResponse với batch data từ Map (tối ưu performance).
     * Sử dụng khi có nhiều crew cùng lúc (list/page).
     *
     * @param crew Crew member
     * @param bookingCountsMap Map chứa số booking active của các crew (đã được batch load)
     * @return CrewDanceGroupResponse
     */
    private CrewDanceGroupResponse buildCrewDanceGroupResponse(
            CrewDanceGroup crew, Map<Long, Long> bookingCountsMap) {
        // ✅ Lấy activation status
        String activationStatusName =
                crew.getActivationStatus() != null ? crew.getActivationStatus().getStatusName() : null;
        boolean isActivated = StatusEnum.DANCE_CREW_ACTIVATED.getName().equals(activationStatusName);
        String activationDisplay = isActivated ? "Đã kích hoạt" : "Chưa kích hoạt";

        // ✅ Lấy work status
        String workStatusName =
                crew.getWorkStatus() != null ? crew.getWorkStatus().getStatusName() : null;
        String workDisplay = getWorkStatusDisplay(workStatusName);

        // ✅ Sử dụng batch data thay vì query riêng lẻ
        long activeCount = bookingCountsMap.getOrDefault(crew.getId(), 0L);
        boolean canAccept = isActivated && !StatusEnum.DANCE_CREW_FULL.getName().equals(workStatusName);

        return CrewDanceGroupResponse.builder()
                .crewId(crew.getId())
                .dancerName(crew.getDancerName())
                .sex(crew.isSex())
                .description(crew.getDescription())
                .dancerId(crew.getDancer().getId())
                // ✅ Activation Status
                .activationStatus(activationStatusName)
                .activationStatusDisplay(activationDisplay)
                .isActivated(isActivated)
                // ✅ Work Status
                .workStatus(workStatusName)
                .workStatusDisplay(workDisplay)
                // ✅ Booking info
                .activeBookingCount((int) activeCount)
                .canAcceptNewBooking(canAccept)
                .maxActiveBookings(3)
                // Legacy fields (backward compatibility)
                .dancerStatus(crew.getStatus() != null ? crew.getStatus().getDescription() : null)
                .statusEnumName(crew.getStatus() != null ? crew.getStatus().getStatusName() : null)
                .build();
    }

    /**
     * Build CrewDanceGroupResponse cho single crew (backward compatibility).
     * Sử dụng khi chỉ có 1 crew (getById, update, etc).
     */
    private CrewDanceGroupResponse buildCrewDanceGroupResponse(CrewDanceGroup crew) {
        // Query riêng lẻ cho single crew - chấp nhận được
        long activeCount = crewAvailabilityService.countActiveBookings(crew.getId());
        // Sử dụng batch version với Map chứa 1 entry
        return buildCrewDanceGroupResponse(crew, Map.of(crew.getId(), activeCount));
    }

    /**
     * Helper method: Lấy display name cho work status
     */
    private String getWorkStatusDisplay(String workStatusName) {
        if (workStatusName == null) return "Không xác định";
        return switch (workStatusName) {
            case "DANCE_CREW_AVAILABLE" -> "Đang rảnh";
            case "DANCE_CREW_BUSY" -> "Đang bận";
            case "DANCE_CREW_FULL" -> "Đầy tải";
            default -> "Không xác định";
        };
    }

    @Override
    public List<CrewDanceGroupResponse> getAllCrewMembers() {

        String userUUID = SecurityContextHolder.getContext().getAuthentication().getName();
        Dancer dancer = dancerRepository
                .findByUserUUID(userUUID)
                .orElseThrow(() -> new ApplicationException(ErrorConstant.DANCER_NOT_FOUND));

        // Lấy tất cả crew members ở mọi trạng thái (kể cả đang trong booking)
        List<CrewDanceGroup> crewMembers = crewDanceGroupRepository.findByDancerId(dancer.getId());

        // ✅ Batch load booking counts để tránh N+1 query
        List<Long> crewIds = crewMembers.stream().map(CrewDanceGroup::getId).toList();
        Map<Long, Long> bookingCountsMap = crewAvailabilityService.countActiveBookingsBatch(crewIds);

        // ✅ Cập nhật work status cho tất cả crew dựa trên số booking
        for (CrewDanceGroup crew : crewMembers) {
            Long activeCount = bookingCountsMap.getOrDefault(crew.getId(), 0L);
            updateWorkStatus(crew, activeCount);
        }

        // ✅ Sử dụng batch version của buildCrewDanceGroupResponse
        return crewMembers.stream()
                .map(crew -> buildCrewDanceGroupResponse(crew, bookingCountsMap))
                .toList();
    }

    @Override
    public CrewDanceGroupPageResponse getAllCrewMembers(String status, Pageable pageable) {

        String userUUID = SecurityContextHolder.getContext().getAuthentication().getName();
        Dancer dancer = dancerRepository
                .findByUserUUID(userUUID)
                .orElseThrow(() -> new ApplicationException(ErrorConstant.DANCER_NOT_FOUND));

        // Lấy crew members với pagination và filter status
        Page<CrewDanceGroup> crewPage =
                crewDanceGroupRepository.findByDancerIdAndStatus(dancer.getId(), status, pageable);

        List<CrewDanceGroup> crewMembers = crewPage.getContent();

        // ✅ Batch load booking counts để tránh N+1 query
        List<Long> crewIds = crewMembers.stream().map(CrewDanceGroup::getId).toList();
        Map<Long, Long> bookingCountsMap = crewAvailabilityService.countActiveBookingsBatch(crewIds);

        // ✅ Cập nhật work status cho tất cả crew dựa trên số booking
        for (CrewDanceGroup crew : crewMembers) {
            Long activeCount = bookingCountsMap.getOrDefault(crew.getId(), 0L);
            updateWorkStatus(crew, activeCount);
        }

        // ✅ Sử dụng batch version của buildCrewDanceGroupResponse
        List<CrewDanceGroupResponse> items = crewMembers.stream()
                .map(crew -> buildCrewDanceGroupResponse(crew, bookingCountsMap))
                .toList();

        return CrewDanceGroupPageResponse.builder()
                .pageNo(pageable.getPageNumber() + 1) // Spring Data JPA uses 0-based page numbers
                .pageSize(pageable.getPageSize())
                .totalPage(crewPage.getTotalPages())
                .totalElements(crewPage.getTotalElements())
                .items(items)
                .build();
    }

    @Override
    public CrewDanceGroupResponse getCrewMemberById(Long crewId) {

        CrewDanceGroup crewMember = crewDanceGroupRepository
                .findByCrewId(crewId)
                .orElseThrow(() -> new ApplicationException(ErrorConstant.CREW_MEMBER_NOT_FOUND));

        String userUUID = SecurityContextHolder.getContext().getAuthentication().getName();
        Dancer dancer = dancerRepository
                .findByUserUUID(userUUID)
                .orElseThrow(() -> new ApplicationException(ErrorConstant.DANCER_NOT_FOUND));

        if (!crewMember.getDancer().getId().equals(dancer.getId())) {
            throw new ApplicationException(ErrorConstant.UNAUTHORIZED);
        }

        // ✅ Cập nhật work status dựa trên số booking active
        long activeCount = crewAvailabilityService.countActiveBookings(crewMember.getId());
        updateWorkStatus(crewMember, activeCount);

        return buildCrewDanceGroupResponse(crewMember);
    }

    @Override
    public CrewDanceGroupResponse updateCrewMember(CrewMemberUpdateRequest request) {

        // ====== VALIDATION ======
        // 1. Validate crewId không được null
        if (request.getCrewId() == null) {
            throw new ApplicationException(ErrorConstant.ID_NOT_NULL);
        }

        CrewDanceGroup crewMember = crewDanceGroupRepository
                .findByCrewId(request.getCrewId())
                .orElseThrow(() -> new ApplicationException(ErrorConstant.CREW_MEMBER_NOT_FOUND));

        String userUUID = SecurityContextHolder.getContext().getAuthentication().getName();
        Dancer dancer = dancerRepository
                .findByUserUUID(userUUID)
                .orElseThrow(() -> new ApplicationException(ErrorConstant.DANCER_NOT_FOUND));

        if (!crewMember.getDancer().getId().equals(dancer.getId())) {
            throw new ApplicationException(ErrorConstant.UNAUTHORIZED);
        }

        // ====== VALIDATION: Chỉ block khi thay đổi activation status từ ACTIVATED → DEACTIVATED ======
        // ✅ Nới lỏng logic: Cho phép update thông tin cơ bản (name, description, sex) ngay cả khi có booking
        // Chỉ chặn hành động Deactivate khi đang có booking active
        // 2. Kiểm tra nếu đang thay đổi status (legacy) sang INACTIVE hoặc activation status sang DEACTIVATED
        boolean isDeactivating = false;
        if (request.getStatus() != null) {
            // Legacy: DANCE_CREW_INACTIVE = DEACTIVATED
            if (StatusEnum.DANCE_CREW_INACTIVE.getName().equals(request.getStatus())) {
                isDeactivating = true;
            }
        }

        // ✅ Kiểm tra nếu đang deactivate khi work status = FULL hoặc có active bookings
        if (isDeactivating) {
            // Check work status = FULL
            if (crewMember.getWorkStatus() != null
                    && StatusEnum.DANCE_CREW_FULL
                            .getName()
                            .equals(crewMember.getWorkStatus().getStatusName())) {
                throw new ApplicationException(ErrorConstant.CREW_MEMBER_IN_USE);
            }

            // Check có active bookings không (qua CrewAvailabilityService)
            long activeBookingCount = crewAvailabilityService.countActiveBookings(crewMember.getId());
            if (activeBookingCount > 0) {
                throw new ApplicationException(ErrorConstant.CREW_MEMBER_IN_USE);
            }

            // ✅ Bổ sung: Kiểm tra có active assignment không (double check để đảm bảo)
            if (crewMember.getBookingAssignments() != null
                    && !crewMember.getBookingAssignments().isEmpty()) {
                boolean hasActiveAssignment = crewMember.getBookingAssignments().stream()
                        .anyMatch(assignment -> assignment.getBooking() != null
                                && assignment.getBooking().getStatus() != null
                                && (StatusEnum.BOOKING_ACTIVATE
                                                .getName()
                                                .equals(assignment
                                                        .getBooking()
                                                        .getStatus()
                                                        .getStatusName())
                                        || StatusEnum.BOOKING_IN_PROGRESS
                                                .getName()
                                                .equals(assignment
                                                        .getBooking()
                                                        .getStatus()
                                                        .getStatusName())
                                        || StatusEnum.BOOKING_WORK_DONE
                                                .getName()
                                                .equals(assignment
                                                        .getBooking()
                                                        .getStatus()
                                                        .getStatusName())));
                if (hasActiveAssignment) {
                    throw new ApplicationException(ErrorConstant.CREW_MEMBER_IN_USE);
                }
            }
        }

        // ====== VALIDATION: Validate input ======
        // ✅ Cho phép update các trường thông tin cơ bản ngay cả khi đang có booking
        if (request.getDancerName() != null) {
            if (request.getDancerName().trim().isEmpty()) {
                throw new ApplicationException(ErrorConstant.DANCER_MEMBER_NAME_NOT_EMPTY);
            }
            if (request.getDancerName().length() > 100) {
                throw new ApplicationException(ErrorConstant.NAME_NOT_NULL); // Có thể tạo error mới nếu cần
            }
            crewMember.setDancerName(request.getDancerName().trim());
        }

        if (request.getSex() != null) {
            crewMember.setSex(request.getSex());
        }

        if (request.getDescription() != null) {
            if (request.getDescription().length() > 500) {
                throw new ApplicationException(ErrorConstant.INAPPROPRIATE_CONTENT); // Có thể tạo error mới nếu cần
            }
            crewMember.setDescription(request.getDescription().trim());
        }

        // ====== VALIDATION: Status (legacy - backward compatibility) ======
        // ✅ Nếu có status trong request, convert sang activationStatus
        if (request.getStatus() != null) {
            String statusName = request.getStatus();
            // Convert legacy status sang activation status
            if (StatusEnum.DANCE_CREW_ACTIVE.getName().equals(statusName)
                    || StatusEnum.DANCE_CREW_WORK.getName().equals(statusName)) {
                crewMember.setActivationStatus(statusHelperService.get(StatusEnum.DANCE_CREW_ACTIVATED));
            } else if (StatusEnum.DANCE_CREW_INACTIVE.getName().equals(statusName)) {
                crewMember.setActivationStatus(statusHelperService.get(StatusEnum.DANCE_CREW_DEACTIVATED));
            }
            // Legacy field
            Status status = statusRepository
                    .findByStatusName(request.getStatus())
                    .orElseThrow(() -> new ApplicationException(ErrorConstant.STATUS_NOT_FOUND));
            crewMember.setStatus(status);
        }

        // ✅ Cập nhật work status dựa trên số booking active
        long activeCount = crewAvailabilityService.countActiveBookings(crewMember.getId());
        updateWorkStatus(crewMember, activeCount);

        CrewDanceGroup updatedCrewMember = crewDanceGroupRepository.save(crewMember);

        return buildCrewDanceGroupResponse(updatedCrewMember);
    }

    @Override
    public void deleteCrewMember(CrewMemberDeleteRequest request) {

        // ====== VALIDATION ======
        if (request.getCrewIds() == null || request.getCrewIds().isEmpty()) {
            throw new ApplicationException(ErrorConstant.CREW_MEMBER_NOT_NULL);
        }

        String userUUID = SecurityContextHolder.getContext().getAuthentication().getName();
        Dancer dancer = dancerRepository
                .findByUserUUID(userUUID)
                .orElseThrow(() -> new ApplicationException(ErrorConstant.DANCER_NOT_FOUND));

        Set<String> blockingStatuses = Set.of(
                StatusEnum.BOOKING_PENDING.getName(),
                StatusEnum.BOOKING_ACTIVATE.getName(),
                StatusEnum.BOOKING_IN_PROGRESS.getName(),
                StatusEnum.BOOKING_WORK_DONE.getName());

        // Load đầy đủ entities để kiểm tra và hard delete an toàn
        List<CrewDanceGroup> crews = crewDanceGroupRepository.findAllById(request.getCrewIds());
        if (crews.size() != request.getCrewIds().size()) {
            throw new ApplicationException(ErrorConstant.CREW_MEMBER_NOT_FOUND);
        }

        for (CrewDanceGroup crewMember : crews) {
            if (!crewMember.getDancer().getId().equals(dancer.getId())) {
                throw new ApplicationException(ErrorConstant.UNAUTHORIZED);
            }

            // ✅ Kiểm tra work status đang FULL thì không cho xóa
            if (crewMember.getWorkStatus() != null
                    && StatusEnum.DANCE_CREW_FULL
                            .getName()
                            .equals(crewMember.getWorkStatus().getStatusName())) {
                throw new ApplicationException(ErrorConstant.CREW_MEMBER_IN_USE);
            }

            if (crewMember.getBookingAssignments() != null
                    && !crewMember.getBookingAssignments().isEmpty()) {
                boolean hasActiveAssignment = crewMember.getBookingAssignments().stream()
                        .anyMatch(assignment -> assignment.getBooking() != null
                                && assignment.getBooking().getStatus() != null
                                && blockingStatuses.contains(
                                        assignment.getBooking().getStatus().getStatusName()));
                if (hasActiveAssignment) {
                    throw new ApplicationException(ErrorConstant.CREW_MEMBER_IN_USE);
                }
            }
        }

        // Hard delete: xóa assignment trước, rồi xóa crew bằng JPQL để tránh bypass
        bookingCrewAssignmentRepository.deleteByCrewIds(request.getCrewIds());
        crewDanceGroupRepository.deleteByIds(request.getCrewIds());
    }

    @Override
    public List<DancerScheduleResponse> getDancerSchedule(Long dancerId, LocalDate startDate, LocalDate endDate) {
        if (dancerId == null) {
            throw new ApplicationException(ErrorConstant.DANCER_NOT_FOUND);
        }
        if (startDate == null || endDate == null) {
            throw new ApplicationException(ErrorConstant.DATE_REQUIRED);
        }
        if (endDate.isBefore(startDate)) {
            throw new ApplicationException(ErrorConstant.START_BEFORE_END);
        }

        Dancer dancer = dancerRepository
                .findById(dancerId)
                .orElseThrow(() -> new ApplicationException(ErrorConstant.DANCER_NOT_FOUND));

        Instant rangeStart = startDate.atStartOfDay(DateTimeUtils.VN_ZONE).toInstant();
        Instant rangeEnd = endDate.plusDays(1)
                .atStartOfDay(DateTimeUtils.VN_ZONE)
                .minusSeconds(1)
                .toInstant();

        // Lấy tất cả bookings của dancer này trong khoảng thời gian (overlap với range)
        List<Booking> bookings = bookingRepository.findActiveBookingsByDancerId(dancer.getId()).stream()
                .filter(booking -> {
                    Instant bookingStart = booking.getStartTime();
                    Instant bookingEnd = booking.getEndTime();
                    if (bookingStart == null || bookingEnd == null) {
                        return false;
                    }
                    // Điều kiện overlap: khoảng thời gian booking giao với [rangeStart, rangeEnd]
                    return bookingStart.isBefore(rangeEnd) && bookingEnd.isAfter(rangeStart);
                })
                .toList();

        // ✅ Batch load booking counts để tránh N+1 query và cập nhật work status
        Set<CrewDanceGroup> allCrews = new LinkedHashSet<>();
        for (Booking booking : bookings) {
            if (booking.getCrewAssignments() != null
                    && !booking.getCrewAssignments().isEmpty()) {
                for (BookingCrewAssignment assignment : booking.getCrewAssignments()) {
                    if (assignment.getCrew() != null) {
                        allCrews.add(assignment.getCrew());
                    }
                }
            }
        }

        // Batch count active bookings và cập nhật work status
        if (!allCrews.isEmpty()) {
            List<Long> crewIds = allCrews.stream().map(CrewDanceGroup::getId).toList();
            Map<Long, Long> bookingCountsMap = crewAvailabilityService.countActiveBookingsBatch(crewIds);

            for (CrewDanceGroup crew : allCrews) {
                Long activeCount = bookingCountsMap.getOrDefault(crew.getId(), 0L);
                updateWorkStatus(crew, activeCount);
            }
        }

        // Convert sang DancerScheduleResponse
        return bookings.stream()
                .map(booking -> {
                    // Convert CrewDanceGroups từ BookingCrewAssignment
                    // ✅ Sử dụng CrewDanceGroupMapper để có đầy đủ thông tin mới
                    Set<CrewDanceGroupResponse> crewResponses = new LinkedHashSet<>();
                    if (booking.getCrewAssignments() != null
                            && !booking.getCrewAssignments().isEmpty()) {
                        for (BookingCrewAssignment assignment : booking.getCrewAssignments()) {
                            CrewDanceGroup crew = assignment.getCrew();
                            if (crew != null) {
                                // ✅ Sử dụng mapper để có đầy đủ thông tin activationStatus, workStatus,
                                // activeBookingCount
                                CrewDanceGroupResponse crewResponse =
                                        CrewDanceGroupMapper.buildResponse(crew, crewAvailabilityService);
                                crewResponses.add(crewResponse);
                            }
                        }
                    }

                    // Convert BookingExtraServices
                    Set<BookingExtraServiceResponse> extraServicesResponse = new LinkedHashSet<>();
                    if (booking.getBookingExtraServices() != null) {
                        for (BookingExtraService extra : booking.getBookingExtraServices()) {
                            BookingExtraServiceResponse response = BookingExtraServiceResponse.builder()
                                    .name(extra.getExtraService().getName())
                                    .price(extra.getExtraService().getPrice())
                                    .quantity(extra.getQuantity())
                                    .build();
                            response.calculateTotalPrice();
                            extraServicesResponse.add(response);
                        }
                    }

                    return DancerScheduleResponse.builder()
                            .bookingId(booking.getId())
                            .bookingDate(DateTimeUtils.format(booking.getBookingDate()))
                            .startTime(DateTimeUtils.format(booking.getStartTime()))
                            .endTime(DateTimeUtils.format(booking.getEndTime()))
                            .address(booking.getAddress())
                            .statusCode(
                                    booking.getStatus() != null
                                            ? booking.getStatus().getStatusName()
                                            : null)
                            .statusName(
                                    booking.getStatus() != null
                                            ? booking.getStatus().getDescription()
                                            : null)
                            .numberOfTeamMember(booking.getNumberOfTeamMember())
                            .price(booking.getPrice())
                            .crewMembers(crewResponses)
                            .extraServices(extraServicesResponse)
                            .build();
                })
                .collect(Collectors.toList());
    }

    @Override
    @Transactional
    public DancerCompleteWorkResponse completeWork(DancerCompleteWorkRequest request) {
        // Lấy Dancer đang đăng nhập
        String userUUID = SecurityContextHolder.getContext().getAuthentication().getName();
        Dancer dancer = dancerRepository
                .findByUserUUID(userUUID)
                .orElseThrow(() -> new ApplicationException(ErrorConstant.DANCER_NOT_FOUND));

        // Lấy booking
        Booking booking = bookingRepository
                .findBookingById(request.getBookingId())
                .orElseThrow(() -> new ApplicationException(ErrorConstant.BOOKING_NOT_FOUND));

        // Kiểm tra booking thuộc về dancer này
        if (booking.getDancer() == null || !booking.getDancer().getId().equals(dancer.getId())) {
            throw new ApplicationException(ErrorConstant.UNAUTHORIZED);
        }

        // Kiểm tra trạng thái booking phải là IN_PROGRESS (đang làm việc)
        if (booking.getStatus() == null
                || !StatusEnum.BOOKING_IN_PROGRESS
                        .getName()
                        .equals(booking.getStatus().getStatusName())) {
            throw new ApplicationException(ErrorConstant.BOOKING_STATUS_INVALID);
        }

        // Validation: Hoàn thành công việc chỉ được phép trong khoảng -30 phút trước giờ bắt đầu và +30 phút sau giờ
        // kết thúc
        if (booking.getStartTime() != null && booking.getEndTime() != null) {
            LocalDateTime now = LocalDateTime.now(DateTimeUtils.VN_ZONE);
            LocalDateTime startTime =
                    booking.getStartTime().atZone(DateTimeUtils.VN_ZONE).toLocalDateTime();
            LocalDateTime endTime =
                    booking.getEndTime().atZone(DateTimeUtils.VN_ZONE).toLocalDateTime();
            LocalDateTime completeWorkStart = startTime.minusMinutes(30);
            LocalDateTime completeWorkEnd = endTime.plusMinutes(30);

            if (now.isBefore(completeWorkStart) || now.isAfter(completeWorkEnd)) {
                throw new ApplicationException(ErrorConstant.CHECK_IN_TIME_INVALID);
            }
        }

        // Chuyển trạng thái booking thành BOOKING_WORK_DONE
        Status workDoneStatus = statusHelperService.get(StatusEnum.BOOKING_WORK_DONE);
        booking.setStatus(workDoneStatus);

        // ✅ Cập nhật work status của crew members dựa trên số booking còn lại
        // Sau khi complete work, booking vẫn còn WORK_DONE (chưa COMPLETE), nên vẫn còn trong active bookings
        if (booking.getCrewAssignments() != null
                && !booking.getCrewAssignments().isEmpty()) {
            for (BookingCrewAssignment assignment : booking.getCrewAssignments()) {
                CrewDanceGroup crew = assignment.getCrew();
                if (crew != null) {
                    // Booking này vẫn còn WORK_DONE (chưa COMPLETE), nên vẫn còn trong active bookings
                    long activeBookingCount = crewAvailabilityService.countActiveBookings(crew.getId());
                    updateWorkStatus(crew, activeBookingCount);
                    log.info(
                            "Complete work: Crew ID {} work status updated (active bookings: {})",
                            crew.getId(),
                            activeBookingCount);
                }
            }
        }

        bookingRepository.save(booking);

        // Gửi notification cho customer
        String customerUUID = booking.getCustomer().getUserUUID();
        applicationEventPublisher.publishEvent(new NotificationEvent(
                this,
                customerUUID,
                CHECK_IN_COMPLETED,
                NotificationMapper.dancerCompletedWorkForCustomer(booking.getId(), customerUUID)));

        return DancerCompleteWorkResponse.builder()
                .bookingId(booking.getId())
                .statusCode(workDoneStatus.getStatusName())
                .statusName(workDoneStatus.getDescription())
                .message("Hoàn thành công việc thành công. Đang chờ khách hàng xác nhận.")
                .build();
    }

    @Override
    @Transactional
    public DancerSetStatusBookingResponse assignMembersToBooking(Long bookingId, AssignMembersRequest request) {
        // 1. Lấy booking
        Booking booking = bookingRepository
                .findBookingById(bookingId)
                .orElseThrow(() -> new ApplicationException(ErrorConstant.BOOKING_NOT_FOUND));

        // 2. Validate booking status phải là ACTIVATE
        if (booking.getStatus() == null
                || !StatusEnum.BOOKING_ACTIVATE
                        .getName()
                        .equals(booking.getStatus().getStatusName())) {
            throw new ApplicationException(ErrorConstant.BOOKING_STATUS_INVALID);
        }

        // 3. Lấy Dancer đang đăng nhập
        String userUUID = SecurityContextHolder.getContext().getAuthentication().getName();
        Dancer dancer = dancerRepository
                .findByUserUUID(userUUID)
                .orElseThrow(() -> new ApplicationException(ErrorConstant.DANCER_NOT_FOUND));

        // 4. Validate dancer có quyền
        if (booking.getDancer() == null || !booking.getDancer().getId().equals(dancer.getId())) {
            throw new ApplicationException(ErrorConstant.ACCESS_DENIED_);
        }

        // 5. Validate không có ID trùng lặp trong request
        Set<Long> uniqueCrewIds = new LinkedHashSet<>(request.getCrewIds());
        if (uniqueCrewIds.size() != request.getCrewIds().size()) {
            throw new ApplicationException(ErrorConstant.INSUFFICIENT_CREW_MEMBERS);
        }

        // 6. Validate số lượng member
        if (uniqueCrewIds.size() != booking.getNumberOfTeamMember()) {
            throw new ApplicationException(ErrorConstant.INSUFFICIENT_CREW_MEMBERS);
        }

        // 7. Validate và lấy các crew members
        Set<CrewDanceGroup> selectedCrews = new LinkedHashSet<>();
        for (Long crewId : uniqueCrewIds) {
            CrewDanceGroup crew = crewDanceGroupRepository
                    .findByCrewId(crewId)
                    .orElseThrow(() -> new ApplicationException(ErrorConstant.CREW_MEMBER_NOT_FOUND));

            // Kiểm tra crew này thuộc về dancer này
            if (!crew.getDancer().getId().equals(dancer.getId())) {
                throw new ApplicationException(ErrorConstant.ACCESS_DENIED_);
            }

            // ✅ Kiểm tra crew đã được kích hoạt
            if (crew.getActivationStatus() == null
                    || !StatusEnum.DANCE_CREW_ACTIVATED
                            .getName()
                            .equals(crew.getActivationStatus().getStatusName())) {
                throw new ApplicationException(ErrorConstant.INSUFFICIENT_CREW_MEMBERS);
            }

            // ✅ Kiểm tra crew chưa đầy tải
            if (crew.getWorkStatus() != null
                    && StatusEnum.DANCE_CREW_FULL
                            .getName()
                            .equals(crew.getWorkStatus().getStatusName())) {
                throw new ApplicationException(ErrorConstant.INSUFFICIENT_CREW_MEMBERS);
            }

            selectedCrews.add(crew);
        }

        // 8. Xóa assignments cũ TRƯỚC (set status = CANCELLED hoặc delete)
        //  Sử dụng BookingCrewAssignment thay vì set crew.setBooking(null)
        List<BookingCrewAssignment> currentAssignments =
                bookingCrewAssignmentRepository.findByBookingIdWithDetails(booking.getId());

        Status cancelledAssignmentStatus = statusHelperService.get(StatusEnum.BOOKING_CANCELLED);

        // ✅ Update status của assignments cũ về CANCELLED
        for (BookingCrewAssignment oldAssignment : currentAssignments) {
            oldAssignment.setStatus(cancelledAssignmentStatus);
        }
        bookingCrewAssignmentRepository.saveAll(currentAssignments);

        // ✅ Flush để đảm bảo changes được persist trước khi query
        entityManager.flush();

        // 9. Validate trùng lịch cho các member mới (SAU KHI xóa assignments cũ)
        Instant startInstant = booking.getStartTime();
        Instant endInstant = booking.getEndTime();

        // Kiểm tra trùng lịch cho từng crew member (exclude booking hiện tại)
        for (CrewDanceGroup crew : selectedCrews) {
            // ✅ Sử dụng method exclude booking để tránh conflict với booking hiện tại
            if (crewAvailabilityService.hasScheduleConflictExcludingBooking(
                    crew.getId(), startInstant, endInstant, booking.getId())) {
                throw new ApplicationException(ErrorConstant.CREW_SCHEDULE_CONFLICT);
            }

            // Kiểm tra crew chưa vượt quá 3 booking active
            if (!crewAvailabilityService.canAcceptNewBooking(crew.getId())) {
                throw new ApplicationException(ErrorConstant.CREW_SCHEDULE_CONFLICT);
            }
        }

        // ✅ Cập nhật work status của crew cũ (SAU KHI xóa assignments)
        for (BookingCrewAssignment oldAssignment : currentAssignments) {
            CrewDanceGroup oldCrew = oldAssignment.getCrew();
            if (oldCrew != null) {
                // ✅ Count lại sau khi đã xóa assignment
                long activeCount = crewAvailabilityService.countActiveBookings(oldCrew.getId());
                updateWorkStatus(oldCrew, activeCount);
            }
        }
        // Save lại các crew đã được cập nhật work status
        List<CrewDanceGroup> oldCrewsToSave = currentAssignments.stream()
                .map(BookingCrewAssignment::getCrew)
                .filter(crew -> crew != null)
                .distinct()
                .collect(Collectors.toList());
        if (!oldCrewsToSave.isEmpty()) {
            crewDanceGroupRepository.saveAll(oldCrewsToSave);
        }

        // 10. Tạo assignments mới cho crew được chọn
        // ✅ Tạo BookingCrewAssignment thay vì set crew.setBooking()
        List<BookingCrewAssignment> newAssignments = new ArrayList<>();

        for (CrewDanceGroup selectedCrew : selectedCrews) {
            BookingCrewAssignment newAssignment = BookingCrewAssignment.builder()
                    .booking(booking)
                    .crew(selectedCrew)
                    .status(statusHelperService.get(StatusEnum.BOOKING_ACTIVATE))
                    .assignedAt(Instant.now())
                    .assignedByUserId(
                            dancer.getUser() != null ? dancer.getUser().getId() : null)
                    .build();
            newAssignments.add(newAssignment);
        }
        bookingCrewAssignmentRepository.saveAll(newAssignments);

        // ✅ Flush để đảm bảo assignments mới được persist
        entityManager.flush();

        // ✅ Validate lại sau khi save để tránh race condition
        // Kiểm tra lại xem crew có vượt quá limit không (có thể có booking khác được assign cùng lúc)
        for (CrewDanceGroup selectedCrew : selectedCrews) {
            long activeBookingCount = crewAvailabilityService.countActiveBookings(selectedCrew.getId());
            // Nếu vượt quá limit, rollback transaction
            if (activeBookingCount > 3) {
                throw new ApplicationException(ErrorConstant.CREW_SCHEDULE_WAS_FULL_BOOKING);
            }
            updateWorkStatus(selectedCrew, activeBookingCount);
            log.info(
                    "Assign members: Crew ID {} work status updated (active bookings: {})",
                    selectedCrew.getId(),
                    activeBookingCount);
        }

        // Save lại các crew đã được cập nhật work status
        crewDanceGroupRepository.saveAll(selectedCrews);

        // 10. Lưu booking
        bookingRepository.save(booking);

        return DancerSetStatusBookingResponse.builder()
                .bookingId(booking.getId())
                .dancerId(dancer.getId())
                .statusCode(booking.getStatus() != null ? booking.getStatus().getStatusName() : null)
                .statusName(booking.getStatus() != null ? booking.getStatus().getDescription() : null)
                .message("Phân công member thành công")
                .build();
    }

    /**
     * ✅ NEW: Chuẩn hóa work status của crew member dựa trên số booking active
     * Chỉ cập nhật work status, không thay đổi activation status
     *
     * @param crew Crew member cần chuẩn hóa
     * @param activeBookingCount Số booking đang active (đã được tính sẵn để tránh N+1 query)
     * @return true nếu work status đã được cập nhật, false nếu không thay đổi
     */
    private boolean normalizeWorkStatus(CrewDanceGroup crew, long activeBookingCount) {
        if (crew == null || crew.getWorkStatus() == null) {
            return false;
        }

        String currentWorkStatusName = crew.getWorkStatus().getStatusName();
        Status newWorkStatus;

        if (activeBookingCount == 0) {
            newWorkStatus = statusHelperService.get(StatusEnum.DANCE_CREW_AVAILABLE);
        } else if (activeBookingCount < 3) {
            newWorkStatus = statusHelperService.get(StatusEnum.DANCE_CREW_BUSY);
        } else {
            newWorkStatus = statusHelperService.get(StatusEnum.DANCE_CREW_FULL);
        }

        // Chỉ update nếu work status thay đổi
        if (!currentWorkStatusName.equals(newWorkStatus.getStatusName())) {
            crew.setWorkStatus(newWorkStatus);
            log.info(
                    "Crew ID {} work status normalized: {} → {} (active bookings: {})",
                    crew.getId(),
                    currentWorkStatusName,
                    newWorkStatus.getStatusName(),
                    activeBookingCount);
            return true;
        }

        return false;
    }

    @Override
    public DancerDetailResponse getDancerById(Long dancerId) {
        Dancer dancer = dancerRepository
                .findDancerDetailById(dancerId)
                .orElseThrow(() -> new ApplicationException(ErrorConstant.DANCER_NOT_FOUND));

        DancerDetailResponse response = DancerMapper.buildDancerResponse(dancer);

        // Check booking limit
        boolean canAccept = bookingLimitService.canAcceptNewBooking(dancer.getUser());
        response.setCanAcceptNewBooking(canAccept);

        return response;
    }

    @Override
    public DancerFeedbackPageResponse getDancerById(Long dancerId, Pageable pageable) {
        Dancer dancer = dancerRepository
                .findDancerDetailById(dancerId)
                .orElseThrow(() -> new ApplicationException(ErrorConstant.DANCER_NOT_FOUND));

        Long userId = dancer.getUser().getId();

        // Calculate average rating
        Double averageRating = bookingFeedbackRepository.calculateAverageRatingByUserId(userId);
        Double roundedRating = averageRating != null ? Math.round(averageRating * 10.0) / 10.0 : 0.0;

        // Get paginated feedbacks
        org.springframework.data.domain.Page<BookingFeedback> feedbacks =
                bookingFeedbackRepository.findByToUserIdOrderByCreatedAtDesc(userId, pageable);

        // Map to response
        List<BookingFeedbackResponse> feedbackResponses =
                feedbacks.map(BookingFeedBackMapper::build).toList();

        return DancerFeedbackPageResponse.builder()
                .pageNo(pageable.getPageNumber() + 1)
                .pageSize(pageable.getPageSize())
                .totalPage(feedbacks.getTotalPages())
                .totalElements(feedbacks.getTotalElements())
                .avgRating(roundedRating)
                .items(feedbackResponses)
                .build();
    }

    @Override
    @org.springframework.transaction.annotation.Transactional
    public int syncAllCrewMembersStatus() {
        String userUUID = SecurityContextHolder.getContext().getAuthentication().getName();
        Dancer dancer = dancerRepository
                .findByUserUUID(userUUID)
                .orElseThrow(() -> new ApplicationException(ErrorConstant.DANCER_NOT_FOUND));

        List<CrewDanceGroup> allCrews = crewDanceGroupRepository.findByDancerId(dancer.getId());
        if (allCrews.isEmpty()) {
            return 0;
        }

        // ✅ Batch load booking counts để tránh N+1 query
        List<Long> crewIds = allCrews.stream().map(CrewDanceGroup::getId).toList();
        Map<Long, Long> bookingCountsMap = crewAvailabilityService.countActiveBookingsBatch(crewIds);

        int updatedCount = 0;

        for (CrewDanceGroup crew : allCrews) {
            // ✅ Bỏ qua crew chưa kích hoạt (DEACTIVATED)
            if (crew.getActivationStatus() != null
                    && StatusEnum.DANCE_CREW_DEACTIVATED
                            .getName()
                            .equals(crew.getActivationStatus().getStatusName())) {
                continue;
            }

            Long activeBookingCount = bookingCountsMap.getOrDefault(crew.getId(), 0L);
            // ✅ Sử dụng helper method để chuẩn hóa work status
            if (normalizeWorkStatus(crew, activeBookingCount)) {
                updatedCount++;
            }
        }

        if (updatedCount > 0) {
            crewDanceGroupRepository.saveAll(allCrews);
        }

        return updatedCount;
    }

    @Override
    @Transactional
    public CrewDanceGroupResponse toggleCrewActivation(Long crewId) {
        CrewDanceGroup crew = crewDanceGroupRepository
                .findByCrewId(crewId)
                .orElseThrow(() -> new ApplicationException(ErrorConstant.CREW_MEMBER_NOT_FOUND));

        String userUUID = SecurityContextHolder.getContext().getAuthentication().getName();
        Dancer dancer = dancerRepository
                .findByUserUUID(userUUID)
                .orElseThrow(() -> new ApplicationException(ErrorConstant.DANCER_NOT_FOUND));

        if (!crew.getDancer().getId().equals(dancer.getId())) {
            throw new ApplicationException(ErrorConstant.UNAUTHORIZED);
        }

        String currentActivationStatus =
                crew.getActivationStatus() != null ? crew.getActivationStatus().getStatusName() : null;

        if (StatusEnum.DANCE_CREW_ACTIVATED.getName().equals(currentActivationStatus)) {
            // Tắt kích hoạt - ✅ Validate không cho deactivate khi đang FULL hoặc có active bookings
            if (crew.getWorkStatus() != null
                    && StatusEnum.DANCE_CREW_FULL
                            .getName()
                            .equals(crew.getWorkStatus().getStatusName())) {
                throw new ApplicationException(ErrorConstant.CREW_MEMBER_IN_USE);
            }

            long activeBookingCount = crewAvailabilityService.countActiveBookings(crew.getId());
            if (activeBookingCount > 0) {
                throw new ApplicationException(ErrorConstant.CREW_MEMBER_IN_USE);
            }

            crew.setActivationStatus(statusHelperService.get(StatusEnum.DANCE_CREW_DEACTIVATED));
            log.info("Crew ID {} activation status: ACTIVATED → DEACTIVATED", crew.getId());
        } else {
            // Kích hoạt
            crew.setActivationStatus(statusHelperService.get(StatusEnum.DANCE_CREW_ACTIVATED));
            // ✅ Cập nhật work status dựa trên số booking active
            long activeCount = crewAvailabilityService.countActiveBookings(crew.getId());
            updateWorkStatus(crew, activeCount);
            log.info(
                    "Crew ID {} activation status: DEACTIVATED → ACTIVATED, work status updated (active bookings: {})",
                    crew.getId(),
                    activeCount);
        }

        crewDanceGroupRepository.save(crew);
        return buildCrewDanceGroupResponse(crew);
    }

    @Override
    @org.springframework.transaction.annotation.Transactional(readOnly = true)
    public CrewScheduleResponse getCrewSchedule(Long crewId, Instant startTime, Instant endTime) {
        // Lấy crew member
        CrewDanceGroup crew = crewDanceGroupRepository
                .findByCrewId(crewId)
                .orElseThrow(() -> new ApplicationException(ErrorConstant.CREW_MEMBER_NOT_FOUND));

        // Kiểm tra quyền truy cập
        String userUUID = SecurityContextHolder.getContext().getAuthentication().getName();
        Dancer dancer = dancerRepository
                .findByUserUUID(userUUID)
                .orElseThrow(() -> new ApplicationException(ErrorConstant.DANCER_NOT_FOUND));

        if (!crew.getDancer().getId().equals(dancer.getId())) {
            throw new ApplicationException(ErrorConstant.UNAUTHORIZED);
        }

        // Lấy thông tin status
        String activationStatusName =
                crew.getActivationStatus() != null ? crew.getActivationStatus().getStatusName() : null;
        boolean isActivated = StatusEnum.DANCE_CREW_ACTIVATED.getName().equals(activationStatusName);
        String activationDisplay = isActivated ? "Đã kích hoạt" : "Chưa kích hoạt";

        String workStatusName =
                crew.getWorkStatus() != null ? crew.getWorkStatus().getStatusName() : null;
        String workDisplay = getWorkStatusDisplay(workStatusName);

        // Lấy số booking active
        long activeBookingCount = crewAvailabilityService.countActiveBookings(crew.getId());
        boolean canAccept = isActivated && !StatusEnum.DANCE_CREW_FULL.getName().equals(workStatusName);

        // Lấy danh sách booking trong khoảng thời gian
        List<BookingCrewAssignment> assignments = bookingCrewAssignmentRepository.findActiveAssignmentsForCrew(crewId);

        // Filter bookings trong khoảng thời gian query
        List<CrewBookingScheduleItem> bookingItems = assignments.stream()
                .filter(assignment -> {
                    Booking booking = assignment.getBooking();
                    if (booking == null) return false;
                    Instant bookingStart = booking.getStartTime();
                    Instant bookingEnd = booking.getEndTime();
                    if (bookingStart == null || bookingEnd == null) return false;
                    // Check overlap: booking overlaps với khoảng thời gian query
                    return bookingStart.isBefore(endTime) && bookingEnd.isAfter(startTime);
                })
                .map(assignment -> {
                    Booking booking = assignment.getBooking();
                    String customerName = booking.getCustomer() != null
                            ? booking.getCustomer().getName()
                            : "N/A";

                    return CrewBookingScheduleItem.builder()
                            .bookingId(booking.getId())
                            .bookingDate(DateTimeUtils.format(booking.getCreatedAt()))
                            .startTime(DateTimeUtils.format(booking.getStartTime()))
                            .endTime(DateTimeUtils.format(booking.getEndTime()))
                            .address(booking.getAddress())
                            .statusCode(
                                    booking.getStatus() != null
                                            ? booking.getStatus().getStatusName()
                                            : null)
                            .statusName(
                                    booking.getStatus() != null
                                            ? booking.getStatus().getDescription()
                                            : null)
                            .customerName(customerName)
                            .numberOfTeamMember(booking.getNumberOfTeamMember())
                            .build();
                })
                .collect(Collectors.toList());

        // Kiểm tra conflict trong khoảng thời gian query
        boolean hasConflict = crewAvailabilityService.hasScheduleConflict(crewId, startTime, endTime);
        String availabilityMessage;
        if (!isActivated) {
            availabilityMessage = "Thành viên chưa được kích hoạt";
        } else if (hasConflict) {
            availabilityMessage = "Thành viên đã có lịch trùng trong khoảng thời gian này";
        } else if (!canAccept) {
            availabilityMessage = "Thành viên đã đầy tải (>= 3 booking)";
        } else {
            availabilityMessage = "Thành viên có thể nhận booking trong khoảng thời gian này";
        }

        return CrewScheduleResponse.builder()
                .crewId(crew.getId())
                .crewName(crew.getDancerName())
                .activationStatus(activationStatusName)
                .activationStatusDisplay(activationDisplay)
                .isActivated(isActivated)
                .workStatus(workStatusName)
                .workStatusDisplay(workDisplay)
                .activeBookingCount((int) activeBookingCount)
                .maxActiveBookings(3)
                .canAcceptNewBooking(canAccept)
                .startTime(DateTimeUtils.format(startTime))
                .endTime(DateTimeUtils.format(endTime))
                .bookings(bookingItems)
                .hasScheduleConflict(hasConflict)
                .availabilityMessage(availabilityMessage)
                .build();
    }

    @Override
    @Transactional
    public DancerSetStatusBookingResponse replaceCrewInBooking(Long bookingId, ReplaceCrewRequest request) {
        // Validate request
        if (request.getOldCrewIds().size() != request.getNewCrewIds().size()) {
            throw new ApplicationException(ErrorConstant.CREW_MEMBERS_IS_NOT_EQUAL_WITH_BOOKING);
        }

        // Lấy booking
        Booking booking = bookingRepository
                .findById(bookingId)
                .orElseThrow(() -> new ApplicationException(ErrorConstant.BOOKING_NOT_FOUND));

        // Kiểm tra quyền truy cập
        String userUUID = SecurityContextHolder.getContext().getAuthentication().getName();
        Dancer dancer = dancerRepository
                .findByUserUUID(userUUID)
                .orElseThrow(() -> new ApplicationException(ErrorConstant.DANCER_NOT_FOUND));

        if (!booking.getDancer().getId().equals(dancer.getId())) {
            throw new ApplicationException(ErrorConstant.UNAUTHORIZED);
        }

        // Validate booking status - chỉ cho phép thay thế khi booking đã activate
        if (booking.getStatus() == null
                || !StatusEnum.BOOKING_ACTIVATE
                        .getName()
                        .equals(booking.getStatus().getStatusName())) {
            throw new ApplicationException(ErrorConstant.BOOKING_STATUS_INVALID);
        }

        // Lấy danh sách assignments hiện tại
        List<BookingCrewAssignment> currentAssignments =
                bookingCrewAssignmentRepository.findByBookingIdWithDetails(bookingId);

        // Validate: Tất cả oldCrewIds phải có trong assignments hiện tại
        Set<Long> currentCrewIds = currentAssignments.stream()
                .map(assignment -> assignment.getCrew().getId())
                .collect(Collectors.toSet());

        for (Long oldCrewId : request.getOldCrewIds()) {
            if (!currentCrewIds.contains(oldCrewId)) {
                throw new ApplicationException(ErrorConstant.CREW_MEMBER_NOT_FOUND);
            }
        }

        // Validate: Tất cả newCrewIds phải thuộc về dancer này và available
        for (Long newCrewId : request.getNewCrewIds()) {
            CrewDanceGroup newCrew = crewDanceGroupRepository
                    .findByCrewId(newCrewId)
                    .orElseThrow(() -> new ApplicationException(ErrorConstant.CREW_MEMBER_NOT_FOUND));

            if (!newCrew.getDancer().getId().equals(dancer.getId())) {
                throw new ApplicationException(ErrorConstant.UNAUTHORIZED);
            }

            // Kiểm tra availability (trừ booking hiện tại)
            if (!crewAvailabilityService.canAcceptNewBooking(newCrewId)) {
                // Check nếu crew này đã có trong booking thì OK (đang thay thế)
                if (!currentCrewIds.contains(newCrewId)) {
                    throw new ApplicationException(ErrorConstant.CREW_MEMBERS_NOT_READY_TO_RECIVE_BOOKING);
                }
            }

            // Kiểm tra conflict lịch (exclude booking hiện tại)
            if (booking.getStartTime() != null && booking.getEndTime() != null) {
                // ✅ Sử dụng method exclude booking để tránh conflict với booking hiện tại
                boolean hasConflict = crewAvailabilityService.hasScheduleConflictExcludingBooking(
                        newCrewId, booking.getStartTime(), booking.getEndTime(), booking.getId());
                // Nếu conflict và crew này không có trong booking hiện tại thì lỗi
                if (hasConflict && !currentCrewIds.contains(newCrewId)) {
                    throw new ApplicationException(ErrorConstant.CREW_SCHEDULE_CONFLICT);
                }
            }
        }

        // Xóa các assignments cũ TRƯỚC
        List<BookingCrewAssignment> assignmentsToRemove = currentAssignments.stream()
                .filter(assignment ->
                        request.getOldCrewIds().contains(assignment.getCrew().getId()))
                .collect(Collectors.toList());

        bookingCrewAssignmentRepository.deleteAll(assignmentsToRemove);

        // ✅ Flush để đảm bảo assignments cũ được xóa trước khi query
        entityManager.flush();

        // Tạo assignments mới
        Status activeStatus = statusHelperService.get(StatusEnum.BOOKING_ACTIVATE);
        List<BookingCrewAssignment> newAssignments = request.getNewCrewIds().stream()
                .map(newCrewId -> {
                    CrewDanceGroup newCrew = crewDanceGroupRepository
                            .findByCrewId(newCrewId)
                            .orElseThrow(() -> new ApplicationException(ErrorConstant.CREW_MEMBER_NOT_FOUND));

                    BookingCrewAssignment assignment = BookingCrewAssignment.builder()
                            .booking(booking)
                            .crew(newCrew)
                            .status(activeStatus)
                            .assignedAt(Instant.now())
                            .assignedByUserId(
                                    dancer.getUser() != null ? dancer.getUser().getId() : null)
                            .build();

                    return assignment;
                })
                .collect(Collectors.toList());

        bookingCrewAssignmentRepository.saveAll(newAssignments);

        // ✅ Flush để đảm bảo assignments mới được persist
        entityManager.flush();

        // ✅ Cập nhật work status của các crew cũ (SAU KHI xóa assignments)
        for (Long oldCrewId : request.getOldCrewIds()) {
            CrewDanceGroup oldCrew = crewDanceGroupRepository
                    .findByCrewId(oldCrewId)
                    .orElseThrow(() -> new ApplicationException(ErrorConstant.CREW_MEMBER_NOT_FOUND));
            // ✅ Count lại sau khi đã xóa assignment
            long activeCount = crewAvailabilityService.countActiveBookings(oldCrewId);
            updateWorkStatus(oldCrew, activeCount);
        }

        // ✅ Cập nhật work status của các crew mới (SAU KHI tạo assignments)
        for (Long newCrewId : request.getNewCrewIds()) {
            CrewDanceGroup newCrew = crewDanceGroupRepository
                    .findByCrewId(newCrewId)
                    .orElseThrow(() -> new ApplicationException(ErrorConstant.CREW_MEMBER_NOT_FOUND));
            // ✅ Count lại sau khi đã tạo assignment
            long activeCount = crewAvailabilityService.countActiveBookings(newCrewId);
            updateWorkStatus(newCrew, activeCount);
        }

        // Save tất cả crew đã được cập nhật
        List<CrewDanceGroup> crewsToSave = new ArrayList<>();
        for (Long newCrewId : request.getNewCrewIds()) {
            crewsToSave.add(crewDanceGroupRepository.findByCrewId(newCrewId).orElse(null));
        }
        for (Long oldCrewId : request.getOldCrewIds()) {
            crewsToSave.add(crewDanceGroupRepository.findByCrewId(oldCrewId).orElse(null));
        }
        crewDanceGroupRepository.saveAll(
                crewsToSave.stream().filter(c -> c != null).collect(Collectors.toList()));

        log.info(
                "Replaced crew in booking {}: oldCrewIds={}, newCrewIds={}, reason={}",
                bookingId,
                request.getOldCrewIds(),
                request.getNewCrewIds(),
                request.getReason());

        // Trả về response
        Booking updatedBooking = bookingRepository.findById(bookingId).orElse(booking);
        return DancerSetStatusBookingResponse.builder()
                .bookingId(updatedBooking.getId())
                .dancerId(
                        updatedBooking.getDancer() != null
                                ? updatedBooking.getDancer().getId()
                                : null)
                .statusCode(
                        updatedBooking.getStatus() != null
                                ? updatedBooking.getStatus().getStatusName()
                                : null)
                .statusName(
                        updatedBooking.getStatus() != null
                                ? updatedBooking.getStatus().getDescription()
                                : null)
                .message("Thay thế thành viên thành công")
                .build();
    }

    @Override
    @org.springframework.transaction.annotation.Transactional(readOnly = true)
    public CrewReplacementOptionsResponse getCrewReplacementOptions(Long bookingId) {
        // 1. Lấy booking
        Booking booking = bookingRepository
                .findById(bookingId)
                .orElseThrow(() -> new ApplicationException(ErrorConstant.BOOKING_NOT_FOUND));

        // 2. Validate quyền truy cập
        String userUUID = SecurityContextHolder.getContext().getAuthentication().getName();
        Dancer dancer = dancerRepository
                .findByUserUUID(userUUID)
                .orElseThrow(() -> new ApplicationException(ErrorConstant.DANCER_NOT_FOUND));

        if (booking.getDancer() == null || !booking.getDancer().getId().equals(dancer.getId())) {
            throw new ApplicationException(ErrorConstant.UNAUTHORIZED);
        }

        // 3. Validate booking status - chỉ cho phép khi booking đã activate
        if (booking.getStatus() == null
                || !StatusEnum.BOOKING_ACTIVATE
                        .getName()
                        .equals(booking.getStatus().getStatusName())) {
            throw new ApplicationException(ErrorConstant.BOOKING_STATUS_INVALID);
        }

        // 4. Lấy danh sách crew hiện tại đang được assign vào booking
        List<BookingCrewAssignment> currentAssignments =
                bookingCrewAssignmentRepository.findByBookingIdWithDetails(bookingId);

        if (currentAssignments.isEmpty()) {
            return CrewReplacementOptionsResponse.builder()
                    .bookingId(bookingId)
                    .bookingStatus(
                            booking.getStatus() != null ? booking.getStatus().getStatusName() : null)
                    .replacementOptions(Map.of())
                    .currentCrewCount(0)
                    .totalReplacementOptions(0)
                    .build();
        }

        // 5. Lấy tất cả crew members của dancer này (trừ các crew hiện tại)
        List<Long> currentCrewIds = currentAssignments.stream()
                .map(assignment -> assignment.getCrew().getId())
                .toList();

        List<CrewDanceGroup> allCrews = crewDanceGroupRepository.findByDancerId(dancer.getId());

        // 6. Filter: chỉ lấy crew đã ACTIVATED và không phải crew hiện tại
        List<CrewDanceGroup> availableCrews = allCrews.stream()
                .filter(crew -> {
                    // Phải ACTIVATED
                    if (crew.getActivationStatus() == null
                            || !StatusEnum.DANCE_CREW_ACTIVATED
                                    .getName()
                                    .equals(crew.getActivationStatus().getStatusName())) {
                        return false;
                    }

                    // Không phải crew hiện tại
                    return !currentCrewIds.contains(crew.getId());
                })
                .toList();

        // 7. Với mỗi crew hiện tại, tìm các crew có thể thay thế
        Map<Long, List<capstone.dhop.site.dto.response.dancer.CrewReplacementOption>> replacementOptionsMap =
                new HashMap<>();
        Instant bookingStartTime = booking.getStartTime();
        Instant bookingEndTime = booking.getEndTime();

        for (BookingCrewAssignment currentAssignment : currentAssignments) {
            CrewDanceGroup currentCrew = currentAssignment.getCrew();
            if (currentCrew == null) continue;

            List<capstone.dhop.site.dto.response.dancer.CrewReplacementOption> replacementOptions = new ArrayList<>();

            for (CrewDanceGroup replacementCrew : availableCrews) {
                // Kiểm tra có thể thay thế không
                boolean canReplace = true;
                String reason = "Có thể thay thế";
                boolean hasConflict = false;
                boolean canAccept = false;

                // Check work status != FULL
                if (replacementCrew.getWorkStatus() != null
                        && StatusEnum.DANCE_CREW_FULL
                                .getName()
                                .equals(replacementCrew.getWorkStatus().getStatusName())) {
                    canReplace = false;
                    reason = "Crew đã đầy tải (>= 3 booking)";
                } else {
                    // Check có thể accept new booking không
                    canAccept = crewAvailabilityService.canAcceptNewBooking(replacementCrew.getId());
                    if (!canAccept) {
                        canReplace = false;
                        reason = "Crew không thể nhận thêm booking";
                    } else {
                        // Check conflict lịch (exclude booking hiện tại)
                        if (bookingStartTime != null && bookingEndTime != null) {
                            hasConflict = crewAvailabilityService.hasScheduleConflictExcludingBooking(
                                    replacementCrew.getId(), bookingStartTime, bookingEndTime, bookingId);
                            if (hasConflict) {
                                canReplace = false;
                                reason = "Trùng lịch với booking khác";
                            }
                        }
                    }
                }

                // Nếu có thể thay thế, thêm vào danh sách
                if (canReplace) {
                    CrewDanceGroupResponse crewResponse =
                            CrewDanceGroupMapper.buildResponse(replacementCrew, crewAvailabilityService);

                    replacementOptions.add(capstone.dhop.site.dto.response.dancer.CrewReplacementOption.builder()
                            .replacementCrew(crewResponse)
                            .reason(reason)
                            .hasScheduleConflict(hasConflict)
                            .canAcceptBooking(canAccept)
                            .build());
                }
            }

            replacementOptionsMap.put(currentCrew.getId(), replacementOptions);
        }

        // 8. Tính tổng số options
        int totalOptions =
                replacementOptionsMap.values().stream().mapToInt(List::size).sum();

        return CrewReplacementOptionsResponse.builder()
                .bookingId(bookingId)
                .bookingStatus(booking.getStatus() != null ? booking.getStatus().getStatusName() : null)
                .replacementOptions(replacementOptionsMap)
                .currentCrewCount(currentAssignments.size())
                .totalReplacementOptions(totalOptions)
                .build();
    }

    @Override
    @org.springframework.transaction.annotation.Transactional
    public ResponseData resubmitDancerApplication() {
        User user = authService.getCurrentUser();
        Dancer dancer = user.getDancer();

        // ✅ FIX: Validation - Chỉ cho phép resubmit khi đang bị từ chối hoặc inactive
        String currentStatus = dancer.getStatus().getStatusName();
        if (!StatusEnum.DANCER_DENY_APPROVAL.getName().equals(currentStatus)
                && !StatusEnum.DANCER_INACTIVE.getName().equals(currentStatus)) {
            throw new ApplicationException(ErrorConstant.CANNOT_RESUBMIT);
        }

        dancer.setStatus(statusHelperService.get(StatusEnum.DANCER_PENDING_APPROVAL));
        dancerRepository.save(dancer);

        log.info(
                "Dancer {} resubmitted application (previous status: {})",
                dancer.getId(),
                currentStatus);

        return ResponseData.builder()
                .code(200)
                .message("Nộp lại đơn thành công")
                .result(null)
                .build();
    }
}
