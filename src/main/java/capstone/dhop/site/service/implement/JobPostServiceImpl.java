package capstone.dhop.site.service.implement;

import static capstone.dhop.site.model.enums.NotificationEventEnum.*;

import capstone.dhop.site.dto.request.booking.*;
import capstone.dhop.site.dto.request.notification.NotificationRequest;
import capstone.dhop.site.dto.response.booking.*;
import capstone.dhop.site.dto.response.booking.AcceptApplicationResponse;
import capstone.dhop.site.dto.response.booking.BookingResponse;
import capstone.dhop.site.dto.response.booking.ScheduleConflictDetail;
import capstone.dhop.site.dto.response.crew.CrewAvailabilityResponse;
import capstone.dhop.site.event.NotificationEvent;
import capstone.dhop.site.exception.ApplicationException;
import capstone.dhop.site.exception.ErrorConstant;
import capstone.dhop.site.mapper.JobApplicationMapper;
import capstone.dhop.site.mapper.JobPostMapper;
import capstone.dhop.site.model.*;
import capstone.dhop.site.model.ChoreographerProfile;
import capstone.dhop.site.model.DancerProfile;
import capstone.dhop.site.model.enums.JobApplicationStatus;
import capstone.dhop.site.model.enums.JobPostStatus;
import capstone.dhop.site.model.enums.JobProviderType;
import capstone.dhop.site.model.enums.NotificationType;
import capstone.dhop.site.model.enums.StatusEnum;
import capstone.dhop.site.model.enums.WalletTransactionType;
import capstone.dhop.site.repository.*;
import capstone.dhop.site.service.interfaces.AuthService;
import capstone.dhop.site.service.interfaces.CrewAvailabilityService;
import capstone.dhop.site.service.interfaces.JobPostService;
import capstone.dhop.site.service.interfaces.PlatformFeeService;
import capstone.dhop.site.service.interfaces.StatusHelperService;
import capstone.dhop.site.service.interfaces.UserUnavailableService;
import capstone.dhop.site.util.DateTimeUtils;
import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.*;
import java.util.Comparator;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.hibernate.Hibernate;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Implementation của JobPostService.
 * Xử lý logic cho Job Posting flow.
 */
@Service
@RequiredArgsConstructor
@Slf4j(topic = "Job Post Service")
class JobPostServiceImpl implements JobPostService {

    private static final int DEFAULT_EXPIRY_DAYS = 7;
    private static final int SAFE_EVENT_BUFFER_HOURS = 48;

    // Status codes blocking schedule (chỉ check các booking đang thực sự làm việc)
    private static final Set<String> BLOCKING_STATUSES =
            Set.of(StatusEnum.BOOKING_ACTIVATE.getName(), StatusEnum.BOOKING_IN_PROGRESS.getName());

    // Buffer time giữa các buổi tập (30 phút)
    private static final int SESSION_BUFFER_MINUTES = 30;

    private final JobPostRepository jobPostRepository;
    private final JobApplicationRepository jobApplicationRepository;
    private final BookingRepository bookingRepository;
    private final AreaRepository areaRepository;
    private final BookingGoalRepository bookingGoalRepository;
    private final StudentLevelRepository studentLevelRepository;
    private final DanceTypeRepository danceTypeRepository;
    private final StatusHelperService statusHelperService;
    private final AuthService authService;
    private final ApplicationEventPublisher eventPublisher;
    private final PlatformFeeService platformFeeService;
    private final WalletRepository walletRepository;
    private final WalletTransactionRepository walletTransactionRepository;
    private final UserUnavailableService userUnavailableService;
    private final CrewAvailabilityService crewAvailabilityService;

    // ==================== JOB POST MANAGEMENT (Customer) ====================

    @Override
    @Transactional
    public JobPostResponse createJobPost(JobPostCreateRequest request) {
        User currentUser = authService.getCurrentUser();

        // Validate provider type
        JobProviderType providerType = JobProviderType.fromCode(request.getProviderType());
        if (providerType == null) {
            throw new ApplicationException(ErrorConstant.JOB_POST_INVALID_PROVIDER_TYPE);
        }

        // Validate area if provided
        Area area = null;
        if (request.getAreaId() != null) {
            area = areaRepository
                    .findById(request.getAreaId())
                    .orElseThrow(() -> new ApplicationException(ErrorConstant.AREA_NOT_FOUND));
        }

        if (providerType == JobProviderType.DANCER
                && (request.getEventDate() == null || request.getStartTime() == null)) {
            throw new ApplicationException(ErrorConstant.DATE_REQUIRED);
        }

        Instant expiresAt =
                resolveExpiresAtWithSafeBuffer(request.getEventDate(), request.getStartTime(), request.getExpiresAt());

        StudentLevel studentLevel = null;
        if (request.getStudentLevelId() != null) {
            studentLevel = studentLevelRepository
                    .findById(request.getStudentLevelId())
                    .orElseThrow(() -> new ApplicationException(ErrorConstant.STUDENT_LEVEL_NOT_FOUND));
            if (!Boolean.TRUE.equals(studentLevel.getIsActive())) {
                throw new ApplicationException(ErrorConstant.JOB_POST_STUDENT_LEVEL_INACTIVE);
            }
            if (providerType != JobProviderType.CHOREOGRAPHER) {
                throw new ApplicationException(ErrorConstant.PROVIDER_TYPE_MISMATCH);
            }
        }

        // Validate and get DanceTypes if danceTypeIds provided (for both DANCER and CHOREOGRAPHER)
        Set<DanceType> danceTypes = new LinkedHashSet<>();
        if (request.getDanceTypeIds() != null && !request.getDanceTypeIds().isEmpty()) {
            for (Long danceTypeId : request.getDanceTypeIds()) {
                DanceType danceType = danceTypeRepository
                        .findById(danceTypeId)
                        .orElseThrow(() -> new ApplicationException(ErrorConstant.DANCE_TYPE_NOT_FOUND));
                // Validate dance type is active (check status)
                if (danceType.getStatus() != null
                        && !StatusEnum.DANCE_TYPE_ACTIVE
                                .getName()
                                .equals(danceType.getStatus().getStatusName())) {
                    throw new ApplicationException(ErrorConstant.JOB_POST_DANCE_TYPE_INACTIVE);
                }
                danceTypes.add(danceType);
            }
        }

        // Validate and get BookingGoal if goalId provided (for both DANCER and CHOREOGRAPHER)
        BookingGoal goal = null;
        if (request.getGoalId() != null) {
            goal = bookingGoalRepository
                    .findById(request.getGoalId())
                    .orElseThrow(() -> new ApplicationException(ErrorConstant.EXTRA_SERVICE_NOT_FOUND));
            // Validate goal providerType matches job post providerType
            if (goal.getProviderType() != providerType) {
                throw new ApplicationException(ErrorConstant.PROVIDER_TYPE_MISMATCH);
            }
            // Validate goal is active
            if (!goal.getIsActive()) {
                throw new ApplicationException(ErrorConstant.JOB_POST_GOAL_INACTIVE);
            }
        }

        // Build JobPost
        JobPost jobPost = JobPost.builder()
                .title(request.getTitle())
                .description(request.getDescription())
                .providerType(providerType)
                .expectedPrice(request.getExpectedPrice())
                .eventDate(request.getEventDate())
                .startTime(request.getStartTime())
                .endTime(request.getEndTime())
                .numberOfSessions(request.getNumberOfSessions())
                .area(area)
                .locationText(request.getLocationText())
                .status(JobPostStatus.OPEN)
                .expiresAt(expiresAt)
                .postedBy(currentUser)
                .goal(goal) // Goal dùng chung cho cả DANCER và CHOREOGRAPHER
                // DANCER-specific fields
                .referenceLink(request.getReferenceLink())
                .specificSong(request.getSpecificSong())
                .performanceDurationMinutes(request.getPerformanceDurationMinutes())
                .bookingType(
                        providerType == JobProviderType.DANCER
                                ? (request.getBookingType() != null ? request.getBookingType() : "STANDARD_BOOKING")
                                : request.getBookingType()) // Mặc định STANDARD cho DANCER job post
                // callTime đã bị bỏ khỏi job post
                .numberOfPeople(request.getNumberOfPeople())
                // Dance Types (dùng chung cho cả DANCER và CHOREOGRAPHER)
                .danceTypes(danceTypes)
                // CHOREOGRAPHER-specific fields
                .goal(goal)
                .numberOfStudents(request.getNumberOfStudents())
                .numberOfMaleStudents(request.getNumberOfMaleStudents()) // ✅ ADDED
                .numberOfFemaleStudents(request.getNumberOfFemaleStudents()) // ✅ ADDED
                .averageAge(request.getAverageAge())
                .studentLevel(studentLevel)
                // Tự động lấy currentLevel từ studentLevel.getName() khi có studentLevelId
                .currentLevel(studentLevel != null ? studentLevel.getName() : null)
                .studentGender(request.getStudentGender())
                .build();

        jobPost = jobPostRepository.save(jobPost);

        // Save desired song links if provided
        if (request.getDesiredSongLinks() != null
                && !request.getDesiredSongLinks().isEmpty()) {
            for (String songLink : request.getDesiredSongLinks()) {
                JobPostDesiredSongLink link = JobPostDesiredSongLink.builder()
                        .jobPost(jobPost)
                        .songLink(songLink)
                        .build();
                jobPost.getDesiredSongLinks().add(link);
            }
            jobPost = jobPostRepository.save(jobPost);
        }

        log.info("Created job post {} by user {}", jobPost.getId(), currentUser.getId());

        // Notify customer xác nhận đã tạo job post thành công
        String customerUUID = currentUser.getUserUUID();
        NotificationRequest notificationRequest = NotificationRequest.builder()
                .title("Đã tạo công việc thành công")
                .userUUID(customerUUID)
                .message("Bạn đã tạo công việc: " + jobPost.getTitle() + ". Tin đăng sẽ hết hạn vào "
                        + DateTimeUtils.format(jobPost.getExpiresAt()))
                .type(NotificationType.success)
                .link("/profile?tab=jobs&jobPostId=" + jobPost.getId())
                .event(NEW_BOOKING)
                .build();
        eventPublisher.publishEvent(new NotificationEvent(this, customerUUID, NEW_BOOKING, notificationRequest));

        return JobPostMapper.toResponse(jobPost);
    }

    @Override
    @Transactional
    public JobPostResponse updateJobPost(Long jobPostId, JobPostUpdateRequest request) {
        User currentUser = authService.getCurrentUser();
        JobPost jobPost = getJobPostOrThrow(jobPostId);
        JobProviderType providerType = jobPost.getProviderType();

        // Check ownership
        validateOwnership(jobPost, currentUser);

        // Check status
        if (jobPost.getStatus() != JobPostStatus.OPEN) {
            throw new ApplicationException(ErrorConstant.JOB_POST_CANNOT_EDIT);
        }

        LocalDate targetEventDate = request.getEventDate() != null ? request.getEventDate() : jobPost.getEventDate();
        LocalTime targetStartTime = request.getStartTime() != null ? request.getStartTime() : jobPost.getStartTime();

        if (providerType == JobProviderType.DANCER && (targetEventDate == null || targetStartTime == null)) {
            throw new ApplicationException(ErrorConstant.DATE_REQUIRED);
        }

        Instant adjustedExpiresAt = resolveExpiresAtWithSafeBuffer(
                providerType == JobProviderType.DANCER ? targetEventDate : null,
                providerType == JobProviderType.DANCER ? targetStartTime : null,
                request.getExpiresAt() != null ? request.getExpiresAt() : jobPost.getExpiresAt());

        // Update fields if provided
        if (request.getTitle() != null) {
            jobPost.setTitle(request.getTitle());
        }
        if (request.getDescription() != null) {
            jobPost.setDescription(request.getDescription());
        }
        if (request.getExpectedPrice() != null) {
            jobPost.setExpectedPrice(request.getExpectedPrice());
        }
        if (request.getEventDate() != null) {
            jobPost.setEventDate(request.getEventDate());
        }
        if (request.getStartTime() != null) {
            jobPost.setStartTime(request.getStartTime());
        }
        if (request.getEndTime() != null) {
            jobPost.setEndTime(request.getEndTime());
        }
        if (request.getNumberOfSessions() != null) {
            jobPost.setNumberOfSessions(request.getNumberOfSessions());
        }
        if (request.getAreaId() != null) {
            Area area = areaRepository
                    .findById(request.getAreaId())
                    .orElseThrow(() -> new ApplicationException(ErrorConstant.AREA_NOT_FOUND));
            jobPost.setArea(area);
        }
        if (request.getLocationText() != null) {
            jobPost.setLocationText(request.getLocationText());
        }
        jobPost.setExpiresAt(adjustedExpiresAt);

        if (request.getReferenceLink() != null) {
            jobPost.setReferenceLink(request.getReferenceLink());
        }

        // ==================== DANCER-specific updates ====================
        if (providerType == JobProviderType.DANCER) {
            // Goal cho DANCER: chỉ cần active, không ép providerType lại lần nữa
            if (request.getGoalId() != null) {
                BookingGoal goal = bookingGoalRepository
                        .findById(request.getGoalId())
                        .orElseThrow(() -> new ApplicationException(ErrorConstant.EXTRA_SERVICE_NOT_FOUND));
                if (!goal.getIsActive()) {
                    throw new ApplicationException(ErrorConstant.INVALID_STATUS);
                }
                jobPost.setGoal(goal);
            }
            // danceTypeIds dùng chung nhưng ở DANCER thì chỉ update một lần
            if (request.getDanceTypeIds() != null) {
                Set<DanceType> danceTypes = new LinkedHashSet<>();
                for (Long danceTypeId : request.getDanceTypeIds()) {
                    DanceType danceType = danceTypeRepository
                            .findById(danceTypeId)
                            .orElseThrow(() -> new ApplicationException(ErrorConstant.DANCE_TYPE_NOT_FOUND));
                    if (danceType.getStatus() != null
                            && !StatusEnum.DANCE_TYPE_ACTIVE
                                    .getName()
                                    .equals(danceType.getStatus().getStatusName())) {
                        throw new ApplicationException(ErrorConstant.INVALID_STATUS);
                    }
                    danceTypes.add(danceType);
                }
                jobPost.setDanceTypes(danceTypes);
            }
            if (request.getSpecificSong() != null) {
                jobPost.setSpecificSong(request.getSpecificSong());
            }
            if (request.getPerformanceDurationMinutes() != null) {
                jobPost.setPerformanceDurationMinutes(request.getPerformanceDurationMinutes());
            }
            // bookingType luôn là STANDARD_BOOKING cho job post DANCER, không cần update
            if (request.getNumberOfPeople() != null) {
                jobPost.setNumberOfPeople(request.getNumberOfPeople());
            }
        }

        // ==================== CHOREOGRAPHER-specific updates ====================
        if (providerType == JobProviderType.CHOREOGRAPHER) {
            // danceTypeIds dùng chung nhưng validate lại cho CHOREOGRAPHER
            if (request.getDanceTypeIds() != null) {
                Set<DanceType> danceTypes = new LinkedHashSet<>();
                for (Long danceTypeId : request.getDanceTypeIds()) {
                    DanceType danceType = danceTypeRepository
                            .findById(danceTypeId)
                            .orElseThrow(() -> new ApplicationException(ErrorConstant.DANCE_TYPE_NOT_FOUND));
                    if (danceType.getStatus() != null
                            && !StatusEnum.DANCE_TYPE_ACTIVE
                                    .getName()
                                    .equals(danceType.getStatus().getStatusName())) {
                        throw new ApplicationException(ErrorConstant.INVALID_STATUS);
                    }
                    danceTypes.add(danceType);
                }
                jobPost.setDanceTypes(danceTypes);
            }

            if (request.getGoalId() != null) {
                BookingGoal goal = bookingGoalRepository
                        .findById(request.getGoalId())
                        .orElseThrow(() -> new ApplicationException(ErrorConstant.EXTRA_SERVICE_NOT_FOUND));
                if (goal.getProviderType() != JobProviderType.CHOREOGRAPHER) {
                    throw new ApplicationException(ErrorConstant.PROVIDER_TYPE_MISMATCH);
                }
                if (!goal.getIsActive()) {
                    throw new ApplicationException(ErrorConstant.INVALID_STATUS);
                }
                jobPost.setGoal(goal);
            }
            if (request.getNumberOfStudents() != null) {
                jobPost.setNumberOfStudents(request.getNumberOfStudents());
            }
            if (request.getNumberOfMaleStudents() != null) {
                jobPost.setNumberOfMaleStudents(request.getNumberOfMaleStudents());
            }
            if (request.getNumberOfFemaleStudents() != null) {
                jobPost.setNumberOfFemaleStudents(request.getNumberOfFemaleStudents());
            }
            if (request.getAverageAge() != null) {
                jobPost.setAverageAge(request.getAverageAge());
            }
            if (request.getStudentLevelId() != null) {
                StudentLevel studentLevel = studentLevelRepository
                        .findById(request.getStudentLevelId())
                        .orElseThrow(() -> new ApplicationException(ErrorConstant.STUDENT_LEVEL_NOT_FOUND));
                if (!Boolean.TRUE.equals(studentLevel.getIsActive())) {
                    throw new ApplicationException(ErrorConstant.INVALID_STATUS);
                }
                if (jobPost.getProviderType() != JobProviderType.CHOREOGRAPHER) {
                    throw new ApplicationException(ErrorConstant.PROVIDER_TYPE_MISMATCH);
                }
                jobPost.setStudentLevel(studentLevel);
                jobPost.setCurrentLevel(studentLevel.getName());
            }
            if (request.getStudentGender() != null) {
                jobPost.setStudentGender(request.getStudentGender());
            }
        }

        // Update desired song links nếu được gửi (áp dụng cho cả 2 loại, vì cùng field)
        if (request.getDesiredSongLinks() != null) {
            jobPost.getDesiredSongLinks().clear();
            for (String songLink : request.getDesiredSongLinks()) {
                JobPostDesiredSongLink link = JobPostDesiredSongLink.builder()
                        .jobPost(jobPost)
                        .songLink(songLink)
                        .build();
                jobPost.getDesiredSongLinks().add(link);
            }
        }

        jobPost = jobPostRepository.save(jobPost);
        log.info("Updated job post {}", jobPostId);

        // Notify applicants about the update (optional)
        notifyApplicantsAboutUpdate(jobPost);

        return JobPostMapper.toResponse(jobPost);
    }

