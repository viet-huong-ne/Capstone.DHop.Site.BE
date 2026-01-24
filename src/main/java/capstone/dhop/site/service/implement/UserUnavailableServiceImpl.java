package capstone.dhop.site.service.implement;

import capstone.dhop.site.dto.request.user.LongTermDeactivationRequest;
import capstone.dhop.site.dto.request.user.ReactivateAccountRequest;
import capstone.dhop.site.dto.request.user.ShortTermDeactivationRequest;
import capstone.dhop.site.dto.response.user.UnavailablePeriodResponse;
import capstone.dhop.site.exception.ApplicationException;
import capstone.dhop.site.exception.ErrorConstant;
import capstone.dhop.site.model.*;
import capstone.dhop.site.model.UserUnavailablePeriod.UnavailableStatus;
import capstone.dhop.site.model.UserUnavailablePeriod.UnavailableType;
import capstone.dhop.site.model.enums.JobApplicationStatus;
import capstone.dhop.site.model.enums.StatusEnum;
import capstone.dhop.site.repository.*;
import capstone.dhop.site.service.interfaces.AuthService;
import capstone.dhop.site.service.interfaces.UserUnavailableService;
import capstone.dhop.site.util.DateTimeUtils;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Slf4j(topic = "User Unavailable Service")
@Transactional(rollbackFor = ApplicationException.class)
public class UserUnavailableServiceImpl implements UserUnavailableService {

    private final UserUnavailablePeriodRepository periodRepository;
    private final UserRepository userRepository;
    private final BookingRepository bookingRepository;
    private final TrainingSessionRepository trainingSessionRepository;
    private final JobApplicationRepository jobApplicationRepository;
    private final AuthService authService;

    @Override
    @Transactional
    public UnavailablePeriodResponse deactivateLongTerm(LongTermDeactivationRequest request) {
        User user = authService.getCurrentUser();

        // Validate: Không có period LONG_TERM ACTIVE nào
        if (periodRepository.existsByUserIdAndTypeAndStatus(
                user.getId(), UnavailableType.LONG_TERM, UnavailableStatus.ACTIVE)) {
            throw new ApplicationException(ErrorConstant.UNAVAILABLE_LONG_TERM_ALREADY_EXISTS);
        }

        // Validate: startDate phải trong tương lai hoặc hôm nay
        LocalDate today = LocalDate.now();
        if (request.getStartDate().isBefore(today)) {
            throw new ApplicationException(ErrorConstant.UNAVAILABLE_START_DATE_IN_PAST);
        }

        // ✅ FIX: Validate conflict với bookings/sessions/applications trong 6 tháng tới
        // LONG_TERM có thể kéo dài, nên cần check xa hơn để tránh conflict
        LocalDate endDateCheck = request.getStartDate().plusMonths(6);
        validateNoConflictingBookingsInRange(user.getId(), request.getStartDate(), endDateCheck);

        // Tính reactivationAvailableDate (14 ngày sau startDate)
        LocalDate reactivationDate = request.getStartDate().plusDays(14);

        // Tạo period
        UserUnavailablePeriod period = UserUnavailablePeriod.builder()
                .user(user)
                .type(UnavailableType.LONG_TERM)
                .startDate(request.getStartDate())
                .endDate(null) // Vô thời hạn
                .reason(request.getReason())
                .status(UnavailableStatus.ACTIVE)
                .reactivationAvailableDate(reactivationDate)
                .build();

        period = periodRepository.save(period);

        // ✅ FIX: Set user.active = false ngay nếu startDate trong vòng 1 ngày
        // (Tránh nhận booking mới trong thời gian chờ cronjob chạy lúc 00:00)
        if (!request.getStartDate().isAfter(today.plusDays(1))) {
            user.setActive(false);
            userRepository.save(user);
            log.info(
                    "Set user {} inactive immediately for LONG_TERM (startDate: {}, today: {})",
                    user.getId(),
                    request.getStartDate(),
                    today);
        }

        return convertToResponse(period);
    }

