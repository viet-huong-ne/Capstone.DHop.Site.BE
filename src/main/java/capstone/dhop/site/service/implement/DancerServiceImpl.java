package capstone.dhop.site.service.implement;

import static capstone.dhop.site.model.enums.NotificationEventEnum.*;

import capstone.dhop.site.dto.ResponseData;
import capstone.dhop.site.dto.request.dancer.*;
import capstone.dhop.site.dto.request.user.UserUpdateProfile;
import capstone.dhop.site.dto.response.booking.BookingFeedbackResponse;
import capstone.dhop.site.dto.response.dancer.*;
import capstone.dhop.site.dto.response.extra_service.BookingExtraServiceResponse;
import capstone.dhop.site.event.NotificationEvent;
import capstone.dhop.site.event.UserProfileUpdateEvent;
import capstone.dhop.site.exception.ApplicationException;
import capstone.dhop.site.exception.ErrorConstant;
import capstone.dhop.site.mapper.BookingFeedBackMapper;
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
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
@Slf4j(topic = "Dancer Service")
@org.springframework.transaction.annotation.Transactional
class DancerServiceImpl implements DancerService {
    private final DancerRepository dancerRepository;
    private final UserRepository userRepository;
    private final CrewDanceGroupRepository crewDanceGroupRepository;
    private final BookingRepository bookingRepository;
    private final StatusRepository statusRepository;
    private final StatusHelperService statusHelperService;
    private final ApplicationEventPublisher applicationEventPublisher;
    private final WalletRepository walletRepository;
    private final WalletTransactionRepository walletTransactionRepository;
    private final BookingLimitService bookingLimitService;
    private final UserUnavailableService userUnavailableService;
    private final AuthService authService;
    private final BookingFeedbackRepository bookingFeedbackRepository;

    @Override
    public void dancerUpdateProfile(UserUpdateProfile request) {
        String userUUID = SecurityContextHolder.getContext().getAuthentication().getName();
        Dancer dancer = dancerRepository
                .findByUserUUID(userUUID)
                .orElseThrow(() -> new ApplicationException(ErrorConstant.DANCER_NOT_FOUND));
        dancer.setAbout(request.getBio());

        DancerProfile profile;
        if (dancer.getProfiles().isEmpty()) {
            profile = DancerProfile.builder().dancer(dancer).build();
            dancer.getProfiles().add(profile);
        } else {
            profile = dancer.getProfiles().iterator().next();
        }

        profile.updatePerformances(request.getPerformances());
        profile.updateAchievements(request.getAchievements());
        profile.updateExperiences(request.getExperiences());
    }

    @Override
    public void dancerUpdateInformation(DancerUpdateRequest request) {
        Dancer dancer = dancerRepository
                .findByUserUUID(
                        SecurityContextHolder.getContext().getAuthentication().getName())
                .orElseThrow(() -> new ApplicationException(ErrorConstant.DANCER_NOT_FOUND));

        User user = dancer.getUser();
        userRepository.updateBasicInfo(user.getId(), request.getName(), request.getAvatar(), request.getPhone());

        dancerRepository.updateBasicInfo(
                dancer.getId(),
                request.getDanceGroupName(),
                request.getPrice(),
                request.getTeamSize(),
                request.getBankAccount(),
                request.getYearExperience());

        dancerRepository.deleteDanceTypes(dancer.getId());
        if (!request.getDanceType().isEmpty()) {
            dancerRepository.insertDanceTypes(dancer.getId(), request.getDanceType());
        }

        dancerRepository.deleteAreas(dancer.getId());
        if (!request.getArea().isEmpty()) {
            dancerRepository.insertAreas(dancer.getId(), request.getArea());
        }

        applicationEventPublisher.publishEvent(
                new UserProfileUpdateEvent(this, user.getUserUUID(), user.getAvatar(), user.getName()));
    }