    @Override
    @Transactional
    public DancerJobPostResponse updateDancerJobPostV2(Long jobPostId, DancerJobPostUpdateRequest request) {
        JobPost jobPost = getJobPostOrThrow(jobPostId);
        if (jobPost.getProviderType() != JobProviderType.DANCER) {
            throw new ApplicationException(ErrorConstant.PROVIDER_TYPE_MISMATCH);
        }
        JobPostUpdateRequest mapped = JobPostUpdateRequest.builder()
                .title(request.getTitle())
                .description(request.getDescription())
                .expectedPrice(request.getExpectedPrice())
                .eventDate(request.getEventDate())
                .startTime(request.getStartTime())
                .endTime(request.getEndTime())
                .areaId(request.getAreaId())
                .locationText(request.getLocationText())
                .expiresAt(request.getExpiresAt())
                .goalId(request.getGoalId()) // Goal dùng chung cho cả DANCER và CHOREOGRAPHER
                .referenceLink(request.getReferenceLink())
                .danceTypeIds(request.getDanceTypeIds())
                .specificSong(request.getSpecificSong())
                .performanceDurationMinutes(request.getPerformanceDurationMinutes())
                .bookingType("STANDARD_BOOKING") // Mặc định STANDARD cho job post DANCER
                .numberOfPeople(request.getNumberOfPeople())
                .desiredSongLinks(request.getDesiredSongLinks())
                .build();
        updateJobPost(jobPostId, mapped);
        // Reload to get updated entity
        JobPost updated = getJobPostOrThrow(jobPostId);
        return JobPostMapper.toDancerResponse(updated);
    }

    @Override
    @Transactional
    public ChoreographerJobPostResponse updateChoreographerJobPostV2(
            Long jobPostId, ChoreographerJobPostUpdateRequest request) {
        JobPost jobPost = getJobPostOrThrow(jobPostId);
        if (jobPost.getProviderType() != JobProviderType.CHOREOGRAPHER) {
            throw new ApplicationException(ErrorConstant.PROVIDER_TYPE_MISMATCH);
        }
        // ============================================================
        // FE NOTE: sessionDurationMinutes đã được bỏ
        // ============================================================
        // Khách hàng tự quyết định thời lượng mỗi buổi tập thông qua
        // durationMinutes trong trainingSessionRequests (tối thiểu 30 phút).
        // Không còn field sessionDurationMinutes ở job post level.
        // ============================================================
        JobPostUpdateRequest mapped = JobPostUpdateRequest.builder()
                .title(request.getTitle())
                .description(request.getDescription())
                .expectedPrice(request.getExpectedPrice())
                .numberOfSessions(request.getNumberOfSessions())
                // sessionDurationMinutes đã bỏ - khách hàng tự quyết định qua trainingSessionRequests
                .areaId(request.getAreaId())
                .locationText(request.getLocationText())
                .expiresAt(request.getExpiresAt())
                .danceTypeIds(request.getDanceTypeIds())
                .goalId(request.getGoalId())
                .numberOfStudents(request.getNumberOfStudents())
                .averageAge(request.getAverageAge())
                .studentLevelId(request.getStudentLevelId())
                // currentLevel sẽ được set tự động từ studentLevel trong updateJobPost
                .studentGender(request.getStudentGender())
                .referenceLink(request.getReferenceLink())
                .desiredSongLinks(request.getDesiredSongLinks())
                .build();
        updateJobPost(jobPostId, mapped);
        // Reload to get updated entity
        JobPost updated = getJobPostOrThrow(jobPostId);
        return JobPostMapper.toChoreographerResponse(updated);
    }

    @Override
    @Transactional
    public JobPostResponse cancelJobPost(Long jobPostId) {
        User currentUser = authService.getCurrentUser();
        JobPost jobPost = getJobPostOrThrow(jobPostId);

        validateOwnership(jobPost, currentUser);

        if (jobPost.getStatus() != JobPostStatus.OPEN) {
            throw new ApplicationException(ErrorConstant.JOB_POST_ALREADY_CLOSED);
        }

        // Đổi status sang DELETED_BY_CUSTOMER để rõ ràng hơn
        jobPost.setStatus(JobPostStatus.DELETED_BY_CUSTOMER);
        jobPost = jobPostRepository.save(jobPost);
        log.info("Job post {} deleted by customer {}", jobPostId, currentUser.getId());

        // Notify all applicants
        notifyApplicantsAboutCancellation(jobPost);

        return JobPostMapper.toResponse(jobPost);
    }

    @Override
    @Transactional(readOnly = true)
    public JobPostPageResponse getMyJobPosts(String status, Pageable pageable) {
        User currentUser = authService.getCurrentUser();

        List<JobPostStatus> statuses = null;
        if (status != null && !status.isEmpty()) {
            JobPostStatus jobPostStatus = JobPostStatus.fromCode(status);
            if (jobPostStatus != null) {
                statuses = List.of(jobPostStatus);
            }
        }

        Page<JobPost> page;
        if (statuses != null) {
            page = jobPostRepository.findByPostedByAndStatusIn(currentUser, statuses, pageable);
        } else {
            page = jobPostRepository.findByPostedByAndStatusIn(
                    currentUser, Arrays.asList(JobPostStatus.values()), pageable);
        }

        List<JobPostResponse> items =
                page.getContent().stream().map(JobPostMapper::toResponse).collect(Collectors.toList());

        return JobPostPageResponse.builder()
                .pageNo(page.getNumber() + 1)
                .pageSize(page.getSize())
                .totalPage(page.getTotalPages())
                .totalElements((int) page.getTotalElements())
                .items(items)
                .build();
    }

    @Override
    @Transactional(readOnly = true)
    public JobPostDetailResponse getJobPostDetail(Long jobPostId) {
        User currentUser = authService.getCurrentUser();
        JobPost jobPost = getJobPostOrThrow(jobPostId);

        validateOwnership(jobPost, currentUser);

        // Initialize provider profiles before mapping to avoid lazy initialization exception
        for (JobApplication application : jobPost.getApplications()) {
            initializeProviderProfileForSerialization(application.getProviderUser());
        }

        List<JobApplicationResponse> applicationResponses = jobPost.getApplications().stream()
                .map(JobApplicationMapper::toResponse)
                .collect(Collectors.toList());

        return JobPostMapper.toDetailResponse(jobPost, applicationResponses);
    }

    @Override
    @Transactional(readOnly = true)
    public List<JobApplicationResponse> getJobPostApplications(Long jobPostId) {
        User currentUser = authService.getCurrentUser();
        JobPost jobPost = getJobPostOrThrow(jobPostId);

        validateOwnership(jobPost, currentUser);

        List<JobApplication> applications = jobApplicationRepository.findByJobPost(jobPost.getId());

        // Initialize all provider profiles before mapping to avoid lazy initialization exception
        for (JobApplication app : applications) {
            initializeProviderProfileForSerialization(app.getProviderUser());
        }

        return applications.stream().map(JobApplicationMapper::toResponse).collect(Collectors.toList());
    }