    @Override
    @Transactional
    public UnavailablePeriodResponse deactivateShortTerm(ShortTermDeactivationRequest request) {
        User user = authService.getCurrentUser();

        // ✅ FIX: Validate dates không được trong quá khứ (CHO PHÉP today - provider có thể ốm đột ngột)
        LocalDate today = LocalDate.now();
        for (LocalDate date : request.getUnavailableDates()) {
            if (date.isBefore(today)) {
                throw new ApplicationException(ErrorConstant.UNAVAILABLE_DATE_IN_PAST);
            }
        }

        // Validate: Không có booking/session trùng với các ngày này
        validateNoConflictingBookings(user.getId(), request.getUnavailableDates());

        // Tạo period cho mỗi ngày (hoặc 1 period với startDate và endDate)
        LocalDate startDate =
                request.getUnavailableDates().stream().min(LocalDate::compareTo).orElseThrow();
        LocalDate endDate =
                request.getUnavailableDates().stream().max(LocalDate::compareTo).orElseThrow();

        // Kiểm tra xem có period nào overlap không
        if (periodRepository.existsOverlappingPeriod(user.getId(), startDate, endDate, UnavailableStatus.ACTIVE)) {
            throw new ApplicationException(ErrorConstant.OVERLAPPING_UNAVAILABLE_PERIOD);
        }

        UserUnavailablePeriod period = UserUnavailablePeriod.builder()
                .user(user)
                .type(UnavailableType.SHORT_TERM)
                .startDate(startDate)
                .endDate(endDate)
                .reason(request.getReason())
                .status(UnavailableStatus.ACTIVE)
                .reactivationAvailableDate(null) // Không áp dụng cho SHORT_TERM
                .build();

        period = periodRepository.save(period);

        return convertToResponse(period);
    }

    @Override
    @Transactional(readOnly = true)
    public void validateNoConflictingBookings(Long userId, List<LocalDate> dates) {
        User user = userRepository
                .findById(userId)
                .orElseThrow(() -> new ApplicationException(ErrorConstant.USER_NOT_FOUND));

        List<String> conflicts = new ArrayList<>();

        // ===== 1. Check Job Applications (APPLIED) =====
        for (LocalDate date : dates) {
            List<JobApplication> applications = jobApplicationRepository.findByProviderUser(user).stream()
                    .filter(app -> app.getStatus() == JobApplicationStatus.APPLIED)
                    .filter(app -> {
                        JobPost jobPost = app.getJobPost();
                        if (jobPost == null) return false;

                        // Check DANCER job post
                        if (jobPost.getEventDate() != null) {
                            return jobPost.getEventDate().equals(date);
                        }

                        // Check CHOREOGRAPHER job post
                        if (jobPost.getTrainingSessions() != null) {
                            return jobPost.getTrainingSessions().stream().anyMatch(session -> {
                                if (session.getScheduledTime() == null) return false;
                                LocalDate sessionDate =
                                        session.getScheduledTime().toLocalDate();
                                return sessionDate.equals(date);
                            });
                        }

                        return false;
                    })
                    .toList();

            if (!applications.isEmpty()) {
                conflicts.add("ngày " + date + ": " + applications.size() + " đơn ứng tuyển chờ duyệt");
            }
        }

        // ===== 2. Kiểm tra cho Choreographer =====
        if (user.getChoreography() != null) {
            for (LocalDate date : dates) {
                // ✅ FIX: Kiểm tra TrainingSessions với validation mạnh hơn
                List<TrainingSession> sessions =
                        trainingSessionRepository
                                .getAllByChoreographerId(user.getChoreography().getId())
                                .stream()
                                .filter(s -> {
                                    if (s.getScheduledTime() == null) return false;
                                    LocalDate sessionDate = s.getScheduledTime().toLocalDate();

                                    // ✅ Check tất cả status active, không chỉ CANCELLED
                                    return sessionDate.equals(date) && isActiveSessionStatus(s.getStatus());
                                })
                                .toList();

                if (!sessions.isEmpty()) {
                    conflicts.add("ngày " + date + ": " + sessions.size() + " buổi tập đang active");
                }
            }
        }

        // ===== 3. Kiểm tra cho Dancer =====
        if (user.getDancer() != null) {
            for (LocalDate date : dates) {
                // ✅ FIX: Ưu tiên check performanceDate, fallback startTime
                List<Booking> bookings = bookingRepository.findByDancerUserId(userId).stream()
                        .filter(b -> {
                            LocalDate bookingPerformanceDate = null;

                            // Ưu tiên performanceDate (chính xác nhất)
                            if (b.getPerformanceDate() != null) {
                                bookingPerformanceDate = b.getPerformanceDate();
                            } else if (b.getStartTime() != null) {
                                // Fallback: dùng startTime
                                bookingPerformanceDate = b.getStartTime()
                                        .atZone(DateTimeUtils.VN_ZONE)
                                        .toLocalDate();
                            }

                            if (bookingPerformanceDate == null) return false;

                            // ✅ Check date match VÀ status active
                            return bookingPerformanceDate.equals(date) && isActiveBookingStatus(b.getStatus());
                        })
                        .toList();

                if (!bookings.isEmpty()) {
                    conflicts.add("ngày " + date + ": " + bookings.size() + " booking đang active");
                }
            }
        }

        // ===== Throw error nếu có conflict =====
        if (!conflicts.isEmpty()) {
            log.warn("SHORT_TERM validation failed - UserId: {}, Dates: {}, Conflicts: {}", userId, dates, conflicts);
            throw new ApplicationException(ErrorConstant.UNAVAILABLE_HAS_CONFLICTS);
        }
    }