    @Override
    public DancerSetStatusBookingResponse applyBookingForDancer(DancerSetStatusBookingRequest request) {

        // 1. Kiểm tra tồn tại Booking và tải đối tượng Booking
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
        return DancerSetStatusBookingResponse.builder()
                .bookingId(booking.getId())
                .dancerId(dancer.getId())
                .statusCode(activateStatus.getStatusName())
                .statusName(activateStatus.getDescription())
                .message("Booking đã được chấp nhận thành công")
                .build();
    }

    @Override
    public DancerSetStatusBookingResponse rejectBookingForDancer(DancerSetStatusBookingRequest request) {

        // 1. Kiểm tra tồn tại Booking và tải đối tượng Booking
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

        // 6. Cập nhật status của crew members về DANCE_CREW_ACTIVE (nếu có)
        Status crewActiveStatus = statusHelperService.get(StatusEnum.DANCE_CREW_ACTIVE);
        if (booking.getCrewDanceGroups() != null) {
            for (CrewDanceGroup crew : booking.getCrewDanceGroups()) {
                crew.setStatus(crewActiveStatus);
                // Nếu có link về member gốc, cập nhật status member gốc
                if (crew.getOriginalCrew() != null) {
                    crew.getOriginalCrew().setStatus(crewActiveStatus);
                }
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

        // 5. Cập nhật status của crew members thành DANCE_CREW_WORK khi bắt đầu làm việc
        // Đây là lần đầu tiên crew status chuyển sang WORK (khi booking status = BOOKING_IN_PROGRESS)
        Status crewWorkStatus = statusHelperService.get(StatusEnum.DANCE_CREW_WORK);
        if (booking.getCrewDanceGroups() != null) {
            for (CrewDanceGroup crew : booking.getCrewDanceGroups()) {
                String oldStatus = crew.getStatus() != null ? crew.getStatus().getStatusName() : "null";
                crew.setStatus(crewWorkStatus);
                log.info(
                        "Crew ID: {} status changed: {} → {} (Booking ID: {} - Start Work)",
                        crew.getId(),
                        oldStatus,
                        crewWorkStatus.getStatusName(),
                        booking.getId());
                // Nếu có link về member gốc, cập nhật status member gốc
                if (crew.getOriginalCrew() != null) {
                    crew.getOriginalCrew().setStatus(crewWorkStatus);
                    log.info(
                            "Original Crew ID: {} status changed: {} → {} (Booking ID: {} - Start Work)",
                            crew.getOriginalCrew().getId(),
                            oldStatus,
                            crewWorkStatus.getStatusName(),
                            booking.getId());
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

        // 4.2. Đếm số lượng crew members hiện tại (chỉ tính crew gốc, không tính crew đang trong booking)
        long activeCrewCount = dancer.getCrewDanceGroups().stream()
                .filter(crew -> crew.getBooking() == null)
                .count();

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

        CrewDanceGroup crewMember = CrewDanceGroup.builder()
                .dancer(dancer)
                .dancerName(request.getDancerName().trim())
                .sex(request.isSex())
                .description(
                        request.getDescription() != null
                                ? request.getDescription().trim()
                                : null)
                .status(statusHelperService.get(StatusEnum.DANCE_CREW_ACTIVE))
                .build();

        CrewDanceGroup savedCrewMember = crewDanceGroupRepository.save(crewMember);

        return CrewDanceGroupResponse.builder()
                .crewId(savedCrewMember.getId())
                .dancerName(savedCrewMember.getDancerName())
                .sex(savedCrewMember.isSex())
                .description(savedCrewMember.getDescription())
                .dancerStatus(
                        savedCrewMember.getStatus() != null
                                ? savedCrewMember.getStatus().getDescription()
                                : null)
                .statusEnumName(
                        savedCrewMember.getStatus() != null
                                ? savedCrewMember.getStatus().getStatusName()
                                : null)
                .dancerId(savedCrewMember.getDancer().getId())
                .build();
    }

    @Override
    public List<CrewDanceGroupResponse> getAllCrewMembers() {

        String userUUID = SecurityContextHolder.getContext().getAuthentication().getName();
        Dancer dancer = dancerRepository
                .findByUserUUID(userUUID)
                .orElseThrow(() -> new ApplicationException(ErrorConstant.DANCER_NOT_FOUND));

        // Lấy tất cả crew members ở mọi trạng thái (kể cả đang trong booking)
        List<CrewDanceGroup> crewMembers = crewDanceGroupRepository.findByDancerId(dancer.getId());

        return crewMembers.stream()
                .map(crew -> CrewDanceGroupResponse.builder()
                        .crewId(crew.getId())
                        .dancerName(crew.getDancerName())
                        .dancerStatus(
                                crew.getStatus() != null ? crew.getStatus().getDescription() : null)
                        .statusEnumName(
                                crew.getStatus() != null ? crew.getStatus().getStatusName() : null)
                        .sex(crew.isSex())
                        .description(crew.getDescription())
                        .dancerId(crew.getDancer().getId())
                        .build())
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

        List<CrewDanceGroupResponse> items = crewPage.getContent().stream()
                .map(crew -> CrewDanceGroupResponse.builder()
                        .crewId(crew.getId())
                        .dancerName(crew.getDancerName())
                        .dancerStatus(
                                crew.getStatus() != null ? crew.getStatus().getDescription() : null)
                        .statusEnumName(
                                crew.getStatus() != null ? crew.getStatus().getStatusName() : null)
                        .sex(crew.isSex())
                        .description(crew.getDescription())
                        .dancerId(crew.getDancer().getId())
                        .build())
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
                .findById(crewId)
                .orElseThrow(() -> new ApplicationException(ErrorConstant.CREW_MEMBER_NOT_FOUND));

        String userUUID = SecurityContextHolder.getContext().getAuthentication().getName();
        Dancer dancer = dancerRepository
                .findByUserUUID(userUUID)
                .orElseThrow(() -> new ApplicationException(ErrorConstant.DANCER_NOT_FOUND));

        if (!crewMember.getDancer().getId().equals(dancer.getId())) {
            throw new ApplicationException(ErrorConstant.UNAUTHORIZED);
        }

        return CrewDanceGroupResponse.builder()
                .crewId(crewMember.getId())
                .dancerName(crewMember.getDancerName())
                .dancerStatus(
                        crewMember.getStatus() != null ? crewMember.getStatus().getDescription() : null)
                .statusEnumName(
                        crewMember.getStatus() != null ? crewMember.getStatus().getStatusName() : null)
                .sex(crewMember.isSex())
                .description(crewMember.getDescription())
                .dancerId(crewMember.getDancer().getId())
                .build();
    }

    @Override
    public CrewDanceGroupResponse updateCrewMember(CrewMemberUpdateRequest request) {

        // ====== VALIDATION ======
        // 1. Validate crewId không được null
        if (request.getCrewId() == null) {
            throw new ApplicationException(ErrorConstant.ID_NOT_NULL);
        }

        CrewDanceGroup crewMember = crewDanceGroupRepository
                .findById(request.getCrewId())
                .orElseThrow(() -> new ApplicationException(ErrorConstant.CREW_MEMBER_NOT_FOUND));

        String userUUID = SecurityContextHolder.getContext().getAuthentication().getName();
        Dancer dancer = dancerRepository
                .findByUserUUID(userUUID)
                .orElseThrow(() -> new ApplicationException(ErrorConstant.DANCER_NOT_FOUND));

        if (!crewMember.getDancer().getId().equals(dancer.getId())) {
            throw new ApplicationException(ErrorConstant.UNAUTHORIZED);
        }

        // ====== VALIDATION: Không cho update khi crew đang làm việc ======
        // 2. Kiểm tra crew đang trong booking thì không cho update
        if (crewMember.getBooking() != null) {
            throw new ApplicationException(ErrorConstant.CREW_MEMBER_IN_USE);
        }

        // 3. Kiểm tra status đang WORK thì không cho update
        if (crewMember.getStatus() != null
                && crewMember.getStatus().getStatusName().equals(StatusEnum.DANCE_CREW_WORK.getName())) {
            throw new ApplicationException(ErrorConstant.CREW_MEMBER_IN_USE);
        }

        // ====== VALIDATION: Validate input ======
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

        // ====== VALIDATION: Status chỉ cho phép ACTIVE/INACTIVE ======
        if (request.getStatus() != null) {
            String statusName = request.getStatus();
            // Chỉ cho phép set ACTIVE hoặc INACTIVE, không cho phép set WORK
            if (!statusName.equals(StatusEnum.DANCE_CREW_ACTIVE.getName())
                    && !statusName.equals(StatusEnum.DANCE_CREW_INACTIVE.getName())) {
                throw new ApplicationException(ErrorConstant.INVALID_STATUS);
            }

            Status status = statusRepository
                    .findByStatusName(request.getStatus())
                    .orElseThrow(() -> new ApplicationException(ErrorConstant.STATUS_NOT_FOUND));
            crewMember.setStatus(status);
        }
        CrewDanceGroup updatedCrewMember = crewDanceGroupRepository.save(crewMember);

        return CrewDanceGroupResponse.builder()
                .crewId(updatedCrewMember.getId())
                .dancerName(updatedCrewMember.getDancerName())
                .dancerStatus(
                        updatedCrewMember.getStatus() != null
                                ? updatedCrewMember.getStatus().getDescription()
                                : null)
                .statusEnumName(
                        updatedCrewMember.getStatus() != null
                                ? updatedCrewMember.getStatus().getStatusName()
                                : null)
                .sex(updatedCrewMember.isSex())
                .description(updatedCrewMember.getDescription())
                .dancerId(updatedCrewMember.getDancer().getId())
                .build();
    }

    @Override
    public void deleteCrewMember(CrewMemberDeleteRequest request) {

        // ====== VALIDATION ======
        // 1. Validate crewIds không null/empty
        if (request.getCrewIds() == null || request.getCrewIds().isEmpty()) {
            throw new ApplicationException(ErrorConstant.CREW_MEMBER_NOT_NULL);
        }

        // 2. Lấy Dancer đang đăng nhập
        String userUUID = SecurityContextHolder.getContext().getAuthentication().getName();
        Dancer dancer = dancerRepository
                .findByUserUUID(userUUID)
                .orElseThrow(() -> new ApplicationException(ErrorConstant.DANCER_NOT_FOUND));

        // 3. Lấy danh sách booking blocking của dancer để check trùng lịch
        Set<String> blockingStatuses = Set.of(
                StatusEnum.BOOKING_PENDING.getName(),
                StatusEnum.BOOKING_ACTIVATE.getName(),
                StatusEnum.BOOKING_IN_PROGRESS.getName(),
                StatusEnum.BOOKING_WORK_DONE.getName());

        List<Booking> blockingBookings = bookingRepository
                .findByDancerUserId(dancer.getUser().getId())
                .stream()
                .filter(b -> b.getStatus() != null
                        && blockingStatuses.contains(b.getStatus().getStatusName()))
                .toList();

        // 4. Kiểm tra quyền sở hữu và validation cho từng crew
        for (Long crewId : request.getCrewIds()) {
            CrewDanceGroup crewMember = crewDanceGroupRepository
                    .findById(crewId)
                    .orElseThrow(() -> new ApplicationException(ErrorConstant.CREW_MEMBER_NOT_FOUND));

            if (!crewMember.getDancer().getId().equals(dancer.getId())) {
                throw new ApplicationException(ErrorConstant.UNAUTHORIZED);
            }

            // ====== VALIDATION: Không cho xóa khi crew đang làm việc ======
            // 4.1. Kiểm tra crew đang trong booking thì không cho xóa
            if (crewMember.getBooking() != null) {
                throw new ApplicationException(ErrorConstant.CREW_MEMBER_IN_USE);
            }

            // 4.2. Kiểm tra status đang WORK thì không cho xóa
            if (crewMember.getStatus() != null
                    && crewMember.getStatus().getStatusName().equals(StatusEnum.DANCE_CREW_WORK.getName())) {
                throw new ApplicationException(ErrorConstant.CREW_MEMBER_IN_USE);
            }

            // ====== VALIDATION: Kiểm tra trùng lịch ======
            // 4.3. Kiểm tra crew có được assign vào booking khác trong tương lai không
            for (Booking booking : blockingBookings) {
                if (booking.getCrewDanceGroups() != null) {
                    boolean isCrewInBooking = booking.getCrewDanceGroups().stream()
                            .anyMatch(crew -> crew.getId().equals(crewId));

                    if (isCrewInBooking) {
                        throw new ApplicationException(ErrorConstant.CREW_MEMBER_IN_USE);
                    }
                }
            }
        }

        // 5. Xóa
        crewDanceGroupRepository.deleteAllById(request.getCrewIds());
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

        // Convert sang DancerScheduleResponse
        return bookings.stream()
                .map(booking -> {
                    // Convert CrewDanceGroups
                    Set<CrewDanceGroupResponse> crewResponses = new LinkedHashSet<>();
                    if (booking.getCrewDanceGroups() != null) {
                        for (CrewDanceGroup crew : booking.getCrewDanceGroups()) {
                            crewResponses.add(CrewDanceGroupResponse.builder()
                                    .crewId(crew.getId())
                                    .dancerName(crew.getDancerName())
                                    .dancerStatus(
                                            crew.getStatus() != null
                                                    ? crew.getStatus().getDescription()
                                                    : null)
                                    .statusEnumName(
                                            crew.getStatus() != null
                                                    ? crew.getStatus().getStatusName()
                                                    : null)
                                    .sex(crew.isSex())
                                    .description(crew.getDescription())
                                    .dancerId(
                                            crew.getDancer() != null
                                                    ? crew.getDancer().getId()
                                                    : null)
                                    .build());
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
                            .bookingDate(booking.getBookingDate())
                            .startTime(booking.getStartTime())
                            .endTime(booking.getEndTime())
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

        // Cập nhật trạng thái crew members về DANCE_CREW_ACTIVE và release khỏi booking
        if (booking.getCrewDanceGroups() != null) {
            Status crewActiveStatus = statusHelperService.get(StatusEnum.DANCE_CREW_ACTIVE);
            for (CrewDanceGroup crew : booking.getCrewDanceGroups()) {
                crew.setStatus(crewActiveStatus);
                crew.setBooking(null); // Release crew khỏi booking khi complete work
                if (crew.getOriginalCrew() != null) {
                    crew.getOriginalCrew().setStatus(crewActiveStatus);
                    crew.getOriginalCrew().setBooking(null);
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
    public DancerSetStatusBookingResponse assignMembersToBooking(AssignMembersRequest request) {
        // 1. Lấy booking
        Booking booking = bookingRepository
                .findBookingById(request.getBookingId())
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
                    .findById(crewId)
                    .orElseThrow(() -> new ApplicationException(ErrorConstant.CREW_MEMBER_NOT_FOUND));

            // Kiểm tra crew này thuộc về dancer này
            if (!crew.getDancer().getId().equals(dancer.getId())) {
                throw new ApplicationException(ErrorConstant.ACCESS_DENIED_);
            }

            // Kiểm tra crew này đang active
            if (crew.getStatus() == null
                    || !crew.getStatus().getStatusName().equals(StatusEnum.DANCE_CREW_ACTIVE.getName())) {
                throw new ApplicationException(ErrorConstant.INSUFFICIENT_CREW_MEMBERS);
            }

            selectedCrews.add(crew);
        }

        // 8. Validate trùng lịch cho các member mới
        Instant startInstant = booking.getStartTime();
        Instant endInstant = booking.getEndTime();

        // Lấy tất cả bookings của dancer (trừ booking hiện tại) có trạng thái blocking
        Set<String> blockingStatuses = Set.of(
                StatusEnum.BOOKING_PENDING.getName(),
                StatusEnum.BOOKING_ACTIVATE.getName(),
                StatusEnum.BOOKING_IN_PROGRESS.getName(),
                StatusEnum.BOOKING_WORK_DONE.getName());

        List<Booking> blockingBookings = bookingRepository
                .findByDancerUserId(dancer.getUser().getId())
                .stream()
                .filter(b -> !b.getId().equals(booking.getId())) // Loại trừ booking hiện tại
                .filter(b -> b.getStatus() != null
                        && blockingStatuses.contains(b.getStatus().getStatusName()))
                .toList();

        // Kiểm tra trùng lịch cho từng crew member
        for (CrewDanceGroup crew : selectedCrews) {
            for (Booking existingBooking : blockingBookings) {
                // Kiểm tra crew này có được assign vào booking này không
                if (!isCrewAssignedToBooking(existingBooking, crew)) {
                    continue;
                }

                // Kiểm tra trùng thời gian
                if (existingBooking.getStartTime() != null
                        && existingBooking.getEndTime() != null
                        && startInstant != null
                        && endInstant != null) {
                    boolean timeOverlap = (startInstant.isBefore(existingBooking.getEndTime())
                            && endInstant.isAfter(existingBooking.getStartTime()));
                    if (timeOverlap) {
                        throw new ApplicationException(ErrorConstant.CREW_SCHEDULE_CONFLICT);
                    }
                }
            }
        }

        // 8. Tháo crew cũ khỏi booking và trả về trạng thái ACTIVE + booking = null (giữ nguyên collection để tránh
        // orphan lỗi)
        Status crewActive = statusHelperService.get(StatusEnum.DANCE_CREW_ACTIVE);
        Set<CrewDanceGroup> currentCrews = booking.getCrewDanceGroups();
        if (currentCrews == null) {
            currentCrews = new LinkedHashSet<>();
            booking.setCrewDanceGroups(currentCrews);
        } else {
            for (CrewDanceGroup crew : currentCrews) {
                crew.setStatus(crewActive);
                crew.setBooking(null);
                if (crew.getOriginalCrew() != null) {
                    crew.getOriginalCrew().setStatus(crewActive);
                    crew.getOriginalCrew().setBooking(null);
                }
            }
            currentCrews.clear(); // giữ cùng collection để tránh orphan deletion error
        }

        // 9. Gán crew gốc vào booking (không tạo bản ghi mới)
        for (CrewDanceGroup selectedCrew : selectedCrews) {
            if (selectedCrew.getBooking() != null) {
                throw new ApplicationException(ErrorConstant.CREW_MEMBER_IN_USE);
            }
            selectedCrew.setBooking(booking);
            selectedCrew.setStatus(crewActive);
            // Nếu có originalCrew (trường hợp đã từng clone), trả về trạng thái chuẩn
            if (selectedCrew.getOriginalCrew() != null) {
                selectedCrew.getOriginalCrew().setStatus(crewActive);
                selectedCrew.getOriginalCrew().setBooking(null);
            }
            currentCrews.add(selectedCrew);
        }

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
     * Kiểm tra xem crew member có được assign vào booking này không
     */
    private boolean isCrewAssignedToBooking(Booking booking, CrewDanceGroup crew) {
        return booking.getCrewDanceGroups() != null
                && booking.getCrewDanceGroups().stream()
                        .anyMatch(bookingCrew -> (bookingCrew.getOriginalCrew() != null
                                        && bookingCrew.getOriginalCrew().getId().equals(crew.getId()))
                                || (bookingCrew.getOriginalCrew() == null
                                        && bookingCrew.getDancerName().equals(crew.getDancerName())
                                        && bookingCrew
                                                .getDancer()
                                                .getId()
                                                .equals(crew.getDancer().getId())));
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
    public ResponseData resubmitDancerApplication() {
        User user = authService.getCurrentUser();
        Dancer dancer = user.getDancer();
        dancer.setStatus(statusHelperService.get(StatusEnum.DANCER_PENDING_APPROVAL));
        dancerRepository.save(dancer);
        return ResponseData.builder()
                .code(null)
                .message("Nộp lại đơn thành công")
                .result(null)
                .build();
    }
}
