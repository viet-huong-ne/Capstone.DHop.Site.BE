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
import capstone.dhop.site.model.enums.StatusEnum;
import capstone.dhop.site.repository.*;
import capstone.dhop.site.service.interfaces.AuthService;
import capstone.dhop.site.service.interfaces.UserUnavailableService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.ZoneId;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j(topic = "User Unavailable Service")
@Transactional(rollbackFor = ApplicationException.class)
public class UserUnavailableServiceImpl implements UserUnavailableService {

    private final UserUnavailablePeriodRepository periodRepository;
    private final UserRepository userRepository;
    private final BookingRepository bookingRepository;
    private final TrainingSessionRepository trainingSessionRepository;
    private final AuthService authService;

    @Override
    @Transactional
    public UnavailablePeriodResponse deactivateLongTerm(LongTermDeactivationRequest request) {
        User user = authService.getCurrentUser();

        // Validate: Không có period LONG_TERM ACTIVE nào
        if (periodRepository.existsByUserIdAndTypeAndStatus(
                user.getId(),
                UnavailableType.LONG_TERM,
                UnavailableStatus.ACTIVE)) {
            throw new ApplicationException(ErrorConstant.ALREADY_DEACTIVATED);
        }

        // Validate: startDate phải trong tương lai hoặc hôm nay
        LocalDate today = LocalDate.now();
        if (request.getStartDate().isBefore(today)) {
            throw new ApplicationException(ErrorConstant.INVALID_DATE);
        }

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

        // Set user.active = false nếu startDate là hôm nay
        if (request.getStartDate().equals(today)) {
            user.setActive(false);
            userRepository.save(user);
        }

        return convertToResponse(period);
    }

    @Override
    @Transactional
    public UnavailablePeriodResponse deactivateShortTerm(ShortTermDeactivationRequest request) {
        User user = authService.getCurrentUser();

        // Validate: Tất cả dates phải trong tương lai
        LocalDate today = LocalDate.now();
        for (LocalDate date : request.getUnavailableDates()) {
            if (!date.isAfter(today)) {
                throw new ApplicationException(ErrorConstant.INVALID_DATE);
            }
        }

        // Validate: Không có booking/session trùng với các ngày này
        validateNoConflictingBookings(user.getId(), request.getUnavailableDates());

        // Tạo period cho mỗi ngày (hoặc 1 period với startDate và endDate)
        LocalDate startDate = request.getUnavailableDates().stream()
                .min(LocalDate::compareTo)
                .orElseThrow();
        LocalDate endDate = request.getUnavailableDates().stream()
                .max(LocalDate::compareTo)
                .orElseThrow();

        // Kiểm tra xem có period nào overlap không
        if (periodRepository.existsOverlappingPeriod(
                user.getId(),
                startDate,
                endDate,
                UnavailableStatus.ACTIVE)) {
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
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ApplicationException(ErrorConstant.USER_NOT_FOUND));

        ZoneId zoneId = ZoneId.systemDefault();

        // Kiểm tra cho Choreographer
        if (user.getChoreography() != null) {
            for (LocalDate date : dates) {
                // Kiểm tra TrainingSessions
                List<TrainingSession> sessions = trainingSessionRepository
                        .getAllByChoreographerId(user.getChoreography().getId())
                        .stream()
                        .filter(s -> {
                            if (s.getScheduledTime() == null) return false;
                            LocalDate sessionDate = s.getScheduledTime().toLocalDate();
                            return sessionDate.equals(date) &&
                                    !StatusEnum.SESSION_CANCELLED.getName()
                                            .equals(s.getStatus().getStatusName());
                        })
                        .toList();

                if (!sessions.isEmpty()) {
                    throw new ApplicationException(ErrorConstant.CONFLICTING_SESSIONS);
                }
            }
        }

        // Kiểm tra cho Dancer
        if (user.getDancer() != null) {
            for (LocalDate date : dates) {
                // Kiểm tra Bookings
                List<Booking> bookings = bookingRepository.findByDancerUserId(userId)
                        .stream()
                        .filter(b -> {
                            if (b.getBookingDate() == null) return false;
                            LocalDate bookingDate = b.getBookingDate()
                                    .atZone(zoneId)
                                    .toLocalDate();

                            // Kiểm tra bookingDate hoặc startTime/endTime overlap với date
                            boolean dateMatches = bookingDate.equals(date);
                            boolean timeOverlaps = false;

                            if (b.getStartTime() != null && b.getEndTime() != null) {
                                LocalDate startDate = b.getStartTime()
                                        .atZone(zoneId)
                                        .toLocalDate();
                                LocalDate endDate = b.getEndTime()
                                        .atZone(zoneId)
                                        .toLocalDate();
                                timeOverlaps = !date.isBefore(startDate) && !date.isAfter(endDate);
                            }

                            return (dateMatches || timeOverlaps) &&
                                    !StatusEnum.BOOKING_CANCELLED.getName()
                                            .equals(b.getStatus().getStatusName());
                        })
                        .toList();

                if (!bookings.isEmpty()) {
                    throw new ApplicationException(ErrorConstant.CONFLICTING_BOOKINGS);
                }
            }
        }
    }