    /**
     * ✅ Helper: Kiểm tra booking status có đang active không
     * Active = tất cả trừ CANCELLED và COMPLETE
     */
    private boolean isActiveBookingStatus(Status status) {
        if (status == null) return false;
        String statusName = status.getStatusName();

        return !StatusEnum.BOOKING_CANCELLED.getName().equals(statusName)
                && !StatusEnum.BOOKING_COMPLETE.getName().equals(statusName);
    }

    /**
     * ✅ Helper: Kiểm tra session status có đang active không
     * Active = tất cả trừ CANCELLED và SUCCESSFUL (hoàn thành)
     */
    private boolean isActiveSessionStatus(Status status) {
        if (status == null) return false;
        String statusName = status.getStatusName();

        return !StatusEnum.SESSION_CANCELLED.getName().equals(statusName)
                && !StatusEnum.SESSION_SUCCESSFUL.getName().equals(statusName);
    }

    private UnavailablePeriodResponse convertToResponse(UserUnavailablePeriod period) {
        boolean canReactivate = false;
        String message = "";

        if (period.getType() == UnavailableType.LONG_TERM) {
            if (period.getReactivationAvailableDate() != null) {
                canReactivate = LocalDate.now().isAfter(period.getReactivationAvailableDate())
                        || LocalDate.now().equals(period.getReactivationAvailableDate());
                if (!canReactivate) {
                    message = "Có thể kích hoạt lại sau ngày " + period.getReactivationAvailableDate();
                } else {
                    message = "Có thể kích hoạt lại ngay bây giờ";
                }
            }
        } else {
            // SHORT_TERM có thể hủy bất cứ lúc nào
            canReactivate = period.getStatus() == UnavailableStatus.ACTIVE;
            if (canReactivate) {
                message = "Có thể hủy bất cứ lúc nào";
            }
        }

        return UnavailablePeriodResponse.builder()
                .id(period.getId())
                .type(period.getType().name())
                .startDate(period.getStartDate())
                .endDate(period.getEndDate())
                .reason(period.getReason())
                .status(period.getStatus().name())
                .reactivationAvailableDate(period.getReactivationAvailableDate())
                .canReactivate(canReactivate)
                .message(message)
                .build();
    }