    @Override
    @Transactional
    public AcceptApplicationResponse acceptApplication(
            Long jobPostId, Long applicationId, AcceptApplicationRequest request) {
        User currentUser = authService.getCurrentUser();
        JobPost jobPost = getJobPostOrThrow(jobPostId);

        validateOwnership(jobPost, currentUser);

        if (jobPost.getStatus() != JobPostStatus.OPEN) {
            throw new ApplicationException(ErrorConstant.JOB_POST_NOT_OPEN);
        }

        // Check if already has accepted application
        boolean hasAccepted =
                jobPost.getApplications().stream().anyMatch(app -> app.getStatus() == JobApplicationStatus.ACCEPTED);
        if (hasAccepted) {
            throw new ApplicationException(ErrorConstant.JOB_APPLICATION_ALREADY_ACCEPTED);
        }

        JobApplication application = jobApplicationRepository
                .findById(applicationId)
                .orElseThrow(() -> new ApplicationException(ErrorConstant.JOB_APPLICATION_NOT_FOUND));

        // Validate application belongs to this job post
        if (!application.getJobPost().getId().equals(jobPostId)) {
            throw new ApplicationException(ErrorConstant.JOB_APPLICATION_NOT_FOUND);
        }

        if (application.getStatus() != JobApplicationStatus.APPLIED) {
            throw new ApplicationException(ErrorConstant.JOB_APPLICATION_INVALID_STATUS);
        }

        // Accept this application
        application.setStatus(JobApplicationStatus.ACCEPTED);
        jobApplicationRepository.save(application);

        // Tính effective price dựa trên lựa chọn của user
        BigDecimal effectivePrice;
        if (request != null && Boolean.TRUE.equals(request.getUseProposedPrice())) {
            // User chọn "chấp nhận giá đề xuất"
            // Nếu có proposedPrice thì dùng, không có thì dùng expectedPrice
            effectivePrice = application.getProposedPrice() != null
                    ? application.getProposedPrice()
                    : jobPost.getExpectedPrice();
            log.info(
                    "User chose to use proposed price - ApplicationId: {}, ProposedPrice: {}, EffectivePrice: {}",
                    applicationId,
                    application.getProposedPrice(),
                    effectivePrice);
        } else {
            // User chọn "giữ nguyên giá gốc" hoặc không truyền request (backward compatible)
            effectivePrice = jobPost.getExpectedPrice();
            log.info(
                    "User chose to keep original price - ApplicationId: {}, ExpectedPrice: {}, EffectivePrice: {}",
                    applicationId,
                    jobPost.getExpectedPrice(),
                    effectivePrice);
        }

        // Create Booking with PENDING status
        Booking booking = createBookingFromJobPost(jobPost, application, effectivePrice);

        // ============================================================
        // FE NOTE: Job Post Lifecycle Management
        // ============================================================
        // Sau khi accept application và tạo booking thành công:
        // 1. Job Post sẽ được đóng (status = CLOSED) ngay lập tức
        // 2. Job Post sẽ GIỮ NGUYÊN status CLOSED trong suốt lifecycle của booking:
        //    - Khi booking chuyển sang ACTIVATE → Job Post vẫn CLOSED
        //    - Khi booking bị CANCELLED → Job Post vẫn CLOSED (không reopen)
        //    - Khi booking COMPLETE → Job Post vẫn CLOSED
        // 3. Lý do: Một job post chỉ accept một lần, giữ lịch sử rõ ràng
        // 4. Nếu booking bị cancel và customer muốn tìm ứng viên khác:
        //    → Customer cần tạo job post mới (không reuse job post cũ)
        // ============================================================
        jobPost.setStatus(JobPostStatus.CLOSED);
        jobPostRepository.save(jobPost);

        log.info(
                "✅ Accepted application {} for job post {}, created booking {} with appliedPrice {}, isPaid=true, job post closed",
                applicationId,
                jobPostId,
                booking.getId(),
                booking.getPrice());

        // Notify provider
        String providerUUID = application.getProviderUser().getUserUUID();
        NotificationRequest notificationRequest = NotificationRequest.builder()
                .title("Bạn đã được chọn")
                .userUUID(providerUUID)
                .message("Bạn đã được chọn cho công việc: " + jobPost.getTitle()
                        + ". Hệ thống đã giữ tiền, vui lòng kích hoạt và triển khai.")
                .type(NotificationType.success)
                .link("/profile?tab=bookings&bookingId=" + booking.getId())
                .event(NEW_BOOKING)
                .bookingId(booking.getId())
                .build();
        eventPublisher.publishEvent(new NotificationEvent(this, providerUUID, NEW_BOOKING, notificationRequest));

        // Initialize lazy collections within transaction to avoid LazyInitializationException
        if (booking.getDancer() != null) {
            Hibernate.initialize(booking.getDancer().getProfiles());
            Hibernate.initialize(booking.getDancer().getPerformances());
            if (booking.getDancer().getProfiles() != null) {
                booking.getDancer().getProfiles().forEach(profile -> {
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

        return AcceptApplicationResponse.builder()
                .message("Đã chọn ứng viên. Hệ thống đã giữ tiền, chờ provider kích hoạt.")
                .booking(BookingResponse.convert(booking))
                .build();
    }

    @Override
    @Transactional
    public JobApplicationResponse rejectApplication(Long jobPostId, Long applicationId) {
        User currentUser = authService.getCurrentUser();
        JobPost jobPost = getJobPostOrThrow(jobPostId);

        validateOwnership(jobPost, currentUser);

        JobApplication application = jobApplicationRepository
                .findById(applicationId)
                .orElseThrow(() -> new ApplicationException(ErrorConstant.JOB_APPLICATION_NOT_FOUND));

        if (!application.getJobPost().getId().equals(jobPostId)) {
            throw new ApplicationException(ErrorConstant.JOB_APPLICATION_NOT_FOUND);
        }

        if (application.getStatus() != JobApplicationStatus.APPLIED) {
            throw new ApplicationException(ErrorConstant.JOB_APPLICATION_INVALID_STATUS);
        }

        application.setStatus(JobApplicationStatus.REJECTED);
        application = jobApplicationRepository.save(application);

        log.info("Rejected application {} for job post {}", applicationId, jobPostId);

        // Initialize lazy collections trực tiếp trên entity đã save
        // Không cần reload vì entity đã có đầy đủ thông tin cần thiết
        // Chỉ cần initialize lazy collections của providerUser để tránh LazyInitializationException
        initializeProviderProfileForSerialization(application.getProviderUser());

        // Đảm bảo jobPost và các relationships được initialize
        if (application.getJobPost() != null) {
            Hibernate.initialize(application.getJobPost().getPostedBy());
        }

        // Notify provider
        String providerUUID = application.getProviderUser().getUserUUID();
        NotificationRequest notificationRequest = NotificationRequest.builder()
                .title("Đơn ứng tuyển bị từ chối")
                .userUUID(providerUUID)
                .message("Đơn ứng tuyển của bạn cho công việc: " + jobPost.getTitle() + " đã bị từ chối")
                .type(NotificationType.warning)
                .link("/profile?tab=applications")
                .event(BOOKING_CANCELLED)
                .build();
        eventPublisher.publishEvent(new NotificationEvent(this, providerUUID, BOOKING_CANCELLED, notificationRequest));

        return JobApplicationMapper.toResponse(application);
    }

    // ==================== JOB POST SEARCH (Provider) ====================

    @Override
    @Transactional(readOnly = true)
    public JobPostPageResponse getOpenJobPosts(String providerType, Long areaId, Pageable pageable) {
        // Lấy current user (có thể null nếu chưa đăng nhập - API này là public)
        User currentUser = null;
        boolean isAuthenticated = false;
        try {
            currentUser = authService.getCurrentUser();
            isAuthenticated = true;
        } catch (Exception e) {
            // User chưa đăng nhập, currentUser = null
            log.debug("User chưa đăng nhập, sẽ hiển thị job posts mà không check canApply/alreadyApplied");
        }

        JobProviderType type = providerType != null ? JobProviderType.fromCode(providerType) : null;

        // Repository trả về List (không phải Page), nên cần paginate thủ công
        // Nhưng trước tiên cần lấy tất cả để có total count chính xác
        List<JobPost> allJobPosts =
                jobPostRepository.searchOpenJobsForProvider(JobPostStatus.OPEN, type, areaId, null, null, null);

        Instant now = Instant.now();
        // Filter job posts đã hết hạn (expiresAt < now)
        List<JobPost> validJobPosts = allJobPosts.stream()
                .filter(jp -> jp.getExpiresAt() == null || jp.getExpiresAt().isAfter(now))
                .toList();

        // Chuẩn bị bookings một lần để reuse trong vòng lặp
        List<Booking> userBookings =
                isAuthenticated && currentUser != null ? getUserActiveBookings(currentUser) : Collections.emptyList();

        // Check canApply for each job post và convert to response
        List<JobPostResponse> items = new ArrayList<>();
        for (JobPost jobPost : validJobPosts) {
            Boolean canApply = null; // null nếu chưa đăng nhập
            String conflictReason = null;
            boolean alreadyApplied = false;

            if (isAuthenticated && currentUser != null) {
                // Chỉ check khi đã đăng nhập
                alreadyApplied = hasAlreadyApplied(jobPost, currentUser);
                ScheduleConflictResult conflictResult = checkScheduleConflict(jobPost, currentUser, userBookings);
                canApply = !conflictResult.hasConflict && !alreadyApplied;
                conflictReason = conflictResult.reason;
            }

            JobPostResponse response =
                    JobPostMapper.toResponseWithApplyInfo(jobPost, canApply, conflictReason, alreadyApplied);
            if (response != null) {
                items.add(response);
            }
        }

        // Manual pagination sau khi đã convert tất cả
        int total = items.size();
        int start = (int) pageable.getOffset();
        int end = Math.min(start + pageable.getPageSize(), total);
        List<JobPostResponse> pagedItems = start < total ? items.subList(start, end) : new ArrayList<>();

        return JobPostPageResponse.builder()
                .pageNo(pageable.getPageNumber() + 1)
                .pageSize(pageable.getPageSize())
                .totalPage((int) Math.ceil((double) total / pageable.getPageSize()))
                .totalElements(total)
                .items(pagedItems)
                .build();
    }

    @Override
    @Transactional(readOnly = true)
    public JobPostResponse getJobPostForProvider(Long jobPostId) {
        // Lấy current user (có thể null nếu chưa đăng nhập - API này là public)
        User currentUser = null;
        boolean isAuthenticated = false;
        try {
            currentUser = authService.getCurrentUser();
            isAuthenticated = true;
        } catch (Exception e) {
            // User chưa đăng nhập, currentUser = null
            log.debug("User chưa đăng nhập, sẽ hiển thị job post mà không check canApply/alreadyApplied");
        }

        JobPost jobPost = getJobPostOrThrow(jobPostId);

        Boolean canApply = null; // null nếu chưa đăng nhập
        String conflictReason = null;
        boolean alreadyApplied = false;

        if (isAuthenticated && currentUser != null) {
            // Chỉ check khi đã đăng nhập
            alreadyApplied = hasAlreadyApplied(jobPost, currentUser);
            // Với single job post, có thể dùng version đơn giản
            ScheduleConflictResult conflictResult = checkScheduleConflict(jobPost, currentUser);
            canApply = !conflictResult.hasConflict && !alreadyApplied;
            conflictReason = conflictResult.reason;
        }

        return JobPostMapper.toResponseWithApplyInfo(jobPost, canApply, conflictReason, alreadyApplied);
    }

    // ==================== JOB APPLICATION (Provider) ====================

    @Override
    @Transactional
    public JobApplicationResponse applyToJobPost(Long jobPostId, JobApplicationCreateRequest request) {
        User currentUser = authService.getCurrentUser();
        JobPost jobPost = getJobPostOrThrow(jobPostId);

        // Check job is open
        if (jobPost.getStatus() != JobPostStatus.OPEN) {
            throw new ApplicationException(ErrorConstant.JOB_POST_NOT_OPEN);
        }

        // Check not expired
        if (jobPost.getExpiresAt() != null && jobPost.getExpiresAt().isBefore(Instant.now())) {
            throw new ApplicationException(ErrorConstant.JOB_POST_EXPIRED);
        }

        // Check provider type match
        validateProviderTypeMatch(jobPost.getProviderType(), currentUser);

        // Check not already applied
        if (hasAlreadyApplied(jobPost, currentUser)) {
            throw new ApplicationException(ErrorConstant.JOB_APPLICATION_ALREADY_EXISTS);
        }

        // Check schedule conflict
        ScheduleConflictResult conflictResult = checkScheduleConflict(jobPost, currentUser);
        if (conflictResult.hasConflict) {
            // Throw exception với message chi tiết từ conflict result
            // Message sẽ chứa thông tin đầy đủ để FE hiển thị cho người dùng
            String detailedMessage = conflictResult.reason != null
                    ? conflictResult.reason
                    : ErrorConstant.JOB_APPLICATION_SCHEDULE_CONFLICT.getMessage();

            // Tạo exception với message chi tiết
            ApplicationException exception = new ApplicationException(ErrorConstant.JOB_APPLICATION_SCHEDULE_CONFLICT) {
                @Override
                public String getMessage() {
                    return detailedMessage;
                }
            };
            throw exception;
        }

        // Create application
        JobApplication application = JobApplication.builder()
                .jobPost(jobPost)
                .providerUser(currentUser)
                .coverNote(request.getCoverNote())
                .proposedPrice(request.getProposedPrice())
                .status(JobApplicationStatus.APPLIED)
                .build();

        application = jobApplicationRepository.save(application);
        log.info("User {} applied to job post {}", currentUser.getId(), jobPostId);

        // Initialize lazy collections trực tiếp trên entity đã save
        // Không cần reload vì entity đã có đầy đủ thông tin cần thiết
        // Chỉ cần initialize lazy collections của providerUser để tránh LazyInitializationException
        initializeProviderProfileForSerialization(application.getProviderUser());

        // Đảm bảo jobPost và các relationships được initialize
        if (application.getJobPost() != null) {
            Hibernate.initialize(application.getJobPost().getPostedBy());
        }

        // Notify customer
        String customerUUID = jobPost.getPostedBy().getUserUUID();
        NotificationRequest notificationRequest = NotificationRequest.builder()
                .title("Có ứng viên mới")
                .userUUID(customerUUID)
                .message("Có ứng viên mới ứng tuyển vào công việc: " + jobPost.getTitle())
                .type(NotificationType.info)
                .link("/profile?tab=jobs&jobPostId=" + jobPostId)
                .event(NEW_BOOKING)
                .build();
        eventPublisher.publishEvent(new NotificationEvent(this, customerUUID, NEW_BOOKING, notificationRequest));

        return JobApplicationMapper.toResponse(application);
    }

    @Override
    @Transactional
    public JobApplicationResponse withdrawApplication(Long applicationId) {
        User currentUser = authService.getCurrentUser();

        JobApplication application = jobApplicationRepository
                .findById(applicationId)
                .orElseThrow(() -> new ApplicationException(ErrorConstant.JOB_APPLICATION_NOT_FOUND));

        // Check ownership
        if (!application.getProviderUser().getId().equals(currentUser.getId())) {
            throw new ApplicationException(ErrorConstant.JOB_APPLICATION_NOT_OWNER);
        }

        if (application.getStatus() != JobApplicationStatus.APPLIED) {
            throw new ApplicationException(ErrorConstant.JOB_APPLICATION_INVALID_STATUS);
        }

        JobPost jobPost = application.getJobPost();

        application.setStatus(JobApplicationStatus.WITHDRAWN);
        application = jobApplicationRepository.save(application);
        log.info("User {} withdrew application {}", currentUser.getId(), applicationId);

        // Initialize lazy collections trực tiếp trên entity đã save
        // Không cần reload vì entity đã có đầy đủ thông tin cần thiết
        // Chỉ cần initialize lazy collections của providerUser để tránh LazyInitializationException
        initializeProviderProfileForSerialization(application.getProviderUser());

        // Đảm bảo jobPost và các relationships được initialize
        if (application.getJobPost() != null) {
            Hibernate.initialize(application.getJobPost().getPostedBy());
        }

        // Notify customer khi provider rút đơn
        String customerUUID = jobPost.getPostedBy().getUserUUID();
        NotificationRequest notificationRequest = NotificationRequest.builder()
                .title("Ứng viên đã rút đơn")
                .userUUID(customerUUID)
                .message("Một ứng viên đã rút đơn ứng tuyển cho công việc: " + jobPost.getTitle())
                .type(NotificationType.info)
                .link("/profile?tab=jobs&jobPostId=" + jobPost.getId())
                .event(BOOKING_CANCELLED)
                .build();
        eventPublisher.publishEvent(new NotificationEvent(this, customerUUID, BOOKING_CANCELLED, notificationRequest));

        return JobApplicationMapper.toResponse(application);
    }

    @Override
    @Transactional(readOnly = true)
    public JobApplicationResponse getApplicationForProvider(Long applicationId) {
        User currentUser = authService.getCurrentUser();

        JobApplication application = jobApplicationRepository
                .findByIdWithFullProfile(applicationId)
                .orElseThrow(() -> new ApplicationException(ErrorConstant.JOB_APPLICATION_NOT_FOUND));

        // Check ownership (provider)
        if (application.getProviderUser() == null
                || !application.getProviderUser().getId().equals(currentUser.getId())) {
            throw new ApplicationException(ErrorConstant.JOB_APPLICATION_NOT_OWNER);
        }

        initializeProviderProfileForSerialization(application.getProviderUser());
        return JobApplicationMapper.toResponse(application);
    }

    @Override
    @Transactional
    public JobApplicationResponse updateApplication(Long applicationId, JobApplicationCreateRequest request) {
        User currentUser = authService.getCurrentUser();

        JobApplication application = jobApplicationRepository
                .findById(applicationId)
                .orElseThrow(() -> new ApplicationException(ErrorConstant.JOB_APPLICATION_NOT_FOUND));

        // Check ownership (provider)
        if (application.getProviderUser() == null
                || !application.getProviderUser().getId().equals(currentUser.getId())) {
            throw new ApplicationException(ErrorConstant.JOB_APPLICATION_NOT_OWNER);
        }

        // Only allow update when application still APPLIED and job post OPEN
        JobPost jobPost = application.getJobPost();
        if (application.getStatus() != JobApplicationStatus.APPLIED
                || jobPost == null
                || jobPost.getStatus() != JobPostStatus.OPEN) {
            throw new ApplicationException(ErrorConstant.JOB_POST_STATUS_NOT_OPEN);
        }

        // Update fields if provided
        if (request.getCoverNote() != null) {
            application.setCoverNote(request.getCoverNote());
        }
        if (request.getProposedPrice() != null) {
            application.setProposedPrice(request.getProposedPrice());
        }

        application = jobApplicationRepository.save(application);
        initializeProviderProfileForSerialization(application.getProviderUser());
        if (application.getJobPost() != null) {
            Hibernate.initialize(application.getJobPost().getPostedBy());
        }

        return JobApplicationMapper.toResponse(application);
    }

    @Override
    @Transactional(readOnly = true)
    public JobApplicationResponse getApplicationForCustomer(Long jobPostId, Long applicationId) {
        User currentUser = authService.getCurrentUser();

        JobApplication application = jobApplicationRepository
                .findByIdWithFullProfile(applicationId)
                .orElseThrow(() -> new ApplicationException(ErrorConstant.JOB_APPLICATION_NOT_FOUND));

        // Validate job post matching
        if (application.getJobPost() == null
                || !application.getJobPost().getId().equals(jobPostId)) {
            throw new ApplicationException(ErrorConstant.JOB_APPLICATION_NOT_FOUND);
        }

        // Check ownership (customer)
        if (application.getJobPost().getPostedBy() == null
                || !application.getJobPost().getPostedBy().getId().equals(currentUser.getId())) {
            throw new ApplicationException(ErrorConstant.JOB_APPLICATION_NOT_POSTER);
        }

        initializeProviderProfileForSerialization(application.getProviderUser());
        return JobApplicationMapper.toResponse(application);
    }

    @Override
    @Transactional(readOnly = true)
    public JobApplicationPageResponse getMyApplications(String status, Pageable pageable) {
        User currentUser = authService.getCurrentUser();

        List<JobApplication> allApplications;
        if (status != null && !status.isEmpty()) {
            JobApplicationStatus appStatus = JobApplicationStatus.fromCode(status);
            if (appStatus != null) {
                allApplications =
                        jobApplicationRepository.findByProviderUserAndStatusIn(currentUser, List.of(appStatus));
            } else {
                allApplications = jobApplicationRepository.findByProviderUser(currentUser);
            }
        } else {
            allApplications = jobApplicationRepository.findByProviderUser(currentUser);
        }

        // Manual pagination
        int total = allApplications.size();
        int start = (int) pageable.getOffset();
        int end = Math.min(start + pageable.getPageSize(), total);
        List<JobApplication> pagedApps = start < total ? allApplications.subList(start, end) : new ArrayList<>();

        List<JobApplicationSummaryResponse> items =
                pagedApps.stream().map(JobApplicationMapper::toSummaryResponse).collect(Collectors.toList());

        return JobApplicationPageResponse.builder()
                .pageNo(pageable.getPageNumber() + 1)
                .pageSize(pageable.getPageSize())
                .totalPage((int) Math.ceil((double) total / pageable.getPageSize()))
                .totalElements(total)
                .items(items)
                .build();
    }

    @Override
    @Transactional(readOnly = true)
    public capstone.dhop.site.dto.response.booking.ChoreographerAppliedJobPostPageResponse
            getMyAppliedJobPostsForChoreographer(String status, Pageable pageable) {
        User currentUser = authService.getCurrentUser();

        // Validate user is a choreographer
        if (currentUser.getChoreography() == null) {
            throw new ApplicationException(ErrorConstant.JOB_POST_ACCESS_DENIED_NOT_CHOREOGRAPHER);
        }

        List<JobApplication> allApplications;
        if (status != null && !status.isEmpty()) {
            JobApplicationStatus appStatus = JobApplicationStatus.fromCode(status);
            if (appStatus != null) {
                allApplications =
                        jobApplicationRepository.findByProviderUserAndStatusIn(currentUser, List.of(appStatus));
            } else {
                allApplications = jobApplicationRepository.findByProviderUser(currentUser);
            }
        } else {
            allApplications = jobApplicationRepository.findByProviderUser(currentUser);
        }

        // Filter only CHOREOGRAPHER job posts
        List<JobApplication> choreographerApplications = allApplications.stream()
                .filter(app ->
                        app.getJobPost() != null && app.getJobPost().getProviderType() == JobProviderType.CHOREOGRAPHER)
                .toList();

        // Manual pagination
        int total = choreographerApplications.size();
        int start = (int) pageable.getOffset();
        int end = Math.min(start + pageable.getPageSize(), total);
        List<JobApplication> pagedApps =
                start < total ? choreographerApplications.subList(start, end) : new ArrayList<>();

        List<capstone.dhop.site.dto.response.booking.ChoreographerAppliedJobPostResponse> items = pagedApps.stream()
                .map(JobApplicationMapper::toChoreographerAppliedResponse)
                .filter(item -> item != null)
                .collect(Collectors.toList());

        return capstone.dhop.site.dto.response.booking.ChoreographerAppliedJobPostPageResponse.builder()
                .pageNo(pageable.getPageNumber() + 1)
                .pageSize(pageable.getPageSize())
                .totalPage((int) Math.ceil((double) total / pageable.getPageSize()))
                .totalElements(total)
                .items(items)
                .build();
    }

    @Override
    @Transactional(readOnly = true)
    public capstone.dhop.site.dto.response.booking.DancerAppliedJobPostPageResponse getMyAppliedJobPostsForDancer(
            String status, Pageable pageable) {
        User currentUser = authService.getCurrentUser();

        // Validate user is a dancer
        if (currentUser.getDancer() == null) {
            throw new ApplicationException(ErrorConstant.JOB_POST_ACCESS_DENIED_NOT_DANCER);
        }

        List<JobApplication> allApplications;
        if (status != null && !status.isEmpty()) {
            JobApplicationStatus appStatus = JobApplicationStatus.fromCode(status);
            if (appStatus != null) {
                allApplications =
                        jobApplicationRepository.findByProviderUserAndStatusIn(currentUser, List.of(appStatus));
            } else {
                allApplications = jobApplicationRepository.findByProviderUser(currentUser);
            }
        } else {
            allApplications = jobApplicationRepository.findByProviderUser(currentUser);
        }

        // Filter only DANCER job posts
        List<JobApplication> dancerApplications = allApplications.stream()
                .filter(app -> app.getJobPost() != null && app.getJobPost().getProviderType() == JobProviderType.DANCER)
                .toList();

        // Manual pagination
        int total = dancerApplications.size();
        int start = (int) pageable.getOffset();
        int end = Math.min(start + pageable.getPageSize(), total);
        List<JobApplication> pagedApps = start < total ? dancerApplications.subList(start, end) : new ArrayList<>();

        List<capstone.dhop.site.dto.response.booking.DancerAppliedJobPostResponse> items = pagedApps.stream()
                .map(JobApplicationMapper::toDancerAppliedResponse)
                .filter(item -> item != null)
                .collect(Collectors.toList());

        return capstone.dhop.site.dto.response.booking.DancerAppliedJobPostPageResponse.builder()
                .pageNo(pageable.getPageNumber() + 1)
                .pageSize(pageable.getPageSize())
                .totalPage((int) Math.ceil((double) total / pageable.getPageSize()))
                .totalElements(total)
                .items(items)
                .build();
    }

    // ==================== PRIVATE HELPER METHODS ====================

    private JobPost getJobPostOrThrow(Long jobPostId) {
        return jobPostRepository
                .findById(jobPostId)
                .orElseThrow(() -> new ApplicationException(ErrorConstant.JOB_POST_NOT_FOUND));
    }

    private void validateOwnership(JobPost jobPost, User user) {
        if (!jobPost.getPostedBy().getId().equals(user.getId())) {
            throw new ApplicationException(ErrorConstant.JOB_POST_NOT_OWNER);
        }
    }

    private void validateProviderTypeMatch(JobProviderType requiredType, User user) {
        if (requiredType == JobProviderType.DANCER) {
            if (user.getDancer() == null) {
                throw new ApplicationException(ErrorConstant.PROVIDER_TYPE_MISMATCH);
            }
        } else if (requiredType == JobProviderType.CHOREOGRAPHER) {
            if (user.getChoreography() == null) {
                throw new ApplicationException(ErrorConstant.PROVIDER_TYPE_MISMATCH);
            }
        }
    }

    private boolean hasAlreadyApplied(JobPost jobPost, User user) {
        // Nếu user chưa đăng nhập, không thể đã apply
        if (user == null) {
            return false;
        }
        // Sử dụng exists query tối giản để tránh FETCH JOIN nặng nề khi lặp qua nhiều job post
        return jobApplicationRepository.existsByJobPostIdAndProviderUserId(jobPost.getId(), user.getId());
    }

    private ScheduleConflictResult checkScheduleConflict(JobPost jobPost, User user) {
        // Lấy danh sách booking đang hoạt động một lần cho user hiện tại
        List<Booking> userBookings = getUserActiveBookings(user);
        return checkScheduleConflict(jobPost, user, userBookings);
    }

    /**
     * Version tối ưu: nhận sẵn danh sách booking đang hoạt động của user để có thể tái sử dụng
     * trong các vòng lặp (ví dụ danh sách job posts) mà không phải query DB nhiều lần.
     */
    private ScheduleConflictResult checkScheduleConflict(JobPost jobPost, User user, List<Booking> userBookings) {
        long conflictCheckStartTime = System.currentTimeMillis();
        // Validate không được đặt trong quá khứ
        LocalDateTime now = LocalDateTime.now(DateTimeUtils.VN_ZONE);

        // Check cho DANCER job post (dùng eventDate + startTime/endTime)
        if (jobPost.getProviderType() == JobProviderType.DANCER) {
            LocalDate eventDate = jobPost.getEventDate();
            LocalTime startTime = jobPost.getStartTime();
            LocalTime endTime = jobPost.getEndTime();

            if (eventDate == null || startTime == null || endTime == null) {
                // No schedule defined, no conflict
                return new ScheduleConflictResult(false, null);
            }

            // Validate không được đặt trong quá khứ
            LocalDateTime startDateTime = eventDate.atTime(startTime);
            if (startDateTime.isBefore(now)) {
                String reason = "Không thể đặt lịch trong quá khứ";
                return new ScheduleConflictResult(true, reason);
            }

            // Convert to Instant
            LocalDateTime endDateTime = eventDate.atTime(endTime);
            if (endTime.isBefore(startTime)) {
                endDateTime = eventDate.plusDays(1).atTime(endTime);
            }

            Instant jobStart = startDateTime.atZone(DateTimeUtils.VN_ZONE).toInstant();
            Instant jobEnd = endDateTime.atZone(DateTimeUtils.VN_ZONE).toInstant();

            for (Booking booking : userBookings) {
                Instant bookingStart = booking.getStartTime();
                Instant bookingEnd = booking.getEndTime();

                if (bookingStart != null && bookingEnd != null) {
                    // Check overlap với buffer time
                    Instant bookingEndWithBuffer = bookingEnd.plusSeconds(SESSION_BUFFER_MINUTES * 60);
                    Instant jobStartWithBuffer = jobStart.minusSeconds(SESSION_BUFFER_MINUTES * 60);

                    boolean overlap = jobStartWithBuffer.isBefore(bookingEndWithBuffer) && jobEnd.isAfter(bookingStart);
                    if (overlap) {
                        String reason = String.format(
                                "Bạn đã có booking #%d vào %s (%s - %s)",
                                booking.getId(),
                                DateTimeUtils.format(bookingStart),
                                DateTimeUtils.format(bookingStart),
                                DateTimeUtils.format(bookingEnd));

                        ScheduleConflictDetail detail = ScheduleConflictDetail.builder()
                                .bookingId(booking.getId())
                                .bookingStatus(booking.getStatus().getStatusName())
                                .conflictStartTime(DateTimeUtils.format(bookingStart))
                                .conflictEndTime(DateTimeUtils.format(bookingEnd))
                                .conflictMessage(reason)
                                .build();

                        return new ScheduleConflictResult(true, reason, detail);
                    }
                }
            }
        }
        // Check cho CHOREOGRAPHER job post (dùng training sessions)
        else if (jobPost.getProviderType() == JobProviderType.CHOREOGRAPHER) {
            if (jobPost.getTrainingSessions() == null
                    || jobPost.getTrainingSessions().isEmpty()) {
                // No training sessions defined, no conflict
                return new ScheduleConflictResult(false, null);
            }

            // Validate không được đặt trong quá khứ
            for (JobPostTrainingSession jobSession : jobPost.getTrainingSessions()) {
                if (jobSession.getScheduledTime() != null) {
                    if (jobSession.getScheduledTime().isBefore(now)) {
                        String reason = String.format(
                                "Không thể đặt buổi tập vào quá khứ: %s",
                                DateTimeUtils.format(jobSession
                                        .getScheduledTime()
                                        .atZone(DateTimeUtils.VN_ZONE)
                                        .toInstant()));
                        return new ScheduleConflictResult(true, reason);
                    }
                }
            }

            for (JobPostTrainingSession jobSession : jobPost.getTrainingSessions()) {
                if (jobSession.getScheduledTime() == null || jobSession.getDurationMinutes() == null) {
                    continue;
                }

                LocalDateTime sessionStart = jobSession.getScheduledTime();
                LocalDateTime sessionEnd = sessionStart.plusMinutes(jobSession.getDurationMinutes());
                Instant sessionStartInstant =
                        sessionStart.atZone(DateTimeUtils.VN_ZONE).toInstant();
                Instant sessionEndInstant =
                        sessionEnd.atZone(DateTimeUtils.VN_ZONE).toInstant();

                // Check với training sessions của các bookings
                for (Booking booking : userBookings) {
                    if (booking.getTrainingSessions() == null
                            || booking.getTrainingSessions().isEmpty()) {
                        continue;
                    }

                    for (TrainingSession bookingSession : booking.getTrainingSessions()) {
                        if (bookingSession.getScheduledTime() == null || bookingSession.getDurationMinutes() == null) {
                            continue;
                        }

                        LocalDateTime bookingSessionStart = bookingSession.getScheduledTime();
                        LocalDateTime bookingSessionEnd =
                                bookingSessionStart.plusMinutes(bookingSession.getDurationMinutes());
                        Instant bookingSessionStartInstant = bookingSessionStart
                                .atZone(DateTimeUtils.VN_ZONE)
                                .toInstant();
                        Instant bookingSessionEndInstant =
                                bookingSessionEnd.atZone(DateTimeUtils.VN_ZONE).toInstant();

                        // Check overlap với buffer time
                        Instant bookingSessionEndWithBuffer =
                                bookingSessionEndInstant.plusSeconds(SESSION_BUFFER_MINUTES * 60);
                        Instant sessionStartWithBuffer = sessionStartInstant.minusSeconds(SESSION_BUFFER_MINUTES * 60);

                        boolean overlap = sessionStartWithBuffer.isBefore(bookingSessionEndWithBuffer)
                                && sessionEndInstant.isAfter(bookingSessionStartInstant);

                        if (overlap) {
                            String reason = String.format(
                                    "Bạn đã có buổi tập trong booking #%d vào %s (%s - %s). Không thể ứng tuyển vào job post này.",
                                    booking.getId(),
                                    DateTimeUtils.format(bookingSessionStartInstant),
                                    DateTimeUtils.format(bookingSessionStartInstant),
                                    DateTimeUtils.format(bookingSessionEndInstant));

                            ScheduleConflictDetail detail = ScheduleConflictDetail.builder()
                                    .bookingId(booking.getId())
                                    .bookingStatus(booking.getStatus().getStatusName())
                                    .conflictStartTime(DateTimeUtils.format(bookingSessionStartInstant))
                                    .conflictEndTime(DateTimeUtils.format(bookingSessionEndInstant))
                                    .sessionInfo(String.format("Buổi tập số %d", bookingSession.getSessionNo()))
                                    .conflictMessage(reason)
                                    .build();

                            return new ScheduleConflictResult(true, reason, detail);
                        }
                    }
                }
            }
        }

        long totalTime = System.currentTimeMillis() - conflictCheckStartTime;
        if (totalTime > 10) { // Log nếu mất > 10ms
            log.warn(
                    "[PERF] checkScheduleConflict - Slow check: {}ms, jobPostId: {}, bookings: {}",
                    totalTime,
                    jobPost.getId(),
                    userBookings != null ? userBookings.size() : 0);
        }
        return new ScheduleConflictResult(false, null);
    }

    private List<Booking> getUserActiveBookings(User user) {
        long startTime = System.currentTimeMillis();
        List<Booking> result = new ArrayList<>();

        // Nếu user chưa đăng nhập, không có bookings nào
        if (user == null) {
            return result;
        }

        // ✅ OPTIMIZED: Query trực tiếp với status filter ở DB thay vì filter trong memory
        // Chỉ load bookings với BLOCKING statuses và chỉ load relationships cần thiết
        long queryTime = System.currentTimeMillis();
        List<String> blockingStatusesList =
                BLOCKING_STATUSES.stream().map(String::valueOf).toList();

        result = bookingRepository.findBlockingBookingsByUserId(user.getId(), blockingStatusesList);

        log.info(
                "[PERF] getUserActiveBookings - Optimized query time: {}ms, found: {}",
                System.currentTimeMillis() - queryTime,
                result.size());

        log.info(
                "[PERF] getUserActiveBookings - TOTAL time: {}ms, total bookings: {}",
                System.currentTimeMillis() - startTime,
                result.size());
        return result;
    }

    private Booking createBookingFromJobPost(JobPost jobPost, JobApplication application, BigDecimal price) {
        User customer = jobPost.getPostedBy();
        User provider = application.getProviderUser();

        Booking.BookingBuilder builder = Booking.builder()
                .customer(customer)
                .area(jobPost.getArea())
                .address(jobPost.getLocationText())
                .detail(jobPost.getDescription())
                .bookingDate(Instant.now())
                .status(statusHelperService.get(StatusEnum.BOOKING_PENDING))
                .previousStatus(statusHelperService.get(StatusEnum.BOOKING_PENDING))
                .price(price)
                .jobPost(jobPost);

        // Link to provider and set provider-specific fields
        if (jobPost.getProviderType() == JobProviderType.DANCER) {
            Dancer dancer = provider.getDancer();
            if (dancer != null) {
                builder.dancer(dancer);
            }

            // ================== VALIDATION RIÊNG CHO JOB POST (DANCER) ==================
            // Hiện tại JobPost chưa có bookingNature, nên truyền null.
            DancerJobPostTimeResult timeResult = validateDancerJobPostTime(
                    jobPost.getEventDate(), jobPost.getStartTime(), jobPost.getEndTime(), null);

            validateDancerJobPostAvailability(
                    dancer,
                    jobPost.getEventDate(),
                    timeResult.getStartInstant(),
                    timeResult.getEndInstant(),
                    jobPost.getNumberOfPeople());

            // Map DANCER-specific fields from JobPost to Booking
            builder.goal(jobPost.getGoal()) // Goal dùng chung cho cả DANCER và CHOREOGRAPHER
                    .referenceLink(jobPost.getReferenceLink())
                    // Clone to avoid shared Hibernate collection between JobPost and Booking
                    .danceTypes(
                            jobPost.getDanceTypes() != null
                                    ? new LinkedHashSet<>(jobPost.getDanceTypes())
                                    : new LinkedHashSet<>())
                    .performanceDurationMinutes(jobPost.getPerformanceDurationMinutes())
                    .bookingType(jobPost.getBookingType() != null ? jobPost.getBookingType() : "STANDARD_BOOKING")
                    // Map bookingNature từ bookingType
                    .bookingNature(
                            jobPost.getBookingType() != null
                                            && jobPost.getBookingType().equals("URGENT_BOOKING")
                                    ? "URGENT"
                                    : "STANDARD")
                    // callTime - JobPost hiện tại không có, có thể thêm sau nếu cần
                    .numberOfTeamMember(jobPost.getNumberOfPeople())
                    .startTime(timeResult.getStartInstant())
                    .endTime(timeResult.getEndInstant())
                    .performanceDate(jobPost.getEventDate()); // Set performance_date từ eventDate

        } else if (jobPost.getProviderType() == JobProviderType.CHOREOGRAPHER) {
            Choreography choreography = provider.getChoreography();
            if (choreography != null) {
                builder.choreography(choreography);
            }

            // Map CHOREOGRAPHER-specific fields from JobPost to Booking
            // ============================================================
            // FE NOTE: sessionDurationMinutes không còn được map từ job post
            // ============================================================
            // Thời lượng mỗi buổi tập được lấy từ durationMinutes trong
            // trainingSessionRequests (đã được copy vào TrainingSession).
            // Không còn field sessionDurationMinutes ở booking level cho job post flow.
            // ============================================================
            builder.goal(jobPost.getGoal())
                    // sessionDurationMinutes đã bỏ - lấy từ trainingSessionRequests
                    .numberOfTrainingSessions(jobPost.getNumberOfSessions())
                    .numberOfStudents(jobPost.getNumberOfStudents())
                    .numberOfMaleStudents(jobPost.getNumberOfMaleStudents()) // ✅ COPY FROM JOB POST
                    .numberOfFemaleStudents(jobPost.getNumberOfFemaleStudents()) // ✅ COPY FROM JOB POST
                    .averageAge(jobPost.getAverageAge())
                    .studentLevel(jobPost.getStudentLevel())
                    .currentLevel(
                            jobPost.getStudentLevel() != null
                                    ? jobPost.getStudentLevel().getName()
                                    : jobPost.getCurrentLevel())
                    .studentGender(jobPost.getStudentGender());
        }

        Booking booking = builder.build();

        // ====== Map act items từ JobPost sang Booking ======
        if (jobPost.getActItems() != null && !jobPost.getActItems().isEmpty()) {
            Set<BookingActItem> bookingActItems = new LinkedHashSet<>();
            int totalDuration = 0;

            for (JobPostActItem jobPostActItem : jobPost.getActItems()) {
                BookingActItem bookingActItem = BookingActItem.builder()
                        .booking(booking)
                        .danceType(jobPostActItem.getDanceType())
                        .songName(jobPostActItem.getSongName())
                        .durationMinutes(jobPostActItem.getDurationMinutes())
                        .description(jobPostActItem.getDescription())
                        .referenceLink(jobPostActItem.getReferenceLink())
                        .orderIndex(jobPostActItem.getOrderIndex())
                        .build();
                bookingActItems.add(bookingActItem);

                if (jobPostActItem.getDurationMinutes() != null) {
                    totalDuration += jobPostActItem.getDurationMinutes();
                }
            }

            booking.setActItems(bookingActItems);
            booking.setPerformanceDurationMinutes(totalDuration);
        }

        // ===================== PAYMENT (HOLD) LOGIC =====================
        // ⭐ Chuẩn hóa theo mô hình booking trực tiếp (DANCER/CHOREOGRAPHER)
        // Tính phí nền tảng và số tiền thực nhận của provider

        // Bước 1: Xác định giá gợi ý và giá customer (effectivePrice đã được tính ở line 617-638)
        BigDecimal suggestedPrice = price; // Giá gợi ý = effectivePrice (expectedPrice hoặc proposedPrice)
        BigDecimal customerPrice = price; // Giá customer trả = effectivePrice

        // Bước 2: Xác định giá áp dụng (appliedPrice = customerPrice vì không cho custom)
        BigDecimal appliedPrice = customerPrice; // Giá áp dụng = effectivePrice

        // Validate giá áp dụng
        if (appliedPrice == null || appliedPrice.compareTo(BigDecimal.ZERO) <= 0) {
            throw new ApplicationException(ErrorConstant.JOB_POST_INVALID_APPLIED_PRICE);
        }

        // Bước 3: Tính platform fee và provider amount (20/80 split)
        BigDecimal appliedPlatformFee = platformFeeService.calculatePlatformFee(appliedPrice); // 20% của appliedPrice
        BigDecimal appliedNet = appliedPrice.subtract(appliedPlatformFee); // 80% của appliedPrice

        // Bước 4: Set các field giá vào booking (giống y hệt booking trực tiếp)
        booking.setPrice(appliedPrice); // Tổng tiền customer trả (gross price, 100%)
        booking.setBasePrice(appliedNet); // Tiền provider thực nhận (net price, 80%)
        booking.setPlatformFee(appliedPlatformFee); // Phí nền tảng (20%)
        booking.setSuggestedPrice(suggestedPrice); // Giá gợi ý hệ thống = effectivePrice
        booking.setCustomerPrice(customerPrice); // Giá customer quyết định trả = effectivePrice

        // Bước 5: Kiểm tra ví khách hàng và trừ tiền TRƯỚC KHI set isPaid
        Wallet wallet = booking.getCustomer().getWallet();
        if (wallet == null || wallet.getBalance() == null) {
            throw new ApplicationException(ErrorConstant.INSUFFICIENT_BALLANCE);
        }
        if (wallet.getBalance().compareTo(appliedPrice) < 0) {
            throw new ApplicationException(ErrorConstant.INSUFFICIENT_BALLANCE);
        }
        wallet.setBalance(wallet.getBalance().subtract(appliedPrice));

        // ⭐ Bước 6: Set payment status SAU KHI đã trừ tiền thành công
        booking.setIsPaid(true); // ĐÃ THANH TOÁN (tiền đã được hold từ wallet)
        booking.setPaidAt(Instant.now()); // Thời gian thanh toán = thời điểm accept application

        // Log chi tiết để audit và debugging
        log.info(
                "💰 Payment completed for Job Post → Booking: " + "JobPostId={}, ApplicationId={}, "
                        + "AppliedPrice={}, PlatformFee={} (20%), ProviderNet={} (80%), "
                        + "WalletBalance={}, IsPaid=true",
                jobPost.getId(),
                application.getId(),
                appliedPrice,
                appliedPlatformFee,
                appliedNet,
                wallet.getBalance());

        // Lưu booking trước để có ID tham chiếu cho transaction
        booking = bookingRepository.save(booking);

        // Tạo giao dịch HOLDING (giữ tiền)
        Status holdStatus = statusHelperService.get(StatusEnum.WALLET_STATUS_BOOKING_HOLDING);
        WalletTransaction holdTransaction = WalletTransaction.builder()
                .wallet(wallet)
                .booking(booking)
                .type(WalletTransactionType.HOLDING)
                .amount(appliedPrice)
                .description("Giữ tiền booking từ bài đăng #" + jobPost.getId())
                .status(holdStatus)
                .build();
        if (wallet.getTransactions() == null) {
            wallet.setTransactions(new LinkedHashSet<>());
        }
        wallet.getTransactions().add(holdTransaction);
        walletTransactionRepository.save(holdTransaction);

        // Tạo BookingTransaction (pending) để tracking
        if (booking.getBookingTransactions() == null) {
            booking.setBookingTransactions(new LinkedHashSet<>());
        }
        BookingTransaction bookingTransaction = BookingTransaction.builder()
                .booking(booking)
                .price(appliedPrice)
                .type("Booking từ job post đã giữ tiền, chờ provider kích hoạt")
                .status(statusHelperService.get(StatusEnum.BOOKING_TRANSACTION_PENDING))
                .build();
        booking.getBookingTransactions().add(bookingTransaction);

        // Lưu lại ví sau khi trừ và thêm transaction
        walletRepository.save(wallet);
        booking = bookingRepository.save(booking);

        // Copy training sessions from JobPost to Booking (if available)
        if (jobPost.getProviderType() == JobProviderType.CHOREOGRAPHER
                && jobPost.getTrainingSessions() != null
                && !jobPost.getTrainingSessions().isEmpty()) {
            Choreography choreography = provider.getChoreography();
            if (choreography != null) {
                Set<TrainingSession> trainingSessions = new LinkedHashSet<>();
                int sessionNo = 1;

                // Sort by scheduledTime to maintain order
                List<JobPostTrainingSession> sortedJobSessions = jobPost.getTrainingSessions().stream()
                        .sorted(Comparator.comparing(JobPostTrainingSession::getScheduledTime))
                        .toList();

                for (JobPostTrainingSession jobSession : sortedJobSessions) {
                    TrainingSession trainingSession = TrainingSession.builder()
                            .scheduledTime(jobSession.getScheduledTime())
                            .durationMinutes(jobSession.getDurationMinutes())
                            .booking(booking)
                            .choreography(choreography)
                            .sessionNo(sessionNo++)
                            .status(statusHelperService.get(StatusEnum.SESSION_NOT_STARTED))
                            .choreographerChecked(false)
                            .customerChecked(false)
                            .build();
                    trainingSessions.add(trainingSession);
                }

                booking.setTrainingSessions(trainingSessions);
                // Update numberOfTrainingSessions to match actual count
                booking.setNumberOfTrainingSessions(trainingSessions.size());

                // Set performance_date từ training session đầu tiên (sớm nhất)
                if (!sortedJobSessions.isEmpty()) {
                    JobPostTrainingSession firstSession = sortedJobSessions.get(0);
                    if (firstSession.getScheduledTime() != null) {
                        LocalDate performanceDate = firstSession
                                .getScheduledTime()
                                .atZone(DateTimeUtils.VN_ZONE)
                                .toLocalDate();
                        booking.setPerformanceDate(performanceDate);
                    }
                }

                booking = bookingRepository.save(booking);
            }
        }

        // Note: desiredSongLinks đã được thay thế bằng actItems với referenceLink
        // Không cần copy desiredSongLinks từ JobPost sang Booking nữa

        return booking;
    }

    // ================== DANCER BOOKING VALIDATION FOR JOB POST ==================

    private static class DancerJobPostTimeResult {
        private final Instant startInstant;
        private final Instant endInstant;
        private final LocalDateTime startDateTime;
        private final LocalDateTime endDateTime;

        private DancerJobPostTimeResult(
                Instant startInstant, Instant endInstant, LocalDateTime startDateTime, LocalDateTime endDateTime) {
            this.startInstant = startInstant;
            this.endInstant = endInstant;
            this.startDateTime = startDateTime;
            this.endDateTime = endDateTime;
        }

        public Instant getStartInstant() {
            return startInstant;
        }

        public Instant getEndInstant() {
            return endInstant;
        }

        public LocalDateTime getStartDateTime() {
            return startDateTime;
        }

        public LocalDateTime getEndDateTime() {
            return endDateTime;
        }
    }

    /**
     * Validate thời gian cho booking DANCER tạo từ Job Post:
     * - Không cho start trong quá khứ
     * - Xử lý case endTime < startTime (qua ngày)
     * - Giới hạn tối đa 5 tiếng
     * - Nếu sau này có bookingNature cho JobPost, có thể truyền vào và áp dụng rule URGENT/STANDARD
     */
    private DancerJobPostTimeResult validateDancerJobPostTime(
            LocalDate eventDate, LocalTime startTime, LocalTime endTime, String bookingNatureRaw) {
        if (eventDate == null || startTime == null || endTime == null) {
            throw new ApplicationException(ErrorConstant.DATE_REQUIRED);
        }

        String bookingNature = null;
        if (bookingNatureRaw != null) {
            bookingNature = bookingNatureRaw.toUpperCase();
            if (!"STANDARD".equals(bookingNature) && !"URGENT".equals(bookingNature)) {
                throw new ApplicationException(ErrorConstant.JOB_POST_BOOKING_NATURE_INVALID);
            }
        }

        LocalDateTime startDateTime = eventDate.atTime(startTime);
        LocalDateTime endDateTime = eventDate.atTime(endTime);

        // Nếu endTime < startTime → coi là qua ngày hôm sau
        if (endTime.isBefore(startTime)) {
            endDateTime = eventDate.plusDays(1).atTime(endTime);
        }

        // Dùng DateTimeUtils để lấy "now" ở VN timezone
        LocalDateTime now = DateTimeUtils.getCurrentDateTime();

        // Không cho start trong quá khứ
        if (startDateTime.isBefore(now)) {
            throw new ApplicationException(ErrorConstant.BOOKING_DATE_IN_PAST);
        }

        // start phải < end
        if (!startDateTime.isBefore(endDateTime)) {
            throw new ApplicationException(ErrorConstant.INVALID_TIME_RANGE);
        }

        // Rule: tối đa 5 tiếng (300 phút)
        long durationMinutes =
                java.time.Duration.between(startDateTime, endDateTime).toMinutes();
        if (durationMinutes > 5 * 60L) {
            // Có thể đổi sang một ErrorConstant riêng nếu muốn message rõ hơn
            throw new ApplicationException(ErrorConstant.INVALID_TIME_RANGE);
        }

        // Nếu sau này có bookingNature cho JobPost, có thể bật logic URGENT/STANDARD ở đây
        if (bookingNature != null) {
            if ("URGENT".equals(bookingNature)) {
                LocalDateTime minTime = now.plusHours(16);
                LocalDateTime maxTime = now.plusHours(48);
                if (startDateTime.isBefore(minTime)) {
                    throw new ApplicationException(ErrorConstant.SHOW_URGENT_MIN);
                }
                if (startDateTime.isAfter(maxTime)) {
                    throw new ApplicationException(ErrorConstant.SHOW_URGENT_MAX);
                }
            } else if ("STANDARD".equals(bookingNature)) {
                LocalDateTime minStartTime = now.plusWeeks(1);
                if (startDateTime.isBefore(minStartTime)) {
                    throw new ApplicationException(ErrorConstant.SHOW_STANDARD_MIN);
                }
            }
        }

        Instant startInstant = DateTimeUtils.toInstant(startDateTime);
        Instant endInstant = DateTimeUtils.toInstant(endDateTime);

        return new DancerJobPostTimeResult(startInstant, endInstant, startDateTime, endDateTime);
    }

    /**
     * Validate dancer & crew availability cho booking tạo từ Job Post (DANCER):
     * - Dancer không unavailable ngày đó
     * - numberOfPeople > 0
     * - Đủ crew chưa full 3 booking
     * - Đủ crew không trùng lịch (CrewAvailabilityService)
     */
    private void validateDancerJobPostAvailability(
            Dancer dancer, LocalDate eventDate, Instant startInstant, Instant endInstant, Integer numberOfPeople) {
        if (numberOfPeople == null || numberOfPeople <= 0) {
            throw new ApplicationException(ErrorConstant.CREW_MEMBER_NOT_NULL);
        }

        if (dancer == null || dancer.getUser() == null) {
            throw new ApplicationException(ErrorConstant.DANCER_NOT_FOUND);
        }

        // Dancer không unavailable ngày đó
        if (userUnavailableService.isUserUnavailable(dancer.getUser().getId(), eventDate)) {
            throw new ApplicationException(ErrorConstant.USER_UNAVAILABLE_ON_DATE);
        }

        // Đủ crew chưa full 3 booking
        long activeCrewCount = 0;
        if (dancer.getCrewDanceGroups() != null) {
            for (CrewDanceGroup crew : dancer.getCrewDanceGroups()) {
                if (crew != null && crewAvailabilityService.canAcceptNewBooking(crew.getId())) {
                    activeCrewCount++;
                }
            }
        }
        if (activeCrewCount < numberOfPeople) {
            throw new ApplicationException(ErrorConstant.CREW_MEMBERS_INSUFFICIENT_WITH_USER_DEMAND);
        }

        // Đủ crew không trùng lịch
        CrewAvailabilityResponse availability =
                crewAvailabilityService.getCrewAvailability(dancer.getId(), startInstant, endInstant);

        if (availability.getAvailableCrewMembers() < numberOfPeople) {
            throw new ApplicationException(ErrorConstant.INSUFFICIENT_AVAILABLE_CREW_MEMBERS);
        }
    }

    private void notifyApplicantsAboutUpdate(JobPost jobPost) {
        for (JobApplication app : jobPost.getApplications()) {
            if (app.getStatus() == JobApplicationStatus.APPLIED) {
                String userUUID = app.getProviderUser().getUserUUID();
                NotificationRequest notificationRequest = NotificationRequest.builder()
                        .title("Công việc đã được cập nhật")
                        .userUUID(userUUID)
                        .message("Công việc bạn đã ứng tuyển đã được cập nhật: " + jobPost.getTitle())
                        .type(NotificationType.info)
                        .link("/jobs/" + jobPost.getId())
                        .event(BOOKING_ACCEPTED)
                        .build();
                eventPublisher.publishEvent(
                        new NotificationEvent(this, userUUID, BOOKING_ACCEPTED, notificationRequest));
            }
        }
    }

    private void notifyApplicantsAboutCancellation(JobPost jobPost) {
        for (JobApplication app : jobPost.getApplications()) {
            if (app.getStatus() == JobApplicationStatus.APPLIED) {
                String userUUID = app.getProviderUser().getUserUUID();
                NotificationRequest notificationRequest = NotificationRequest.builder()
                        .title("Công việc đã bị hủy")
                        .userUUID(userUUID)
                        .message("Công việc bạn đã ứng tuyển đã bị hủy: " + jobPost.getTitle())
                        .type(NotificationType.warning)
                        .link("/profile?tab=applications")
                        .event(BOOKING_CANCELLED)
                        .build();
                eventPublisher.publishEvent(
                        new NotificationEvent(this, userUUID, BOOKING_CANCELLED, notificationRequest));
            }
        }
    }

    private Instant resolveExpiresAtWithSafeBuffer(
            LocalDate eventDate, LocalTime startTime, Instant requestedExpiresAt) {
        Instant defaultExpiry = requestedExpiresAt != null
                ? requestedExpiresAt
                : Instant.now().plusSeconds(DEFAULT_EXPIRY_DAYS * 24 * 60 * 60L);

        if (eventDate == null || startTime == null) {
            return defaultExpiry;
        }

        LocalDateTime eventDateTime = LocalDateTime.of(eventDate, startTime);
        Instant eventInstant = eventDateTime.atZone(DateTimeUtils.VN_ZONE).toInstant();
        Instant hardLimit = eventInstant.minusSeconds(SAFE_EVENT_BUFFER_HOURS * 60L * 60L);

        if (hardLimit.isBefore(Instant.now())) {
            throw new ApplicationException(ErrorConstant.JOB_POST_EVENT_TOO_SOON);
        }

        if (requestedExpiresAt == null || requestedExpiresAt.isAfter(hardLimit)) {
            return hardLimit;
        }

        return requestedExpiresAt;
    }

    /**
     * Force initialize lazy collections của provider profile để tránh LazyInitializationException khi serialize JSON.
     * Phải được gọi trong transaction (@Transactional).
     */
    private void initializeProviderProfileForSerialization(User user) {
        if (user == null) {
            return;
        }

        // Initialize Dancer profile collections
        Dancer dancer = user.getDancer();
        if (dancer != null) {
            Hibernate.initialize(dancer.getProfiles());
            if (dancer.getProfiles() != null && !dancer.getProfiles().isEmpty()) {
                for (DancerProfile profile : dancer.getProfiles()) {
                    // Force initialize ElementCollection
                    Hibernate.initialize(profile.getVideos());
                    Hibernate.initialize(profile.getImages());
                    Hibernate.initialize(profile.getAchievements());
                    Hibernate.initialize(profile.getExperiences());
                }
            }
            Hibernate.initialize(dancer.getAreas());
            Hibernate.initialize(dancer.getDanceTypes());
            Hibernate.initialize(dancer.getCrewDanceGroups());
            Hibernate.initialize(dancer.getExtraServices());
        }

        // Initialize Choreographer profile collections
        Choreography choreography = user.getChoreography();
        if (choreography != null) {
            Hibernate.initialize(choreography.getProfiles());
            if (choreography.getProfiles() != null
                    && !choreography.getProfiles().isEmpty()) {
                for (ChoreographerProfile profile : choreography.getProfiles()) {
                    // Force initialize ElementCollection
                    Hibernate.initialize(profile.getVideos());
                    Hibernate.initialize(profile.getImages());
                    Hibernate.initialize(profile.getAchievements());
                    Hibernate.initialize(profile.getExperiences());
                }
            }
            Hibernate.initialize(choreography.getAreas());
            Hibernate.initialize(choreography.getDanceTypes());
            Hibernate.initialize(choreography.getPerformances());
            // Initialize videos and images for each Performance to avoid lazy initialization exception
            if (choreography.getPerformances() != null
                    && !choreography.getPerformances().isEmpty()) {
                for (Performance performance : choreography.getPerformances()) {
                    Hibernate.initialize(performance.getVideos());
                    Hibernate.initialize(performance.getImages());
                }
            }
            Hibernate.initialize(choreography.getExtraServices());
        }
    }

    // Helper class for schedule conflict result
    private static class ScheduleConflictResult {
        boolean hasConflict;
        String reason;

        @SuppressWarnings("unused")
        ScheduleConflictDetail conflictDetail; // Thông tin chi tiết conflict (có thể dùng trong tương lai)

        ScheduleConflictResult(boolean hasConflict, String reason) {
            this.hasConflict = hasConflict;
            this.reason = reason;
            this.conflictDetail = null;
        }

        ScheduleConflictResult(boolean hasConflict, String reason, ScheduleConflictDetail conflictDetail) {
            this.hasConflict = hasConflict;
            this.reason = reason;
            this.conflictDetail = conflictDetail;
        }
    }

    // ==================== NEW METHODS WITH SEPARATED RESPONSES ====================

    @Override
    @Transactional
    public DancerJobPostResponse createDancerJobPostV2(DancerJobPostCreateRequest request) {
        User currentUser = authService.getCurrentUser();

        // Validate area if provided
        Area area = null;
        if (request.getAreaId() != null) {
            area = areaRepository
                    .findById(request.getAreaId())
                    .orElseThrow(() -> new ApplicationException(ErrorConstant.AREA_NOT_FOUND));
        }

        if (request.getEventDate() == null || request.getStartTime() == null) {
            throw new ApplicationException(ErrorConstant.DATE_REQUIRED);
        }

        Instant expiresAt =
                resolveExpiresAtWithSafeBuffer(request.getEventDate(), request.getStartTime(), request.getExpiresAt());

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
                    throw new ApplicationException(ErrorConstant.JOB_POST_DANCE_TYPE_INACTIVE);
                }
                danceTypes.add(danceType);
            }
        }

        // Validate and get BookingGoal if goalId provided (for DANCER)
        BookingGoal goal = null;
        if (request.getGoalId() != null) {
            goal = bookingGoalRepository
                    .findById(request.getGoalId())
                    .orElseThrow(() -> new ApplicationException(ErrorConstant.EXTRA_SERVICE_NOT_FOUND));
            // Validate goal is for DANCER
            if (goal.getProviderType() != JobProviderType.DANCER) {
                throw new ApplicationException(ErrorConstant.PROVIDER_TYPE_MISMATCH);
            }
            // Validate goal is active
            if (!goal.getIsActive()) {
                throw new ApplicationException(ErrorConstant.JOB_POST_GOAL_INACTIVE);
            }
        }

        // Build JobPost
        JobPost jobPost = JobPost.builder()
                .title(request.getTitle())
                .description(request.getDescription())
                .providerType(JobProviderType.DANCER)
                .expectedPrice(request.getExpectedPrice())
                .eventDate(request.getEventDate())
                .startTime(request.getStartTime())
                .endTime(request.getEndTime())
                .area(area)
                .locationText(request.getLocationText())
                .status(JobPostStatus.OPEN)
                .expiresAt(expiresAt)
                .postedBy(currentUser)
                .goal(goal) // Goal dùng chung cho cả DANCER và CHOREOGRAPHER
                // DANCER-specific fields
                .referenceLink(request.getReferenceLink())
                .specificSong(request.getSpecificSong())
                .performanceDurationMinutes(request.getPerformanceDurationMinutes())
                .bookingType(
                        request.getBookingNature() != null && "URGENT".equals(request.getBookingNature())
                                ? "URGENT_BOOKING"
                                : "STANDARD_BOOKING") // Map từ bookingNature
                .numberOfPeople(request.getNumberOfPeople())
                // Dance Types (backward compatibility - có thể lấy từ actItems)
                .danceTypes(danceTypes)
                .build();

        jobPost = jobPostRepository.save(jobPost);

        // ====== Map act items (kịch bản từng tiết mục) nếu có ======
        if (request.getActItems() != null && !request.getActItems().isEmpty()) {
            Set<JobPostActItem> actItems = new LinkedHashSet<>();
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

                JobPostActItem actItem = JobPostActItem.builder()
                        .jobPost(jobPost)
                        .danceType(actDanceType)
                        .songName(actRequest.getSongName())
                        .durationMinutes(durationMinutes)
                        .description(actRequest.getDescription())
                        .referenceLink(actRequest.getReferenceLink())
                        .orderIndex(actRequest.getOrderIndex())
                        .build();
                actItems.add(actItem);
            }

            jobPost.setActItems(actItems);
            jobPost.setPerformanceDurationMinutes(totalDuration);
            jobPost = jobPostRepository.save(jobPost);
        } else {
            // Backward compatibility: Nếu không có actItems, dùng performanceDurationMinutes từ request
            jobPost.setPerformanceDurationMinutes(request.getPerformanceDurationMinutes());
            jobPost = jobPostRepository.save(jobPost);
        }

        // Save desired song links if provided (backward compatibility - DEPRECATED)
        if (request.getDesiredSongLinks() != null
                && !request.getDesiredSongLinks().isEmpty()) {
            for (String songLink : request.getDesiredSongLinks()) {
                JobPostDesiredSongLink link = JobPostDesiredSongLink.builder()
                        .jobPost(jobPost)
                        .songLink(songLink)
                        .build();
                jobPost.getDesiredSongLinks().add(link);
            }
            jobPost = jobPostRepository.save(jobPost);
        }

        log.info("Created DANCER job post {} by user {}", jobPost.getId(), currentUser.getId());

        return JobPostMapper.toDancerResponse(jobPost);
    }