    @Override
    @Transactional
    public UnavailablePeriodResponse reactivateAccount(ReactivateAccountRequest request) {
        User user = authService.getCurrentUser();

        UserUnavailablePeriod period = periodRepository.findById(request.getPeriodId())
                .orElseThrow(() -> new ApplicationException(ErrorConstant.UNAVAILABLE_PERIOD_NOT_FOUND));

        // Validate: Phải là period của user hiện tại
        if (!period.getUser().getId().equals(user.getId())) {
            throw new ApplicationException(ErrorConstant.ACCESS_DENIED_);
        }

        // Validate: Phải là LONG_TERM và đã qua 14 ngày
        if (period.getType() == UnavailableType.LONG_TERM) {
            if (period.getReactivationAvailableDate() == null) {
                throw new ApplicationException(ErrorConstant.CANNOT_REACTIVATE_YET);
            }

            if (LocalDate.now().isBefore(period.getReactivationAvailableDate())) {
                throw new ApplicationException(ErrorConstant.CANNOT_REACTIVATE_YET);
            }
        }

        // Validate: Status phải là ACTIVE
        if (period.getStatus() != UnavailableStatus.ACTIVE) {
            throw new ApplicationException(ErrorConstant.INVALID_STATUS);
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

        UserUnavailablePeriod period = periodRepository.findById(periodId)
                .orElseThrow(() -> new ApplicationException(ErrorConstant.UNAVAILABLE_PERIOD_NOT_FOUND));

        // Validate: Phải là period của user hiện tại
        if (!period.getUser().getId().equals(user.getId())) {
            throw new ApplicationException(ErrorConstant.ACCESS_DENIED_);
        }

        // Validate: Status phải là ACTIVE
        if (period.getStatus() != UnavailableStatus.ACTIVE) {
            throw new ApplicationException(ErrorConstant.INVALID_STATUS);
        }

        // Cập nhật status
        period.setStatus(UnavailableStatus.CANCELLED);
        period = periodRepository.save(period);

        // Nếu là LONG_TERM và đang active, set user.active = true
        if (period.getType() == UnavailableType.LONG_TERM && period.getStartDate().equals(LocalDate.now())) {
            user.setActive(true);
            userRepository.save(user);
        }

        return convertToResponse(period);
    }

    @Override
    @Transactional(readOnly = true)
    public List<UnavailablePeriodResponse> getMyUnavailablePeriods() {
        User user = authService.getCurrentUser();
        List<UserUnavailablePeriod> periods = periodRepository.findByUserIdOrderByStartDateDesc(user.getId());
        return periods.stream()
                .map(this::convertToResponse)
                .collect(Collectors.toList());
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

    private UnavailablePeriodResponse convertToResponse(UserUnavailablePeriod period) {
        boolean canReactivate = false;
        String message = "";

        if (period.getType() == UnavailableType.LONG_TERM) {
            if (period.getReactivationAvailableDate() != null) {
                canReactivate = LocalDate.now().isAfter(period.getReactivationAvailableDate()) ||
                        LocalDate.now().equals(period.getReactivationAvailableDate());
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
}