    @Override
    @Transactional
    public UnavailablePeriodResponse reactivateAccount(ReactivateAccountRequest request) {
        User user = authService.getCurrentUser();

        UserUnavailablePeriod period = periodRepository
                .findById(request.getPeriodId())
                .orElseThrow(() -> new ApplicationException(ErrorConstant.UNAVAILABLE_PERIOD_NOT_FOUND));

        // Validate: Phải là period của user hiện tại
        if (!period.getUser().getId().equals(user.getId())) {
            throw new ApplicationException(ErrorConstant.UNAVAILABLE_PERIOD_ACCESS_DENIED);
        }

        // Validate: Phải là LONG_TERM và đã qua 14 ngày
        if (period.getType() == UnavailableType.LONG_TERM) {
            if (period.getReactivationAvailableDate() == null) {
                throw new ApplicationException(ErrorConstant.UNAVAILABLE_REACTIVATION_TOO_EARLY);
            }

            if (LocalDate.now().isBefore(period.getReactivationAvailableDate())) {
                throw new ApplicationException(ErrorConstant.UNAVAILABLE_REACTIVATION_TOO_EARLY);
            }
        }

        // Validate: Status phải là ACTIVE
        if (period.getStatus() != UnavailableStatus.ACTIVE) {
            throw new ApplicationException(ErrorConstant.UNAVAILABLE_PERIOD_NOT_ACTIVE);
        }

        // Cập nhật status
        period.setStatus(UnavailableStatus.COMPLETED);
        period = periodRepository.save(period);

        // Set user.active = true
        user.setActive(true);
        userRepository.save(user);

        return convertToResponse(period);
    }

    @Override
    @Transactional
    public UnavailablePeriodResponse cancelUnavailablePeriod(Long periodId) {
        User user = authService.getCurrentUser();

        UserUnavailablePeriod period = periodRepository
                .findById(periodId)
                .orElseThrow(() -> new ApplicationException(ErrorConstant.UNAVAILABLE_PERIOD_NOT_FOUND));

        // Validate: Phải là period của user hiện tại
        if (!period.getUser().getId().equals(user.getId())) {
            throw new ApplicationException(ErrorConstant.UNAVAILABLE_PERIOD_ACCESS_DENIED);
        }

        // Validate: Status phải là ACTIVE
        if (period.getStatus() != UnavailableStatus.ACTIVE) {
            throw new ApplicationException(ErrorConstant.UNAVAILABLE_PERIOD_NOT_ACTIVE);
        }

        // Cập nhật status
        period.setStatus(UnavailableStatus.CANCELLED);
        period = periodRepository.save(period);

        // ✅ FIX: Kiểm tra nếu không còn period ACTIVE nào khác → set user.active = true
        // Logic tương tự cronjob để đảm bảo consistency
        boolean hasOtherActivePeriods =
                periodRepository.existsByUserIdAndStatus(user.getId(), UnavailableStatus.ACTIVE);

        if (!hasOtherActivePeriods) {
            user.setActive(true);
            userRepository.save(user);
            log.info(
                    "✅ Reactivated user {} after cancelling period {} (no other active periods)",
                    user.getId(),
                    periodId);
        } else {
            log.info(
                    "⏳ User {} still has other active periods, keeping inactive after cancelling period {}",
                    user.getId(),
                    periodId);
        }

        return convertToResponse(period);
    }