    @Override
    @Transactional
    public ChoreographerJobPostResponse createChoreographerJobPostV2(ChoreographerJobPostCreateRequest request) {
        User currentUser = authService.getCurrentUser();

        // Validate area if provided
        Area area = null;
        if (request.getAreaId() != null) {
            area = areaRepository
                    .findById(request.getAreaId())
                    .orElseThrow(() -> new ApplicationException(ErrorConstant.AREA_NOT_FOUND));
        }

        // Set default expiry if not provided
        Instant expiresAt = request.getExpiresAt();
        if (expiresAt == null) {
            expiresAt = Instant.now().plusSeconds(DEFAULT_EXPIRY_DAYS * 24 * 60 * 60L);
        }

        // Validate and get BookingGoal if goalId provided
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
                throw new ApplicationException(ErrorConstant.JOB_POST_GOAL_INACTIVE);
            }
        }

        StudentLevel studentLevel = null;
        if (request.getStudentLevelId() != null) {
            studentLevel = studentLevelRepository
                    .findById(request.getStudentLevelId())
                    .orElseThrow(() -> new ApplicationException(ErrorConstant.STUDENT_LEVEL_NOT_FOUND));
            if (!Boolean.TRUE.equals(studentLevel.getIsActive())) {
                throw new ApplicationException(ErrorConstant.JOB_POST_STUDENT_LEVEL_INACTIVE);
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
                    throw new ApplicationException(ErrorConstant.JOB_POST_DANCE_TYPE_INACTIVE);
                }
                danceTypes.add(danceType);
            }
        }

        // Validate training sessions if provided
        Integer calculatedNumberOfSessions = request.getNumberOfSessions();
        if (request.getTrainingSessionRequests() != null
                && !request.getTrainingSessionRequests().isEmpty()) {
            // Nếu có training sessions, tính numberOfSessions từ số lượng sessions
            calculatedNumberOfSessions = request.getTrainingSessionRequests().size();

            // Validate: scheduledTime không được trong quá khứ
            LocalDateTime now = LocalDateTime.now(DateTimeUtils.VN_ZONE);
            for (capstone.dhop.site.dto.request.training.TrainingSessionRequest sessionReq :
                    request.getTrainingSessionRequests()) {
                if (sessionReq.getScheduledTime() != null
                        && sessionReq.getScheduledTime().isBefore(now)) {
                    throw new ApplicationException(ErrorConstant.BOOKING_DATE_IN_PAST);
                }
            }
        }

        // Build JobPost
        // ============================================================
        // FE NOTE: sessionDurationMinutes đã được bỏ khỏi job post
        // ============================================================
        // Khách hàng tự quyết định thời lượng mỗi buổi tập thông qua
        // durationMinutes trong trainingSessionRequests (tối thiểu 30 phút).
        // Không còn field sessionDurationMinutes ở job post level.
        // ============================================================
        JobPost jobPost = JobPost.builder()
                .title(request.getTitle())
                .description(request.getDescription())
                .providerType(JobProviderType.CHOREOGRAPHER)
                .expectedPrice(request.getExpectedPrice())
                .numberOfSessions(calculatedNumberOfSessions)
                // sessionDurationMinutes đã bỏ - khách hàng tự quyết định qua trainingSessionRequests
                // eventDate, startTime, endTime không có trong ChoreographerJobPostCreateRequest
                // vì CHOREOGRAPHER job post không cần schedule cố định
                .area(area)
                .locationText(request.getLocationText())
                .status(JobPostStatus.OPEN)
                .expiresAt(expiresAt)
                .postedBy(currentUser)
                // Dance Types
                .danceTypes(danceTypes)
                // CHOREOGRAPHER-specific fields
                .goal(goal)
                .numberOfStudents(request.getNumberOfStudents())
                .numberOfMaleStudents(request.getNumberOfMaleStudents()) // ✅ ADDED
                .numberOfFemaleStudents(request.getNumberOfFemaleStudents()) // ✅ ADDED
                .averageAge(request.getAverageAge())
                .studentLevel(studentLevel)
                // Tự động lấy currentLevel từ studentLevel.getName() khi có studentLevelId
                .currentLevel(studentLevel != null ? studentLevel.getName() : null)
                .studentGender(request.getStudentGender())
                .referenceLink(request.getReferenceLink())
                .build();

        jobPost = jobPostRepository.save(jobPost);

        // Save desired song links if provided
        if (request.getDesiredSongLinks() != null
                && !request.getDesiredSongLinks().isEmpty()) {
            for (String songLink : request.getDesiredSongLinks()) {
                JobPostDesiredSongLink link = JobPostDesiredSongLink.builder()
                        .jobPost(jobPost)
                        .songLink(songLink)
                        .build();
                jobPost.getDesiredSongLinks().add(link);
            }
            jobPost = jobPostRepository.save(jobPost);
        }

        // Save training sessions if provided
        if (request.getTrainingSessionRequests() != null
                && !request.getTrainingSessionRequests().isEmpty()) {
            Set<JobPostTrainingSession> trainingSessions = new LinkedHashSet<>();
            int order = 1;
            for (capstone.dhop.site.dto.request.training.TrainingSessionRequest sessionReq :
                    request.getTrainingSessionRequests()) {
                JobPostTrainingSession jobPostSession = JobPostTrainingSession.builder()
                        .jobPost(jobPost)
                        .scheduledTime(sessionReq.getScheduledTime())
                        .durationMinutes(sessionReq.getDurationMinutes())
                        .sessionOrder(order++)
                        .build();
                trainingSessions.add(jobPostSession);
            }
            jobPost.setTrainingSessions(trainingSessions);
            jobPost = jobPostRepository.save(jobPost);
        }

        log.info("Created CHOREOGRAPHER job post {} by user {}", jobPost.getId(), currentUser.getId());

        return JobPostMapper.toChoreographerResponse(jobPost);
    }

    @Override
    @Transactional(readOnly = true)
    public DancerJobPostDetailResponse getDancerJobPostDetail(Long jobPostId) {
        User currentUser = authService.getCurrentUser();
        JobPost jobPost = getJobPostOrThrow(jobPostId);

        validateOwnership(jobPost, currentUser);
        if (jobPost.getProviderType() != JobProviderType.DANCER) {
            throw new ApplicationException(ErrorConstant.PROVIDER_TYPE_MISMATCH);
        }

        // Load applications với providerUser đã được fetch để tránh lazy initialization
        List<JobApplication> applications = jobApplicationRepository.findByJobPost(jobPostId);

        // Initialize provider profiles before mapping to avoid lazy initialization exception.
        // Đã gói gọn logic initialize trong helper để tránh lặp code và giảm overhead không cần thiết.
        for (JobApplication application : applications) {
            initializeProviderProfileForSerialization(application.getProviderUser());
        }

        // Initialize actItems collection for DANCER job posts
        if (jobPost.getActItems() != null) {
            Hibernate.initialize(jobPost.getActItems());
            jobPost.getActItems().forEach(actItem -> {
                if (actItem.getDanceType() != null) {
                    Hibernate.initialize(actItem.getDanceType());
                }
            });
        }

        // Map sau khi đã initialize tất cả collections
        List<JobApplicationResponse> applicationResponses =
                applications.stream().map(JobApplicationMapper::toResponse).collect(Collectors.toList());

        return JobPostMapper.toDancerDetailResponse(jobPost, applicationResponses);
    }

    @Override
    @Transactional(readOnly = true)
    public ChoreographerJobPostDetailResponse getChoreographerJobPostDetail(Long jobPostId) {
        User currentUser = authService.getCurrentUser();
        JobPost jobPost = getJobPostOrThrow(jobPostId);

        validateOwnership(jobPost, currentUser);
        if (jobPost.getProviderType() != JobProviderType.CHOREOGRAPHER) {
            throw new ApplicationException(ErrorConstant.PROVIDER_TYPE_MISMATCH);
        }

        // Load applications với providerUser đã được fetch để tránh lazy initialization
        List<JobApplication> applications = jobApplicationRepository.findByJobPost(jobPostId);

        // Initialize provider profiles before mapping to avoid lazy initialization exception.
        for (JobApplication application : applications) {
            initializeProviderProfileForSerialization(application.getProviderUser());
        }

        // Map sau khi đã initialize tất cả collections
        List<JobApplicationResponse> applicationResponses =
                applications.stream().map(JobApplicationMapper::toResponse).collect(Collectors.toList());

        return JobPostMapper.toChoreographerDetailResponse(jobPost, applicationResponses);
    }

    @Override
    @Transactional(readOnly = true)
    public DancerJobPostPageResponse getOpenDancerJobPosts(Long areaId, Pageable pageable) {
        long totalStartTime = System.currentTimeMillis();

        // Lấy current user (có thể null nếu chưa đăng nhập - API này là public)
        long authStartTime = System.currentTimeMillis();
        User currentUser = null;
        boolean isAuthenticated = false;
        try {
            currentUser = authService.getCurrentUser();
            isAuthenticated = true;
        } catch (Exception e) {
            // User chưa đăng nhập, currentUser = null
            log.debug("User chưa đăng nhập, sẽ hiển thị job posts mà không check canApply/alreadyApplied");
        }
        log.info("[PERF] getOpenDancerJobPosts - Auth time: {}ms", System.currentTimeMillis() - authStartTime);

        long queryStartTime = System.currentTimeMillis();
        Instant now = Instant.now();
        Page<JobPost> page = jobPostRepository.searchOpenJobsForProviderPaged(
                JobPostStatus.OPEN, JobProviderType.DANCER, areaId, now, pageable);
        log.info(
                "[PERF] getOpenDancerJobPosts - Main query time: {}ms, items: {}",
                System.currentTimeMillis() - queryStartTime,
                page.getContent().size());

        // ✅ BATCH LOAD: Eager load tất cả relationships bằng batch queries thay vì N+1
        // Chiến lược: Tách thành nhiều queries riêng để tránh Cartesian product
        long batchLoadStartTime = System.currentTimeMillis();
        List<Long> jobPostIds = page.getContent().stream().map(JobPost::getId).toList();
        if (!jobPostIds.isEmpty()) {
            // Load basic relationships (ManyToOne)
            Map<Long, JobPost> jobPostMap =
                    page.getContent().stream().collect(Collectors.toMap(JobPost::getId, jp -> jp));

            long basicRelTime = System.currentTimeMillis();
            // Batch load và merge vào map
            jobPostRepository.findByIdsWithBasicRelations(jobPostIds).forEach(jp -> {
                JobPost existing = jobPostMap.get(jp.getId());
                if (existing != null) {
                    existing.setArea(jp.getArea());
                    existing.setPostedBy(jp.getPostedBy());
                    existing.setGoal(jp.getGoal());
                }
            });
            log.info(
                    "[PERF] getOpenDancerJobPosts - Basic relations load: {}ms",
                    System.currentTimeMillis() - basicRelTime);

            // Batch load collections (ManyToMany, OneToMany) - tách riêng để tránh Cartesian product
            long danceTypesTime = System.currentTimeMillis();
            jobPostRepository.findByIdsWithDanceTypes(jobPostIds).forEach(jp -> {
                JobPost existing = jobPostMap.get(jp.getId());
                if (existing != null && jp.getDanceTypes() != null) {
                    existing.setDanceTypes(jp.getDanceTypes());
                }
            });
            log.info(
                    "[PERF] getOpenDancerJobPosts - DanceTypes load: {}ms",
                    System.currentTimeMillis() - danceTypesTime);

            long applicationsTime = System.currentTimeMillis();
            jobPostRepository.findByIdsWithApplications(jobPostIds).forEach(jp -> {
                JobPost existing = jobPostMap.get(jp.getId());
                if (existing != null && jp.getApplications() != null) {
                    existing.setApplications(jp.getApplications());
                }
            });
            log.info(
                    "[PERF] getOpenDancerJobPosts - Applications load: {}ms",
                    System.currentTimeMillis() - applicationsTime);

            long songLinksTime = System.currentTimeMillis();
            jobPostRepository.findByIdsWithDesiredSongLinks(jobPostIds).forEach(jp -> {
                JobPost existing = jobPostMap.get(jp.getId());
                if (existing != null && jp.getDesiredSongLinks() != null) {
                    existing.setDesiredSongLinks(jp.getDesiredSongLinks());
                }
            });
            log.info(
                    "[PERF] getOpenDancerJobPosts - DesiredSongLinks load: {}ms",
                    System.currentTimeMillis() - songLinksTime);

            long actItemsTime = System.currentTimeMillis();
            jobPostRepository.findByIdsWithActItems(jobPostIds).forEach(jp -> {
                JobPost existing = jobPostMap.get(jp.getId());
                if (existing != null && jp.getActItems() != null) {
                    existing.setActItems(jp.getActItems());
                }
            });
            log.info("[PERF] getOpenDancerJobPosts - ActItems load: {}ms", System.currentTimeMillis() - actItemsTime);
        }
        log.info(
                "[PERF] getOpenDancerJobPosts - Total batch load time: {}ms",
                System.currentTimeMillis() - batchLoadStartTime);

        // Chuẩn bị bookings một lần để tái sử dụng trong vòng lặp, tránh query lặp lại
        long bookingsStartTime = System.currentTimeMillis();
        List<Booking> userBookings =
                isAuthenticated && currentUser != null ? getUserActiveBookings(currentUser) : Collections.emptyList();
        log.info(
                "[PERF] getOpenDancerJobPosts - Get user bookings time: {}ms, count: {}",
                System.currentTimeMillis() - bookingsStartTime,
                userBookings.size());

        // ✅ BATCH LOAD: Lấy tất cả applications của user cho các job posts này một lần
        // Thay vì gọi hasAlreadyApplied() N lần (N+1 query), chỉ gọi 1 query duy nhất
        long appliedCheckStartTime = System.currentTimeMillis();
        Set<Long> appliedJobPostIds = Collections.emptySet();
        if (isAuthenticated && currentUser != null && !jobPostIds.isEmpty()) {
            appliedJobPostIds =
                    jobApplicationRepository
                            .findByJobPostIdInAndProviderUserId(jobPostIds, currentUser.getId())
                            .stream()
                            .map(app -> app.getJobPost().getId())
                            .collect(Collectors.toSet());
        }
        log.info(
                "[PERF] getOpenDancerJobPosts - Check applied job posts time: {}ms",
                System.currentTimeMillis() - appliedCheckStartTime);

        long mappingStartTime = System.currentTimeMillis();
        long conflictCheckTotalTime = 0;
        List<DancerJobPostResponse> items = new ArrayList<>();
        for (JobPost jobPost : page.getContent()) {
            Boolean canApply = null; // null nếu chưa đăng nhập
            String conflictReason = null;
            // ✅ Sử dụng Set lookup O(1) thay vì query DB riêng lẻ
            boolean alreadyApplied = appliedJobPostIds.contains(jobPost.getId());

            if (isAuthenticated && currentUser != null) {
                // Chỉ check khi đã đăng nhập
                long conflictStartTime = System.currentTimeMillis();
                ScheduleConflictResult conflictResult = checkScheduleConflict(jobPost, currentUser, userBookings);
                conflictCheckTotalTime += (System.currentTimeMillis() - conflictStartTime);
                canApply = !conflictResult.hasConflict && !alreadyApplied;
                conflictReason = conflictResult.reason;
            }

            DancerJobPostResponse response =
                    JobPostMapper.toDancerResponseWithApplyInfo(jobPost, canApply, conflictReason, alreadyApplied);
            if (response != null) {
                items.add(response);
            }
        }
        log.info(
                "[PERF] getOpenDancerJobPosts - Conflict check total time: {}ms (avg: {}ms per item)",
                conflictCheckTotalTime,
                page.getContent().isEmpty()
                        ? 0
                        : conflictCheckTotalTime / page.getContent().size());
        log.info("[PERF] getOpenDancerJobPosts - Mapping time: {}ms", System.currentTimeMillis() - mappingStartTime);

        long totalTime = System.currentTimeMillis() - totalStartTime;
        log.info("[PERF] getOpenDancerJobPosts - TOTAL TIME: {}ms ({}s)", totalTime, totalTime / 1000.0);

        return DancerJobPostPageResponse.builder()
                .pageNo(pageable.getPageNumber() + 1)
                .pageSize(pageable.getPageSize())
                .totalPage(page.getTotalPages())
                .totalElements((int) page.getTotalElements())
                .items(items)
                .build();
    }

    @Override
    @Transactional(readOnly = true)
    public ChoreographerJobPostPageResponse getOpenChoreographerJobPosts(Long areaId, Pageable pageable) {
        long totalStartTime = System.currentTimeMillis();

        // Lấy current user (có thể null nếu chưa đăng nhập - API này là public)
        long authStartTime = System.currentTimeMillis();
        User currentUser = null;
        boolean isAuthenticated = false;
        try {
            currentUser = authService.getCurrentUser();
            isAuthenticated = true;
        } catch (Exception e) {
            // User chưa đăng nhập, currentUser = null
            log.debug("User chưa đăng nhập, sẽ hiển thị job posts mà không check canApply/alreadyApplied");
        }
        log.info("[PERF] getOpenChoreographerJobPosts - Auth time: {}ms", System.currentTimeMillis() - authStartTime);

        long queryStartTime = System.currentTimeMillis();
        Instant now = Instant.now();
        Page<JobPost> page = jobPostRepository.searchOpenJobsForProviderPaged(
                JobPostStatus.OPEN, JobProviderType.CHOREOGRAPHER, areaId, now, pageable);
        log.info(
                "[PERF] getOpenChoreographerJobPosts - Main query time: {}ms, items: {}",
                System.currentTimeMillis() - queryStartTime,
                page.getContent().size());

        // ✅ BATCH LOAD: Eager load tất cả relationships bằng batch queries thay vì N+1
        // Chiến lược: Tách thành nhiều queries riêng để tránh Cartesian product
        long batchLoadStartTime = System.currentTimeMillis();
        List<Long> jobPostIds = page.getContent().stream().map(JobPost::getId).toList();
        if (!jobPostIds.isEmpty()) {
            // Load basic relationships (ManyToOne)
            Map<Long, JobPost> jobPostMap =
                    page.getContent().stream().collect(Collectors.toMap(JobPost::getId, jp -> jp));

            long basicRelTime = System.currentTimeMillis();
            // Batch load và merge vào map
            jobPostRepository.findByIdsWithBasicRelations(jobPostIds).forEach(jp -> {
                JobPost existing = jobPostMap.get(jp.getId());
                if (existing != null) {
                    existing.setArea(jp.getArea());
                    existing.setPostedBy(jp.getPostedBy());
                    existing.setGoal(jp.getGoal());
                    existing.setStudentLevel(jp.getStudentLevel());
                }
            });
            log.info(
                    "[PERF] getOpenChoreographerJobPosts - Basic relations load: {}ms",
                    System.currentTimeMillis() - basicRelTime);

            // Batch load collections (ManyToMany, OneToMany) - tách riêng để tránh Cartesian product
            long danceTypesTime = System.currentTimeMillis();
            jobPostRepository.findByIdsWithDanceTypes(jobPostIds).forEach(jp -> {
                JobPost existing = jobPostMap.get(jp.getId());
                if (existing != null && jp.getDanceTypes() != null) {
                    existing.setDanceTypes(jp.getDanceTypes());
                }
            });
            log.info(
                    "[PERF] getOpenChoreographerJobPosts - DanceTypes load: {}ms",
                    System.currentTimeMillis() - danceTypesTime);

            long applicationsTime = System.currentTimeMillis();
            jobPostRepository.findByIdsWithApplications(jobPostIds).forEach(jp -> {
                JobPost existing = jobPostMap.get(jp.getId());
                if (existing != null && jp.getApplications() != null) {
                    existing.setApplications(jp.getApplications());
                }
            });
            log.info(
                    "[PERF] getOpenChoreographerJobPosts - Applications load: {}ms",
                    System.currentTimeMillis() - applicationsTime);

            long trainingSessionsTime = System.currentTimeMillis();
            jobPostRepository.findByIdsWithTrainingSessions(jobPostIds).forEach(jp -> {
                JobPost existing = jobPostMap.get(jp.getId());
                if (existing != null && jp.getTrainingSessions() != null) {
                    existing.setTrainingSessions(jp.getTrainingSessions());
                }
            });
            log.info(
                    "[PERF] getOpenChoreographerJobPosts - TrainingSessions load: {}ms",
                    System.currentTimeMillis() - trainingSessionsTime);

            long songLinksTime = System.currentTimeMillis();
            jobPostRepository.findByIdsWithDesiredSongLinks(jobPostIds).forEach(jp -> {
                JobPost existing = jobPostMap.get(jp.getId());
                if (existing != null && jp.getDesiredSongLinks() != null) {
                    existing.setDesiredSongLinks(jp.getDesiredSongLinks());
                }
            });
            log.info(
                    "[PERF] getOpenChoreographerJobPosts - DesiredSongLinks load: {}ms",
                    System.currentTimeMillis() - songLinksTime);
        }
        log.info(
                "[PERF] getOpenChoreographerJobPosts - Total batch load time: {}ms",
                System.currentTimeMillis() - batchLoadStartTime);

        long bookingsStartTime = System.currentTimeMillis();
        List<Booking> userBookings =
                isAuthenticated && currentUser != null ? getUserActiveBookings(currentUser) : Collections.emptyList();
        log.info(
                "[PERF] getOpenChoreographerJobPosts - Get user bookings time: {}ms, count: {}",
                System.currentTimeMillis() - bookingsStartTime,
                userBookings.size());

        // ✅ BATCH LOAD: Lấy tất cả applications của user cho các job posts này một lần
        // Thay vì gọi hasAlreadyApplied() N lần (N+1 query), chỉ gọi 1 query duy nhất
        long appliedCheckStartTime = System.currentTimeMillis();
        Set<Long> appliedJobPostIds = Collections.emptySet();
        if (isAuthenticated && currentUser != null && !jobPostIds.isEmpty()) {
            appliedJobPostIds =
                    jobApplicationRepository
                            .findByJobPostIdInAndProviderUserId(jobPostIds, currentUser.getId())
                            .stream()
                            .map(app -> app.getJobPost().getId())
                            .collect(Collectors.toSet());
        }
        log.info(
                "[PERF] getOpenChoreographerJobPosts - Check applied job posts time: {}ms",
                System.currentTimeMillis() - appliedCheckStartTime);

        long mappingStartTime = System.currentTimeMillis();
        long conflictCheckTotalTime = 0;
        List<ChoreographerJobPostResponse> items = new ArrayList<>();
        for (JobPost jobPost : page.getContent()) {
            Boolean canApply = null; // null nếu chưa đăng nhập
            String conflictReason = null;
            // ✅ Sử dụng Set lookup O(1) thay vì query DB riêng lẻ
            boolean alreadyApplied = appliedJobPostIds.contains(jobPost.getId());

            if (isAuthenticated && currentUser != null) {
                // Chỉ check khi đã đăng nhập
                long conflictStartTime = System.currentTimeMillis();
                ScheduleConflictResult conflictResult = checkScheduleConflict(jobPost, currentUser, userBookings);
                conflictCheckTotalTime += (System.currentTimeMillis() - conflictStartTime);
                canApply = !conflictResult.hasConflict && !alreadyApplied;
                conflictReason = conflictResult.reason;
            }

            ChoreographerJobPostResponse response = JobPostMapper.toChoreographerResponseWithApplyInfo(
                    jobPost, canApply, conflictReason, alreadyApplied);
            if (response != null) {
                items.add(response);
            }
        }
        log.info(
                "[PERF] getOpenChoreographerJobPosts - Conflict check total time: {}ms (avg: {}ms per item)",
                conflictCheckTotalTime,
                page.getContent().isEmpty()
                        ? 0
                        : conflictCheckTotalTime / page.getContent().size());
        log.info(
                "[PERF] getOpenChoreographerJobPosts - Mapping time: {}ms",
                System.currentTimeMillis() - mappingStartTime);

        long totalTime = System.currentTimeMillis() - totalStartTime;
        log.info("[PERF] getOpenChoreographerJobPosts - TOTAL TIME: {}ms ({}s)", totalTime, totalTime / 1000.0);

        return ChoreographerJobPostPageResponse.builder()
                .pageNo(pageable.getPageNumber() + 1)
                .pageSize(pageable.getPageSize())
                .totalPage(page.getTotalPages())
                .totalElements((int) page.getTotalElements())
                .items(items)
                .build();
    }

    @Override
    @Transactional(readOnly = true)
    public DancerJobPostResponse getDancerJobPostForProvider(Long jobPostId) {
        // Lấy current user (có thể null nếu chưa đăng nhập - API này là public)
        User currentUser = null;
        boolean isAuthenticated = false;
        try {
            currentUser = authService.getCurrentUser();
            isAuthenticated = true;
        } catch (Exception e) {
            // User chưa đăng nhập, currentUser = null
            log.debug("User chưa đăng nhập, sẽ hiển thị job post mà không check canApply/alreadyApplied");
        }

        JobPost jobPost = getJobPostOrThrow(jobPostId);

        if (jobPost.getProviderType() != JobProviderType.DANCER) {
            throw new ApplicationException(ErrorConstant.PROVIDER_TYPE_MISMATCH);
        }

        // ✅ BATCH LOAD: Eager load tất cả relationships bằng batch queries
        List<Long> jobPostIds = List.of(jobPost.getId());
        List<JobPost> loaded = jobPostRepository.findByIdsWithBasicRelations(jobPostIds);
        if (!loaded.isEmpty()) {
            JobPost loadedPost = loaded.get(0);
            jobPost.setArea(loadedPost.getArea());
            jobPost.setPostedBy(loadedPost.getPostedBy());
            jobPost.setGoal(loadedPost.getGoal());
        }

        // Load collections
        jobPostRepository.findByIdsWithDanceTypes(jobPostIds).forEach(jp -> {
            if (jp.getDanceTypes() != null) {
                jobPost.setDanceTypes(jp.getDanceTypes());
            }
        });

        jobPostRepository.findByIdsWithApplications(jobPostIds).forEach(jp -> {
            if (jp.getApplications() != null) {
                jobPost.setApplications(jp.getApplications());
            }
        });

        jobPostRepository.findByIdsWithDesiredSongLinks(jobPostIds).forEach(jp -> {
            if (jp.getDesiredSongLinks() != null) {
                jobPost.setDesiredSongLinks(jp.getDesiredSongLinks());
            }
        });

        jobPostRepository.findByIdsWithActItems(jobPostIds).forEach(jp -> {
            if (jp.getActItems() != null) {
                jobPost.setActItems(jp.getActItems());
            }
        });

        Boolean canApply = null; // null nếu chưa đăng nhập
        String conflictReason = null;
        boolean alreadyApplied = false;

        if (isAuthenticated && currentUser != null) {
            // Chỉ check khi đã đăng nhập
            alreadyApplied = hasAlreadyApplied(jobPost, currentUser);
            ScheduleConflictResult conflictResult = checkScheduleConflict(jobPost, currentUser);
            canApply = !conflictResult.hasConflict && !alreadyApplied;
            conflictReason = conflictResult.reason;
        }

        return JobPostMapper.toDancerResponseWithApplyInfo(jobPost, canApply, conflictReason, alreadyApplied);
    }

    @Override
    @Transactional(readOnly = true)
    public ChoreographerJobPostResponse getChoreographerJobPostForProvider(Long jobPostId) {
        // Lấy current user (có thể null nếu chưa đăng nhập - API này là public)
        User currentUser = null;
        boolean isAuthenticated = false;
        try {
            currentUser = authService.getCurrentUser();
            isAuthenticated = true;
        } catch (Exception e) {
            // User chưa đăng nhập, currentUser = null
            log.debug("User chưa đăng nhập, sẽ hiển thị job post mà không check canApply/alreadyApplied");
        }

        JobPost jobPost = getJobPostOrThrow(jobPostId);

        if (jobPost.getProviderType() != JobProviderType.CHOREOGRAPHER) {
            throw new ApplicationException(ErrorConstant.PROVIDER_TYPE_MISMATCH);
        }

        // ✅ BATCH LOAD: Eager load tất cả relationships bằng batch queries
        List<Long> jobPostIds = List.of(jobPost.getId());
        List<JobPost> loaded = jobPostRepository.findByIdsWithBasicRelations(jobPostIds);
        if (!loaded.isEmpty()) {
            JobPost loadedPost = loaded.get(0);
            jobPost.setArea(loadedPost.getArea());
            jobPost.setPostedBy(loadedPost.getPostedBy());
            jobPost.setGoal(loadedPost.getGoal());
            jobPost.setStudentLevel(loadedPost.getStudentLevel());
        }

        // Load collections
        jobPostRepository.findByIdsWithDanceTypes(jobPostIds).forEach(jp -> {
            if (jp.getDanceTypes() != null) {
                jobPost.setDanceTypes(jp.getDanceTypes());
            }
        });

        jobPostRepository.findByIdsWithApplications(jobPostIds).forEach(jp -> {
            if (jp.getApplications() != null) {
                jobPost.setApplications(jp.getApplications());
            }
        });

        jobPostRepository.findByIdsWithTrainingSessions(jobPostIds).forEach(jp -> {
            if (jp.getTrainingSessions() != null) {
                jobPost.setTrainingSessions(jp.getTrainingSessions());
            }
        });

        jobPostRepository.findByIdsWithDesiredSongLinks(jobPostIds).forEach(jp -> {
            if (jp.getDesiredSongLinks() != null) {
                jobPost.setDesiredSongLinks(jp.getDesiredSongLinks());
            }
        });

        Boolean canApply = null; // null nếu chưa đăng nhập
        String conflictReason = null;
        boolean alreadyApplied = false;

        if (isAuthenticated && currentUser != null) {
            // Chỉ check khi đã đăng nhập
            alreadyApplied = hasAlreadyApplied(jobPost, currentUser);
            ScheduleConflictResult conflictResult = checkScheduleConflict(jobPost, currentUser);
            canApply = !conflictResult.hasConflict && !alreadyApplied;
            conflictReason = conflictResult.reason;
        }

        return JobPostMapper.toChoreographerResponseWithApplyInfo(jobPost, canApply, conflictReason, alreadyApplied);
    }
}