    @Override
    @Transactional(readOnly = true)
    public List<UnavailablePeriodResponse> getMyUnavailablePeriods() {
        User user = authService.getCurrentUser();
        List<UserUnavailablePeriod> periods = periodRepository.findByUserIdOrderByStartDateDesc(user.getId());
        return periods.stream().map(this::convertToResponse).collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public UnavailablePeriodResponse getPeriodById(Long periodId) {
        UserUnavailablePeriod period = periodRepository
                .findById(periodId)
                .orElseThrow(() -> new ApplicationException(ErrorConstant.UNAVAILABLE_PERIOD_NOT_FOUND));

        // Không cần check owner - endpoint này có thể public để customer xem
        // Nếu muốn check owner, uncomment dòng dưới:
        // User currentUser = authService.getCurrentUser();
        // if (!period.getUser().getId().equals(currentUser.getId())) {
        //     throw new ApplicationException(ErrorConstant.ACCESS_DENIED_);
        // }

        return convertToResponse(period);
    }

    @Override
    @Transactional(readOnly = true)
    public boolean isUserUnavailable(Long userId, LocalDate date) {
        return periodRepository.existsActivePeriodForDate(userId, date);
    }

    @Override
    @Transactional(readOnly = true)
    public boolean isUserUnavailable(Long userId, LocalDate startDate, LocalDate endDate) {
        return periodRepository.existsActivePeriodForDateRange(userId, startDate, endDate);
    }

    /**
     * ✅ FIX: Validation mạnh hơn cho LONG_TERM - check conflict trong khoảng thời gian
     * Kiểm tra bookings, sessions, và job applications trong date range
     */
    @Transactional(readOnly = true)
    public void validateNoConflictingBookingsInRange(Long userId, LocalDate startDate, LocalDate endDate) {
        User user = userRepository
                .findById(userId)
                .orElseThrow(() -> new ApplicationException(ErrorConstant.USER_NOT_FOUND));

        List<String> conflicts = new ArrayList<>();

        // ===== 1. Check Job Applications (APPLIED) =====
        List<JobApplication> applications = jobApplicationRepository.findByProviderUser(user).stream()
                .filter(app -> app.getStatus() == JobApplicationStatus.APPLIED)
                .filter(app -> {
                    JobPost jobPost = app.getJobPost();
                    if (jobPost == null) return false;

                    // Check DANCER job post
                    if (jobPost.getEventDate() != null) {
                        return !jobPost.getEventDate().isBefore(startDate)
                                && !jobPost.getEventDate().isAfter(endDate);
                    }

                    // Check CHOREOGRAPHER job post - có training sessions
                    if (jobPost.getTrainingSessions() != null) {
                        return jobPost.getTrainingSessions().stream().anyMatch(session -> {
                            if (session.getScheduledTime() == null) return false;
                            LocalDate sessionDate = session.getScheduledTime().toLocalDate();
                            return !sessionDate.isBefore(startDate) && !sessionDate.isAfter(endDate);
                        });
                    }

                    return false;
                })
                .toList();

        if (!applications.isEmpty()) {
            conflicts.add(applications.size() + " đơn ứng tuyển đang chờ xét duyệt");
        }

        // ===== 2. Check Choreographer Sessions =====
        if (user.getChoreography() != null) {
            List<TrainingSession> sessions =
                    trainingSessionRepository
                            .getAllByChoreographerId(user.getChoreography().getId())
                            .stream()
                            .filter(s -> {
                                if (s.getScheduledTime() == null) return false;
                                LocalDate sessionDate = s.getScheduledTime().toLocalDate();

                                // ✅ Check date trong range VÀ status active
                                return !sessionDate.isBefore(startDate)
                                        && !sessionDate.isAfter(endDate)
                                        && isActiveSessionStatus(s.getStatus());
                            })
                            .toList();

            if (!sessions.isEmpty()) {
                conflicts.add(sessions.size() + " buổi tập đang hoạt động");
            }
        }

        // ===== 3. Check Dancer Bookings =====
        if (user.getDancer() != null) {
            List<Booking> bookings = bookingRepository.findByDancerUserId(userId).stream()
                    .filter(b -> {
                        // ✅ FIX: Ưu tiên check performanceDate (chính xác nhất)
                        LocalDate bookingPerformanceDate = null;

                        if (b.getPerformanceDate() != null) {
                            bookingPerformanceDate = b.getPerformanceDate();
                        } else if (b.getStartTime() != null) {
                            // Fallback: dùng startTime nếu không có performanceDate
                            bookingPerformanceDate = b.getStartTime()
                                    .atZone(DateTimeUtils.VN_ZONE)
                                    .toLocalDate();
                        }

                        if (bookingPerformanceDate == null) return false;

                        // ✅ Check date trong range VÀ status active
                        return !bookingPerformanceDate.isBefore(startDate)
                                && !bookingPerformanceDate.isAfter(endDate)
                                && isActiveBookingStatus(b.getStatus());
                    })
                    .toList();

            if (!bookings.isEmpty()) {
                conflicts.add(bookings.size() + " booking đang hoạt động");
            }
        }

        // ===== Throw error nếu có conflict =====
        if (!conflicts.isEmpty()) {
            log.warn(
                    "Validation failed for unavailable period - UserId: {}, StartDate: {}, EndDate: {}, Conflicts: {}",
                    userId,
                    startDate,
                    endDate,
                    conflicts);
            throw new ApplicationException(ErrorConstant.UNAVAILABLE_HAS_CONFLICTS);
        }
    }
}
