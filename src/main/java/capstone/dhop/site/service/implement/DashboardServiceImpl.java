package capstone.dhop.site.service.implement;

import capstone.dhop.site.dto.response.choreographer.ChoreographyResponse;
import capstone.dhop.site.dto.response.dancer.DancerResponse;
import capstone.dhop.site.dto.response.dashboard.*;
import capstone.dhop.site.dto.response.statistics.UserStatisticResponse;
import capstone.dhop.site.dto.response.user.UserResponse;
import capstone.dhop.site.mapper.UserMapper;
import capstone.dhop.site.model.*;
import capstone.dhop.site.model.enums.RoleEnum;
import capstone.dhop.site.model.enums.StatusEnum;
import capstone.dhop.site.model.enums.WalletTransactionType;
import capstone.dhop.site.repository.*;
import capstone.dhop.site.service.interfaces.AuthService;
import capstone.dhop.site.service.interfaces.DashboardService;
import capstone.dhop.site.service.interfaces.PlatformWalletService;
import capstone.dhop.site.service.interfaces.StatusHelperService;
import capstone.dhop.site.util.DashboardHelper;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.*;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
@RequiredArgsConstructor
@Slf4j(topic = "Dashboard Service")
public class DashboardServiceImpl implements DashboardService {
    private final BookingRepository bookingRepository;
    private final UserRepository userRepository;
    private final AuthService authService;
    private final BookingFeedbackRepository bookingFeedbackRepository;
    private final TrainingSessionRepository trainingSessionRepository;
    private final WalletRepository walletRepository;
    private final DancerRepository dancerRepository;
    private final WalletTransactionRepository walletTransactionRepository;
    private final ChoreographyRepository choreographyRepository;
    private final PlatformWalletRepository platformWalletRepository;
    private final StatusHelperService statusHelperService;
    private final PlatformWalletService platformWalletService;

    private boolean inRange(LocalDateTime value, LocalDateTime start, LocalDateTime end) {
        if (value == null) return false;
        if (start != null && value.isBefore(start)) return false;
        if (end != null && value.isAfter(end)) return false;
        return true;
    }

    @Override
    @Transactional(readOnly = true)
    public ChoreographerDashboardResponse dashboardSummary(
            LocalDate start, LocalDate end, String bookingStatus, String sessionStatus, String teachingHours) {

        User user = authService.getCurrentUser();
        if (user.getChoreography() == null) {
            throw new capstone.dhop.site.exception.ApplicationException(
                    capstone.dhop.site.exception.ErrorConstant.CHOREOGRAPHER_NOT_FOUND);
        }

        Long choreographyId = user.getChoreography().getId();
        Wallet wallet = user.getWallet();

        // Set default date range if not provided (current month)
        final LocalDate finalStart = start != null ? start : LocalDate.now().withDayOfMonth(1);
        final LocalDate finalEnd = end != null ? end : LocalDate.now();

        LocalDateTime from = finalStart.atStartOfDay();
        LocalDateTime to = finalEnd.atTime(23, 59, 59);
        ZoneId zoneId = ZoneId.systemDefault();

        // === 1. BOOKINGS ===
        List<Booking> allBookings = bookingRepository.findAllByChoreographyId(choreographyId);
        List<Booking> bookings = allBookings.stream()
                .filter(b -> {
                    if (b.getCreatedAt() == null) return false;
                    LocalDateTime createdAt = LocalDateTime.ofInstant(b.getCreatedAt(), zoneId);
                    return inRange(createdAt, from, to);
                })
                .filter(b -> {
                    if (bookingStatus == null) return true;
                    return b.getStatus() != null
                            && b.getStatus().getStatusName().equals(bookingStatus);
                })
                .toList();

        Long totalBookings = (long) bookings.size();

        // Booking breakdown by status
        Long pendingBookings = bookings.stream()
                .filter(b -> b.getStatus() != null
                        && StatusEnum.BOOKING_PENDING
                                .getName()
                                .equals(b.getStatus().getStatusName()))
                .count();
        Long activeBookings = bookings.stream()
                .filter(b -> b.getStatus() != null
                        && (StatusEnum.BOOKING_ACTIVATE
                                        .getName()
                                        .equals(b.getStatus().getStatusName())
                                || StatusEnum.BOOKING_IN_PROGRESS
                                        .getName()
                                        .equals(b.getStatus().getStatusName())))
                .count();
        Long completedBookings = bookings.stream()
                .filter(b -> b.getStatus() != null
                        && StatusEnum.BOOKING_COMPLETE
                                .getName()
                                .equals(b.getStatus().getStatusName()))
                .count();
        Long cancelledBookings = bookings.stream()
                .filter(b -> b.getStatus() != null
                        && StatusEnum.BOOKING_CANCELLED
                                .getName()
                                .equals(b.getStatus().getStatusName()))
                .count();
        Long rejectedBookings = bookings.stream()
                .filter(b -> b.getStatus() != null
                        && StatusEnum.BOOKING_CANCELLED
                                .getName()
                                .equals(b.getStatus().getStatusName()))
                .count();

        // === 2. CUSTOMERS ===
        Long totalCustomers = bookings.stream()
                .filter(b -> b.getCustomer() != null)
                .map(b -> b.getCustomer().getId())
                .distinct()
                .count();

        // Customer metrics
        long daysBetween = ChronoUnit.DAYS.between(finalStart, finalEnd);
        LocalDateTime prevFrom = from.minusDays(daysBetween + 1);
        LocalDateTime prevTo = from.minusSeconds(1);

        List<Booking> previousPeriodBookings = allBookings.stream()
                .filter(b -> {
                    if (b.getCreatedAt() == null) return false;
                    LocalDateTime createdAt = LocalDateTime.ofInstant(b.getCreatedAt(), zoneId);
                    return inRange(createdAt, prevFrom, prevTo);
                })
                .toList();

        Long previousCustomers = previousPeriodBookings.stream()
                .filter(b -> b.getCustomer() != null)
                .map(b -> b.getCustomer().getId())
                .distinct()
                .count();

        Long newCustomers = bookings.stream()
                .filter(b -> b.getCustomer() != null)
                .filter(b -> !previousPeriodBookings.stream()
                        .anyMatch(pb -> pb.getCustomer() != null
                                && pb.getCustomer()
                                        .getId()
                                        .equals(b.getCustomer().getId())))
                .map(b -> b.getCustomer().getId())
                .distinct()
                .count();

        Long returningCustomers = totalCustomers - newCustomers;
        Double retentionRate =
                previousCustomers > 0 ? (returningCustomers.doubleValue() / previousCustomers) * 100 : 0.0;

        // === 3. SESSIONS ===
        List<TrainingSession> allSessions = trainingSessionRepository.getAllByChoreographerId(choreographyId);
        List<TrainingSession> sessions = allSessions.stream()
                .filter(s -> s.getScheduledTime() != null && inRange(s.getScheduledTime(), from, to))
                .filter(s -> {
                    if (sessionStatus == null) return true;
                    return s.getStatus() != null
                            && s.getStatus().getStatusName().equals(sessionStatus);
                })
                .toList();

        Long totalSessions = (long) sessions.size();

        // Session metrics
        Long completedSessions = sessions.stream()
                .filter(s -> s.getStatus() != null
                        && StatusEnum.SESSION_SUCCESSFUL
                                .getName()
                                .equals(s.getStatus().getStatusName()))
                .count();
        Long cancelledSessions = sessions.stream()
                .filter(s -> s.getStatus() != null
                        && StatusEnum.SESSION_CANCELLED
                                .getName()
                                .equals(s.getStatus().getStatusName()))
                .count();
        Long noShowSessions = sessions.stream()
                .filter(s -> s.getStatus() != null
                        && StatusEnum.SESSION_ABSENT
                                .getName()
                                .equals(s.getStatus().getStatusName()))
                .count();

        Double averageDuration = sessions.stream()
                .filter(s -> s.getDurationMinutes() != null)
                .mapToDouble(s -> s.getDurationMinutes().doubleValue())
                .average()
                .orElse(0.0);

        Double completionRate = totalSessions > 0 ? (completedSessions.doubleValue() / totalSessions) * 100 : 0.0;

        // === 4. REVENUE ===
        BigDecimal totalRevenue = BigDecimal.ZERO;
        BigDecimal pendingRevenue = BigDecimal.ZERO;
        BigDecimal availableBalance = wallet != null ? wallet.getBalance() : BigDecimal.ZERO;

        if (wallet != null) {
            List<WalletTransaction> tx =
                    walletTransactionRepository
                            .findByWalletIdAndType(wallet.getId(), WalletTransactionType.PAYMENT)
                            .stream()
                            .filter(t -> {
                                if (t.getCreatedAt() == null) return false;
                                LocalDateTime time = LocalDateTime.ofInstant(t.getCreatedAt(), zoneId);
                                return inRange(time, from, to);
                            })
                            .filter(t -> t.getBooking() != null
                                    && t.getBooking().getStatus() != null
                                    && StatusEnum.BOOKING_COMPLETE
                                            .getName()
                                            .equals(t.getBooking().getStatus().getStatusName()))
                            .toList();

            totalRevenue = tx.stream().map(WalletTransaction::getAmount).reduce(BigDecimal.ZERO, BigDecimal::add);

            // Pending revenue (bookings completed but not yet paid)
            pendingRevenue = bookings.stream()
                    .filter(b -> b.getStatus() != null
                            && StatusEnum.BOOKING_COMPLETE
                                    .getName()
                                    .equals(b.getStatus().getStatusName()))
                    .filter(b -> b.getPrice() != null)
                    .map(Booking::getPrice)
                    .reduce(BigDecimal.ZERO, BigDecimal::add)
                    .subtract(totalRevenue);
            if (pendingRevenue.compareTo(BigDecimal.ZERO) < 0) {
                pendingRevenue = BigDecimal.ZERO;
            }
        }

        BigDecimal averagePerBooking = totalBookings > 0
                ? totalRevenue.divide(BigDecimal.valueOf(totalBookings), 2, RoundingMode.HALF_UP)
                : BigDecimal.ZERO;
        BigDecimal averagePerSession = totalSessions > 0
                ? totalRevenue.divide(BigDecimal.valueOf(totalSessions), 2, RoundingMode.HALF_UP)
                : BigDecimal.ZERO;

        // === 5. Teaching Hours ===
        Double teachHours = allSessions.stream()
                .filter(s -> s.getScheduledTime() != null && inRange(s.getScheduledTime(), from, to))
                .filter(s -> {
                    if (teachingHours == null) return true;
                    return s.getStatus() != null
                            && s.getStatus().getStatusName().equals(teachingHours);
                })
                .mapToDouble(s ->
                        s.getDurationMinutes() != null ? s.getDurationMinutes().doubleValue() / 60 : 0)
                .sum();

        // === 6. Performance Metrics ===
        List<BookingFeedback> feedbacks = bookingFeedbackRepository.findFeedbackOfChoreographer(user.getId()).stream()
                .filter(f -> {
                    if (f.getCreatedAt() == null) return false;
                    LocalDateTime createdAt = LocalDateTime.ofInstant(f.getCreatedAt(), zoneId);
                    return inRange(createdAt, from, to);
                })
                .toList();

        Double averageRating = feedbacks.stream()
                .filter(f -> f.getRating() != null)
                .mapToDouble(BookingFeedback::getRating)
                .average()
                .orElse(0.0);

        Long totalFeedbacks = (long) feedbacks.size();

        // Calculate acceptance rate (bookings accepted / total bookings)
        Long acceptedBookings = bookings.stream()
                .filter(b -> b.getStatus() != null
                        && !StatusEnum.BOOKING_PENDING
                                .getName()
                                .equals(b.getStatus().getStatusName())
                        && !StatusEnum.BOOKING_CANCELLED
                                .getName()
                                .equals(b.getStatus().getStatusName()))
                .count();
        Double acceptanceRate = totalBookings > 0 ? (acceptedBookings.doubleValue() / totalBookings) * 100 : 0.0;

        Double cancellationRate = totalBookings > 0 ? (cancelledBookings.doubleValue() / totalBookings) * 100 : 0.0;

        // === 7. Comparison with Previous Period ===
        Long previousBookings = (long) previousPeriodBookings.size();
        BigDecimal previousRevenue = BigDecimal.ZERO;
        if (wallet != null) {
            final LocalDateTime finalPrevFrom = prevFrom;
            final LocalDateTime finalPrevTo = prevTo;
            List<WalletTransaction> prevTx =
                    walletTransactionRepository
                            .findByWalletIdAndType(wallet.getId(), WalletTransactionType.PAYMENT)
                            .stream()
                            .filter(t -> {
                                if (t.getCreatedAt() == null) return false;
                                LocalDateTime time = LocalDateTime.ofInstant(t.getCreatedAt(), zoneId);
                                return inRange(time, finalPrevFrom, finalPrevTo);
                            })
                            .filter(t -> t.getBooking() != null
                                    && t.getBooking().getStatus() != null
                                    && StatusEnum.BOOKING_COMPLETE
                                            .getName()
                                            .equals(t.getBooking().getStatus().getStatusName()))
                            .toList();
            previousRevenue =
                    prevTx.stream().map(WalletTransaction::getAmount).reduce(BigDecimal.ZERO, BigDecimal::add);
        }

        Double bookingChangePercent = DashboardHelper.calculatePercentChange(totalBookings, previousBookings);
        Double revenueChangePercent = DashboardHelper.calculatePercentChange(totalRevenue, previousRevenue);
        Double customerChangePercent = DashboardHelper.calculatePercentChange(totalCustomers, previousCustomers);

        // Build response
        return ChoreographerDashboardResponse.builder()
                .totalBookings(totalBookings)
                .totalCustomers(totalCustomers)
                .totalSessions(totalSessions)
                .totalRevenue(totalRevenue)
                .totalTeachingHours(teachHours)
                .pendingBookings(pendingBookings)
                .activeBookings(activeBookings)
                .completedBookings(completedBookings)
                .cancelledBookings(cancelledBookings)
                .rejectedBookings(rejectedBookings)
                .comparison(ChoreographerDashboardResponse.ComparisonMetrics.builder()
                        .previousPeriod(ChoreographerDashboardResponse.ComparisonMetrics.PreviousPeriod.builder()
                                .startDate(finalStart.minusDays(ChronoUnit.DAYS.between(finalStart, finalEnd) + 1))
                                .endDate(finalStart.minusDays(1))
                                .totalBookings(previousBookings)
                                .totalRevenue(previousRevenue)
                                .totalCustomers(previousCustomers)
                                .build())
                        .changes(ChoreographerDashboardResponse.ComparisonMetrics.Changes.builder()
                                .bookingChange(
                                        ChoreographerDashboardResponse.ComparisonMetrics.Changes.ChangeMetric.builder()
                                                .value(totalBookings - previousBookings)
                                                .percent(bookingChangePercent)
                                                .trend(DashboardHelper.determineTrend(bookingChangePercent))
                                                .build())
                                .revenueChange(
                                        ChoreographerDashboardResponse.ComparisonMetrics.Changes.ChangeMetric.builder()
                                                .value(totalRevenue.subtract(previousRevenue))
                                                .percent(revenueChangePercent)
                                                .trend(DashboardHelper.determineTrend(revenueChangePercent))
                                                .build())
                                .customerChange(
                                        ChoreographerDashboardResponse.ComparisonMetrics.Changes.ChangeMetric.builder()
                                                .value(totalCustomers - previousCustomers)
                                                .percent(customerChangePercent)
                                                .trend(DashboardHelper.determineTrend(customerChangePercent))
                                                .build())
                                .build())
                        .build())
                .revenueMetrics(ChoreographerDashboardResponse.RevenueMetrics.builder()
                        .totalRevenue(totalRevenue)
                        .averagePerBooking(averagePerBooking)
                        .averagePerSession(averagePerSession)
                        .pendingRevenue(pendingRevenue)
                        .availableBalance(availableBalance)
                        .withdrawnAmount(BigDecimal.ZERO) // TODO: Calculate from withdrawal history
                        .build())
                .customerMetrics(ChoreographerDashboardResponse.CustomerMetrics.builder()
                        .newCustomers(newCustomers)
                        .returningCustomers(returningCustomers)
                        .retentionRate(retentionRate)
                        .build())
                .sessionMetrics(ChoreographerDashboardResponse.SessionMetrics.builder()
                        .completed(completedSessions)
                        .cancelled(cancelledSessions)
                        .noShow(noShowSessions)
                        .averageDuration(averageDuration / 60.0) // Convert to hours
                        .completionRate(completionRate)
                        .build())
                .performanceMetrics(ChoreographerDashboardResponse.PerformanceMetrics.builder()
                        .averageRating(averageRating)
                        .totalFeedbacks(totalFeedbacks)
                        .responseTime(0.0) // TODO: Calculate from booking acceptance time
                        .acceptanceRate(acceptanceRate)
                        .cancellationRate(cancellationRate)
                        .build())
                .period(ChoreographerDashboardResponse.PeriodInfo.builder()
                        .startDate(finalStart)
                        .endDate(finalEnd)
                        .label(
                                finalStart.equals(finalEnd)
                                        ? finalStart.format(java.time.format.DateTimeFormatter.ofPattern("dd/MM/yyyy"))
                                        : finalStart.format(java.time.format.DateTimeFormatter.ofPattern("dd/MM/yyyy"))
                                                + " - "
                                                + finalEnd.format(
                                                        java.time.format.DateTimeFormatter.ofPattern("dd/MM/yyyy")))
                        .build())
                .formatted(ChoreographerDashboardResponse.FormattedValues.builder()
                        .totalRevenue(DashboardHelper.formatVND(totalRevenue))
                        .averagePerBooking(DashboardHelper.formatVND(averagePerBooking))
                        .averagePerSession(DashboardHelper.formatVND(averagePerSession))
                        .totalTeachingHours(DashboardHelper.formatHours(teachHours))
                        .availableBalance(DashboardHelper.formatVND(availableBalance))
                        .build())
                .build();
    }

    @Override
    public Long totalTeachingHours(LocalDate start, LocalDate end, String status) {

        User user = authService.getCurrentUser();
        Long choreographyId = user.getChoreography().getId();

        LocalDateTime from = start != null ? start.atStartOfDay() : null;
        LocalDateTime to = end != null ? end.atTime(23, 59, 59) : null;

        return trainingSessionRepository.getAllByChoreographerId(choreographyId).stream()
                .filter(s -> inRange(s.getScheduledTime(), from, to))
                .filter(s -> status == null || s.getStatus().getStatusName().equals(status))
                .mapToLong(s -> s.getDurationMinutes() != null ? s.getDurationMinutes() / 60 : 0)
                .sum();
    }

    @Override
    @Transactional(readOnly = true)
    public DancerDashboardResponse dashboardSummaryDancer(
            LocalDate start, LocalDate end, String bookingStatus) {

        User user = authService.getCurrentUser();
        if (user.getDancer() == null) {
            throw new capstone.dhop.site.exception.ApplicationException(
                    capstone.dhop.site.exception.ErrorConstant.DANCER_NOT_FOUND);
        }
        
        Wallet wallet = user.getWallet();

        // Set default date range if not provided (current month)
        final LocalDate finalStart = start != null ? start : LocalDate.now().withDayOfMonth(1);
        final LocalDate finalEnd = end != null ? end : LocalDate.now();

        LocalDateTime from = finalStart.atStartOfDay();
        LocalDateTime to = finalEnd.atTime(23, 59, 59);
        ZoneId zoneId = ZoneId.systemDefault();

        // === 1. BOOKINGS ===
        List<Booking> allBookings = bookingRepository.findByDancerUserId(user.getId());
        List<Booking> bookings = allBookings.stream()
                .filter(b -> {
                    if (b.getCreatedAt() == null) return false;
                    LocalDateTime createdAt = LocalDateTime.ofInstant(b.getCreatedAt(), zoneId);
                    return inRange(createdAt, from, to);
                })
                .filter(b -> {
                    if (bookingStatus == null) return true;
                    return b.getStatus() != null && b.getStatus().getStatusName().equals(bookingStatus);
                })
                .toList();

        Long totalBookings = (long) bookings.size();

        // Booking breakdown by status
        Long pendingBookings = bookings.stream()
                .filter(b -> b.getStatus() != null && 
                        StatusEnum.BOOKING_PENDING.getName().equals(b.getStatus().getStatusName()))
                .count();
        Long activeBookings = bookings.stream()
                .filter(b -> b.getStatus() != null && 
                        (StatusEnum.BOOKING_ACTIVATE.getName().equals(b.getStatus().getStatusName()) ||
                         StatusEnum.BOOKING_IN_PROGRESS.getName().equals(b.getStatus().getStatusName())))
                .count();
        Long completedBookings = bookings.stream()
                .filter(b -> b.getStatus() != null && 
                        StatusEnum.BOOKING_COMPLETE.getName().equals(b.getStatus().getStatusName()))
                .count();
        Long cancelledBookings = bookings.stream()
                .filter(b -> b.getStatus() != null && 
                        StatusEnum.BOOKING_CANCELLED.getName().equals(b.getStatus().getStatusName()))
                .count();
        Long rejectedBookings = bookings.stream()
                .filter(b -> b.getStatus() != null && 
                        StatusEnum.BOOKING_CANCELLED.getName().equals(b.getStatus().getStatusName()))
                .count();

        // === 2. CUSTOMERS ===
        Long totalCustomers = bookings.stream()
                .filter(b -> b.getCustomer() != null)
                .map(b -> b.getCustomer().getId())
                .distinct()
                .count();
        
        // Customer metrics
        long daysBetween = ChronoUnit.DAYS.between(finalStart, finalEnd);
        LocalDateTime prevFrom = from.minusDays(daysBetween + 1);
        LocalDateTime prevTo = from.minusSeconds(1);
        
        List<Booking> previousPeriodBookings = allBookings.stream()
                .filter(b -> {
                    if (b.getCreatedAt() == null) return false;
                    LocalDateTime createdAt = LocalDateTime.ofInstant(b.getCreatedAt(), zoneId);
                    return inRange(createdAt, prevFrom, prevTo);
                })
                .toList();
        
        Long previousCustomers = previousPeriodBookings.stream()
                .filter(b -> b.getCustomer() != null)
                .map(b -> b.getCustomer().getId())
                .distinct()
                .count();
        
        Long newCustomers = bookings.stream()
                .filter(b -> b.getCustomer() != null)
                .filter(b -> !previousPeriodBookings.stream()
                        .anyMatch(pb -> pb.getCustomer() != null && 
                                pb.getCustomer().getId().equals(b.getCustomer().getId())))
                .map(b -> b.getCustomer().getId())
                .distinct()
                .count();
        
        Long returningCustomers = totalCustomers - newCustomers;
        Double retentionRate = previousCustomers > 0 ? 
                (returningCustomers.doubleValue() / previousCustomers) * 100 : 0.0;

        // === 3. REVENUE ===
        BigDecimal totalRevenue = BigDecimal.ZERO;
        BigDecimal pendingRevenue = BigDecimal.ZERO;
        BigDecimal availableBalance = wallet != null ? wallet.getBalance() : BigDecimal.ZERO;

        if (wallet != null) {
            List<WalletTransaction> tx =
                    walletTransactionRepository
                            .findByWalletIdAndType(wallet.getId(), WalletTransactionType.PAYMENT)
                            .stream()
                            .filter(t -> {
                                if (t.getCreatedAt() == null) return false;
                                LocalDateTime time = LocalDateTime.ofInstant(t.getCreatedAt(), zoneId);
                                return inRange(time, from, to);
                            })
                            .filter(t -> t.getBooking() != null && t.getBooking().getStatus() != null
                                    && StatusEnum.BOOKING_COMPLETE.getName()
                                            .equals(t.getBooking().getStatus().getStatusName()))
                            .toList();

            totalRevenue = tx.stream()
                    .map(WalletTransaction::getAmount)
                    .reduce(BigDecimal.ZERO, BigDecimal::add);
            
            // Pending revenue (bookings completed but not yet paid)
            pendingRevenue = bookings.stream()
                    .filter(b -> b.getStatus() != null && 
                            StatusEnum.BOOKING_COMPLETE.getName().equals(b.getStatus().getStatusName()))
                    .filter(b -> b.getPrice() != null)
                    .map(Booking::getPrice)
                    .reduce(BigDecimal.ZERO, BigDecimal::add)
                    .subtract(totalRevenue);
            if (pendingRevenue.compareTo(BigDecimal.ZERO) < 0) {
                pendingRevenue = BigDecimal.ZERO;
            }
        }
        
        BigDecimal averagePerBooking = totalBookings > 0 ? 
                totalRevenue.divide(BigDecimal.valueOf(totalBookings), 2, RoundingMode.HALF_UP) : 
                BigDecimal.ZERO;

        // === 4. PERFORMANCES ===
        Long totalPerformances = completedBookings; // Số booking đã hoàn thành = số buổi biểu diễn

        // === 5. Performance Metrics ===
        List<BookingFeedback> feedbacks = bookingFeedbackRepository.findFeedbackOfChoreographer(user.getId())
                .stream()
                .filter(f -> {
                    if (f.getCreatedAt() == null) return false;
                    LocalDateTime createdAt = LocalDateTime.ofInstant(f.getCreatedAt(), zoneId);
                    return inRange(createdAt, from, to);
                })
                .toList();
        
        Double averageRating = feedbacks.stream()
                .filter(f -> f.getRating() != null)
                .mapToDouble(BookingFeedback::getRating)
                .average()
                .orElse(0.0);
        
        Long totalFeedbacks = (long) feedbacks.size();
        
        // Calculate acceptance rate (bookings accepted / total bookings)
        Long acceptedBookings = bookings.stream()
                .filter(b -> b.getStatus() != null && 
                        !StatusEnum.BOOKING_PENDING.getName().equals(b.getStatus().getStatusName()) &&
                        !StatusEnum.BOOKING_CANCELLED.getName().equals(b.getStatus().getStatusName()))
                .count();
        Double acceptanceRate = totalBookings > 0 ? 
                (acceptedBookings.doubleValue() / totalBookings) * 100 : 0.0;
        
        Double cancellationRate = totalBookings > 0 ? 
                (cancelledBookings.doubleValue() / totalBookings) * 100 : 0.0;
        
        Double performanceCompletionRate = totalBookings > 0 ? 
                (completedBookings.doubleValue() / totalBookings) * 100 : 0.0;

        // === 6. Comparison with Previous Period ===
        Long previousBookings = (long) previousPeriodBookings.size();
        BigDecimal previousRevenue = BigDecimal.ZERO;
        if (wallet != null) {
            final LocalDateTime finalPrevFrom = prevFrom;
            final LocalDateTime finalPrevTo = prevTo;
            List<WalletTransaction> prevTx = walletTransactionRepository
                    .findByWalletIdAndType(wallet.getId(), WalletTransactionType.PAYMENT)
                    .stream()
                    .filter(t -> {
                        if (t.getCreatedAt() == null) return false;
                        LocalDateTime time = LocalDateTime.ofInstant(t.getCreatedAt(), zoneId);
                        return inRange(time, finalPrevFrom, finalPrevTo);
                    })
                    .filter(t -> t.getBooking() != null && t.getBooking().getStatus() != null
                            && StatusEnum.BOOKING_COMPLETE.getName()
                                    .equals(t.getBooking().getStatus().getStatusName()))
                    .toList();
            previousRevenue = prevTx.stream()
                    .map(WalletTransaction::getAmount)
                    .reduce(BigDecimal.ZERO, BigDecimal::add);
        }
        
        Double bookingChangePercent = DashboardHelper.calculatePercentChange(totalBookings, previousBookings);
        Double revenueChangePercent = DashboardHelper.calculatePercentChange(totalRevenue, previousRevenue);
        Double customerChangePercent = DashboardHelper.calculatePercentChange(totalCustomers, previousCustomers);

        // Build response
        return DancerDashboardResponse.builder()
                .totalBookings(totalBookings)
                .totalCustomers(totalCustomers)
                .totalRevenue(totalRevenue)
                .totalPerformances(totalPerformances)
                .pendingBookings(pendingBookings)
                .activeBookings(activeBookings)
                .completedBookings(completedBookings)
                .cancelledBookings(cancelledBookings)
                .rejectedBookings(rejectedBookings)
                .comparison(DancerDashboardResponse.ComparisonMetrics.builder()
                        .previousPeriod(DancerDashboardResponse.ComparisonMetrics.PreviousPeriod.builder()
                                .startDate(finalStart.minusDays(daysBetween + 1))
                                .endDate(finalStart.minusDays(1))
                                .totalBookings(previousBookings)
                                .totalRevenue(previousRevenue)
                                .totalCustomers(previousCustomers)
                                .build())
                        .changes(DancerDashboardResponse.ComparisonMetrics.Changes.builder()
                                .bookingChange(DancerDashboardResponse.ComparisonMetrics.Changes.ChangeMetric.builder()
                                        .value(totalBookings - previousBookings)
                                        .percent(bookingChangePercent)
                                        .trend(DashboardHelper.determineTrend(bookingChangePercent))
                                        .build())
                                .revenueChange(DancerDashboardResponse.ComparisonMetrics.Changes.ChangeMetric.builder()
                                        .value(totalRevenue.subtract(previousRevenue))
                                        .percent(revenueChangePercent)
                                        .trend(DashboardHelper.determineTrend(revenueChangePercent))
                                        .build())
                                .customerChange(DancerDashboardResponse.ComparisonMetrics.Changes.ChangeMetric.builder()
                                        .value(totalCustomers - previousCustomers)
                                        .percent(customerChangePercent)
                                        .trend(DashboardHelper.determineTrend(customerChangePercent))
                                        .build())
                                .build())
                        .build())
                .revenueMetrics(DancerDashboardResponse.RevenueMetrics.builder()
                        .totalRevenue(totalRevenue)
                        .averagePerBooking(averagePerBooking)
                        .pendingRevenue(pendingRevenue)
                        .availableBalance(availableBalance)
                        .withdrawnAmount(BigDecimal.ZERO) // TODO: Calculate from withdrawal history
                        .build())
                .customerMetrics(DancerDashboardResponse.CustomerMetrics.builder()
                        .newCustomers(newCustomers)
                        .returningCustomers(returningCustomers)
                        .retentionRate(retentionRate)
                        .build())
                .performanceMetrics(DancerDashboardResponse.PerformanceMetrics.builder()
                        .averageRating(averageRating)
                        .totalFeedbacks(totalFeedbacks)
                        .responseTime(0.0) // TODO: Calculate from booking acceptance time
                        .acceptanceRate(acceptanceRate)
                        .cancellationRate(cancellationRate)
                        .totalPerformances(totalPerformances)
                        .performanceCompletionRate(performanceCompletionRate)
                        .build())
                .period(DancerDashboardResponse.PeriodInfo.builder()
                        .startDate(finalStart)
                        .endDate(finalEnd)
                        .label(finalStart.equals(finalEnd) ? finalStart.format(java.time.format.DateTimeFormatter.ofPattern("dd/MM/yyyy")) :
                                finalStart.format(java.time.format.DateTimeFormatter.ofPattern("dd/MM/yyyy")) + " - " +
                                finalEnd.format(java.time.format.DateTimeFormatter.ofPattern("dd/MM/yyyy")))
                        .build())
                .formatted(DancerDashboardResponse.FormattedValues.builder()
                        .totalRevenue(DashboardHelper.formatVND(totalRevenue))
                        .averagePerBooking(DashboardHelper.formatVND(averagePerBooking))
                        .availableBalance(DashboardHelper.formatVND(availableBalance))
                        .build())
                .build();
    }

    @Override
    public List<ChartResponse> revenueChart(LocalDate start, LocalDate end, String type) {
        User user = authService.getCurrentUser();
        Wallet wallet = user.getWallet();

        List<WalletTransaction> transactions =
                walletTransactionRepository.findByWalletIdAndType(wallet.getId(), WalletTransactionType.PAYMENT);

        ZoneId zoneId = ZoneId.systemDefault();

        // ----------------------------------------------------
        // 1. Nếu không truyền ngày → lấy min–max từ giao dịch
        // ----------------------------------------------------
        if (transactions.isEmpty()) return List.of();

        if (start == null) {
            start = transactions.stream()
                    .map(t -> t.getCreatedAt().atZone(zoneId).toLocalDate())
                    .min(LocalDate::compareTo)
                    .orElse(LocalDate.now());
        }

        if (end == null) {
            end = transactions.stream()
                    .map(t -> t.getCreatedAt().atZone(zoneId).toLocalDate())
                    .max(LocalDate::compareTo)
                    .orElse(LocalDate.now());
        }

        // ----------------------------------------------------
        // 2. Lọc theo khoảng thời gian
        // ----------------------------------------------------
        Instant startInstant = start.atStartOfDay(zoneId).toInstant();
        Instant endInstant = end.plusDays(1).atStartOfDay(zoneId).toInstant();

        transactions = transactions.stream()
                .filter(t -> !t.getCreatedAt().isBefore(startInstant))
                .filter(t -> t.getCreatedAt().isBefore(endInstant))
                .toList();

        // ----------------------------------------------------
        // 3. Duyệt từng ngày hoặc từng tháng
        // ----------------------------------------------------
        List<ChartResponse> list = new ArrayList<>();

        LocalDate date = start;

        while (!date.isAfter(end)) {

            LocalDate finalDate = date;

            BigDecimal revenueForDate;

            if ("month".equalsIgnoreCase(type)) {

                revenueForDate = transactions.stream()
                        .filter(t -> {
                            LocalDate d = t.getCreatedAt().atZone(zoneId).toLocalDate();
                            return d.getYear() == finalDate.getYear() && d.getMonth() == finalDate.getMonth();
                        })
                        .map(WalletTransaction::getAmount)
                        .reduce(BigDecimal.ZERO, BigDecimal::add);

                date = date.plusMonths(1);
            } else { // chart theo ngày

                revenueForDate = transactions.stream()
                        .filter(t ->
                                t.getCreatedAt().atZone(zoneId).toLocalDate().isEqual(finalDate))
                        .map(WalletTransaction::getAmount)
                        .reduce(BigDecimal.ZERO, BigDecimal::add);

                date = date.plusDays(1);
            }

            list.add(ChartResponse.builder()
                    .date(finalDate)
                    .value(revenueForDate)
                    .dateLabel(DashboardHelper.formatDateLabel(finalDate, type))
                    .formattedValue(DashboardHelper.formatLargeNumber(revenueForDate))
                    .valueLabel(DashboardHelper.formatVND(revenueForDate))
                    .dayOfWeek(finalDate.getDayOfWeek().toString())
                    .weekOfYear(finalDate.get(java.time.temporal.WeekFields.ISO.weekOfWeekBasedYear()))
                    .month(finalDate.getMonthValue())
                    .year(finalDate.getYear())
                    .build());
        }

        return list;
    }

    @Override
    @Transactional(readOnly = true)
    public List<ChartResponse> bookingsChart(LocalDate start, LocalDate end, String type) {

        User user = authService.getCurrentUser();
        if (user.getChoreography() == null) {
            throw new capstone.dhop.site.exception.ApplicationException(
                    capstone.dhop.site.exception.ErrorConstant.CHOREOGRAPHER_NOT_FOUND);
        }
        Long choreographyId = user.getChoreography().getId();

        List<Booking> bookings = bookingRepository.findAllByChoreographyId(choreographyId);

        if (bookings.isEmpty()) return List.of();
        if (start == null) {
            start = bookings.stream()
                    .map(b -> b.getCreatedAt().atZone(ZoneId.systemDefault()).toLocalDate())
                    .min(LocalDate::compareTo)
                    .orElse(LocalDate.now());
        }

        if (end == null) {
            end = bookings.stream()
                    .map(b -> b.getCreatedAt().atZone(ZoneId.systemDefault()).toLocalDate())
                    .max(LocalDate::compareTo)
                    .orElse(LocalDate.now());
        }

        List<ChartResponse> list = new ArrayList<>();
        LocalDate date = start;

        while (!date.isAfter(end)) {

            LocalDate finalDate = date;

            Long count;

            if ("month".equalsIgnoreCase(type)) {
                count = bookings.stream()
                        .filter(b -> {
                            LocalDate d = b.getCreatedAt()
                                    .atZone(ZoneId.systemDefault())
                                    .toLocalDate();
                            return d.getYear() == finalDate.getYear() && d.getMonth() == finalDate.getMonth();
                        })
                        .count();

                date = date.plusMonths(1);
            } else {
                count = bookings.stream()
                        .filter(b -> b.getCreatedAt()
                                .atZone(ZoneId.systemDefault())
                                .toLocalDate()
                                .isEqual(finalDate))
                        .count();

                date = date.plusDays(1);
            }

            list.add(ChartResponse.builder()
                    .date(finalDate)
                    .value(count)
                    .dateLabel(DashboardHelper.formatDateLabel(finalDate, type))
                    .formattedValue(DashboardHelper.formatLargeNumber(count))
                    .valueLabel(count + " bookings")
                    .dayOfWeek(finalDate.getDayOfWeek().toString())
                    .weekOfYear(finalDate.get(java.time.temporal.WeekFields.ISO.weekOfWeekBasedYear()))
                    .month(finalDate.getMonthValue())
                    .year(finalDate.getYear())
                    .build());
        }

        return list;
    }

    @Override
    @Transactional(readOnly = true)
    public FeedbackByRatingResponse feedbackByRating(LocalDate start, LocalDate end) {

        User user = authService.getCurrentUser();
        if (user.getChoreography() == null) {
            throw new capstone.dhop.site.exception.ApplicationException(
                    capstone.dhop.site.exception.ErrorConstant.CHOREOGRAPHER_NOT_FOUND);
        }

        LocalDateTime from = (start != null) ? start.atStartOfDay() : null;
        LocalDateTime to = (end != null) ? end.atTime(23, 59, 59) : null;
        ZoneId zoneId = ZoneId.systemDefault();

        List<BookingFeedback> allFeedbacks = bookingFeedbackRepository.findFeedbackOfChoreographer(user.getId());
        List<BookingFeedback> feedbacks = allFeedbacks.stream()
                .filter(f -> {
                    if (f.getCreatedAt() == null) return false;
                    return inRange(LocalDateTime.ofInstant(f.getCreatedAt(), zoneId), from, to);
                })
                .toList();

        // Rating count
        Map<Integer, Long> ratingCount = feedbacks.stream()
                .filter(f -> f.getRating() != null)
                .collect(Collectors.groupingBy(BookingFeedback::getRating, Collectors.counting()));

        // Fill missing ratings with 0
        for (int i = 1; i <= 5; i++) {
            ratingCount.putIfAbsent(i, 0L);
        }

        Long totalFeedbacks = (long) feedbacks.size();
        Double averageRating = feedbacks.stream()
                .filter(f -> f.getRating() != null)
                .mapToDouble(BookingFeedback::getRating)
                .average()
                .orElse(0.0);

        Integer highestRating = ratingCount.entrySet().stream()
                .max(Map.Entry.comparingByValue())
                .map(Map.Entry::getKey)
                .orElse(5);

        Integer lowestRating = ratingCount.entrySet().stream()
                .min(Map.Entry.comparingByValue())
                .map(Map.Entry::getKey)
                .orElse(1);

        // Calculate percentages
        Map<Integer, Double> percentages = new HashMap<>();
        if (totalFeedbacks > 0) {
            for (int i = 1; i <= 5; i++) {
                Long count = ratingCount.getOrDefault(i, 0L);
                Double percent = (count.doubleValue() / totalFeedbacks) * 100;
                percentages.put(i, Math.round(percent * 100.0) / 100.0);
            }
        } else {
            for (int i = 1; i <= 5; i++) {
                percentages.put(i, 0.0);
            }
        }

        // Previous period comparison
        List<BookingFeedback> previousFeedbacks = allFeedbacks.stream()
                .filter(f -> {
                    if (f.getCreatedAt() == null) return false;
                    LocalDateTime createdAt = LocalDateTime.ofInstant(f.getCreatedAt(), zoneId);
                    if (from == null || to == null) return false;
                    long daysBetween = ChronoUnit.DAYS.between(from.toLocalDate(), to.toLocalDate());
                    LocalDateTime prevFrom = from.minusDays(daysBetween + 1);
                    LocalDateTime prevTo = from.minusSeconds(1);
                    return inRange(createdAt, prevFrom, prevTo);
                })
                .toList();

        Double previousAverageRating = previousFeedbacks.stream()
                .filter(f -> f.getRating() != null)
                .mapToDouble(BookingFeedback::getRating)
                .average()
                .orElse(0.0);
        Long previousTotalFeedbacks = (long) previousFeedbacks.size();

        Double ratingChange = averageRating - previousAverageRating;
        Long feedbackChange = totalFeedbacks - previousTotalFeedbacks;
        String trend = DashboardHelper.determineTrend(ratingChange);

        return FeedbackByRatingResponse.builder()
                .ratingCount(ratingCount)
                .summary(FeedbackByRatingResponse.Summary.builder()
                        .totalFeedbacks(totalFeedbacks)
                        .averageRating(Math.round(averageRating * 100.0) / 100.0)
                        .highestRating(highestRating)
                        .lowestRating(lowestRating)
                        .build())
                .percentages(percentages)
                .formattedAverageRating(DashboardHelper.formatRating(averageRating))
                .ratingDistribution(DashboardHelper.formatRatingDistribution(ratingCount, percentages))
                .trend(FeedbackByRatingResponse.TrendComparison.builder()
                        .previousPeriod(FeedbackByRatingResponse.TrendComparison.PreviousPeriod.builder()
                                .averageRating(previousAverageRating)
                                .totalFeedbacks(previousTotalFeedbacks)
                                .build())
                        .change(FeedbackByRatingResponse.TrendComparison.Change.builder()
                                .ratingChange(Math.round(ratingChange * 100.0) / 100.0)
                                .feedbackChange(feedbackChange)
                                .trend(trend)
                                .build())
                        .build())
                .build();
    }

    @Override
    public UserStatisticResponse getStatistics() {
        List<User> users = userRepository.findAll();
        List<ChoreographyResponse> choreographyResponses = new ArrayList<>();
        List<DancerResponse> dancerResponses = new ArrayList<>();
        List<UserResponse> userResponses = new ArrayList<>();
        for (User user : users) {
            if (user.isActive() && user.getRoles().stream().anyMatch(role -> role.getName() == RoleEnum.CHOREOGRAPHY)) {
                choreographyResponses.add(ChoreographyResponse.mappingToDto(user.getChoreography()));
            } else if (user.isActive()
                    && user.getRoles().stream().anyMatch(role -> role.getName() == RoleEnum.DANCER)) {
                dancerResponses.add(DancerResponse.buildDancerResponse(user.getDancer()));
            } else if (user.isActive() && user.getRoles().stream().anyMatch(role -> role.getName() == RoleEnum.USER)) {
                userResponses.add(UserMapper.buildUserResponse(user));
            }
        }
        List<Booking> bookings = bookingRepository.findAll();
        BigDecimal revenueInMonth = BigDecimal.ZERO;
        BigDecimal revenueTotal = BigDecimal.ZERO;
        List<Booking> bookingsInThisMonth = bookings.stream()
                .filter(booking -> {
                    if (booking.getBookingDate() == null
                            || !booking.getStatus().getStatusName().equals(StatusEnum.BOOKING_COMPLETE.toString()))
                        return false;

                    // Lấy bookingDate ra dạng LocalDate theo múi giờ hệ thống
                    LocalDate bookingLocalDate = booking.getBookingDate()
                            .atZone(ZoneId.systemDefault())
                            .toLocalDate();

                    LocalDate now = LocalDate.now();

                    return bookingLocalDate.getYear() == now.getYear() && bookingLocalDate.getMonth() == now.getMonth();
                })
                .collect(Collectors.toList());
        for (Booking booking : bookingsInThisMonth) {
            if (booking.getPrice() != null) {
                revenueInMonth = revenueInMonth.add(booking.getPrice());
            }
        }
        for (Booking booking : bookings) {
            if (booking.getStatus().getStatusName().equals(StatusEnum.BOOKING_COMPLETE.toString())) {
                revenueTotal = revenueTotal.add(booking.getPrice());
            }
        }

        UserStatisticResponse response = UserStatisticResponse.builder()
                .userTotal(users.size())
                .bookingTotal(bookings.size())
                .revenueInMonth(revenueInMonth)
                .revenueTotal(revenueTotal)
                .choreographyResponses(choreographyResponses)
                .dancerResponses(dancerResponses)
                .userResponses(userResponses)
                .build();

        return response;
    }

    @Transactional(readOnly = true)
    public DashboardStatisticsDTO getStatisticsAdmin() {
        Long totalUsers = userRepository.count();
        Long totalDancers = dancerRepository.count();
        Long totalChoreographers = choreographyRepository.count();
        Long totalBookings = bookingRepository.count();
        Long activeBookings = bookingRepository.countByStatus(StatusEnum.BOOKING_COMPLETE.toString());

        ZoneId zone = ZoneId.of("Asia/Ho_Chi_Minh");
        Instant monthAgo = LocalDateTime.now().minusMonths(1).atZone(zone).toInstant();
        Instant twoMonthsAgo = LocalDateTime.now().minusMonths(2).atZone(zone).toInstant();

        Long newUsersThisMonth = userRepository.countByCreatedAtAfter(monthAgo);
        Long bookingsThisMonth = bookingRepository.countByCreatedAtAfter(monthAgo);

        Long newUsersLastMonth =
                userRepository.countByCreatedAtAfter(twoMonthsAgo) - userRepository.countByCreatedAtAfter(monthAgo);
        Long bookingsLastMonth = bookingRepository.countByCreatedAtAfter(twoMonthsAgo)
                - bookingRepository.countByCreatedAtAfter(monthAgo);

        // Tính revenue từ PLATFORM_FEE (phí nền tảng thu được)
        BigDecimal totalRevenue = walletTransactionRepository.sumByPlatformType(WalletTransactionType.PLATFORM_FEE);

        // Tính active/inactive users
        Long activeUsers =
                userRepository.findAll().stream().filter(User::isActive).count();
        Long inactiveUsers = totalUsers - activeUsers;

        // Tính growth percentages
        Double userGrowthPercent = DashboardHelper.calculatePercentChange(newUsersThisMonth, newUsersLastMonth);
        Double bookingGrowthPercent = DashboardHelper.calculatePercentChange(bookingsThisMonth, bookingsLastMonth);

        // Tính booking completion rate
        Long completedBookings = bookingRepository.countByStatus(StatusEnum.BOOKING_COMPLETE.toString());
        Double bookingCompletionRate =
                totalBookings > 0 ? (completedBookings.doubleValue() / totalBookings) * 100 : 0.0;

        // Tính average revenue per booking
        BigDecimal averageRevenuePerBooking = completedBookings > 0
                ? totalRevenue.divide(BigDecimal.valueOf(completedBookings), 2, RoundingMode.HALF_UP)
                : BigDecimal.ZERO;

        // Booking status breakdown
        Long pendingBookings = bookingRepository.countByStatus(StatusEnum.BOOKING_PENDING.toString());
        Long activeBookingCount = bookingRepository.countByStatus(StatusEnum.BOOKING_ACTIVATE.toString())
                + bookingRepository.countByStatus(StatusEnum.BOOKING_IN_PROGRESS.toString());
        Long cancelledBookings = bookingRepository.countByStatus(StatusEnum.BOOKING_CANCELLED.toString());

        return DashboardStatisticsDTO.builder()
                .totalUsers(totalUsers)
                .totalDancers(totalDancers)
                .totalChoreographers(totalChoreographers)
                .totalBookings(totalBookings)
                .activeBookings(activeBookings)
                .newUsersThisMonth(newUsersThisMonth)
                .bookingsThisMonth(bookingsThisMonth)
                .totalRevenue(totalRevenue.doubleValue())
                .activeUsers(activeUsers)
                .inactiveUsers(inactiveUsers)
                .userGrowthPercent(userGrowthPercent)
                .bookingGrowthPercent(bookingGrowthPercent)
                .revenueGrowthPercent(0.0) // TODO: Calculate from previous month revenue
                .bookingCompletionRate(bookingCompletionRate)
                .averageRevenuePerBooking(averageRevenuePerBooking.doubleValue())
                .formattedTotalRevenue(DashboardHelper.formatVND(totalRevenue))
                .formattedAverageRevenue(DashboardHelper.formatVND(averageRevenuePerBooking))
                .bookingStatusBreakdown(DashboardStatisticsDTO.BookingStatusBreakdown.builder()
                        .pending(pendingBookings)
                        .active(activeBookingCount)
                        .completed(completedBookings)
                        .cancelled(cancelledBookings)
                        .build())
                .build();
    }

    @Transactional(readOnly = true)
    public RevenueStatisticsDTO getRevenueStatistics(LocalDate startDate, LocalDate endDate) {

        ZoneId zone = ZoneId.of("Asia/Ho_Chi_Minh");

        Instant start = startDate.atStartOfDay(zone).toInstant();
        Instant end = endDate.atTime(23, 59, 59).atZone(zone).toInstant();

        // Lấy tất cả transaction là PLATFORM_FEE trong range thời gian
        List<WalletTransaction> transactions = walletTransactionRepository.findPlatformFeeBetween(start, end);

        // Tính revenue theo từng ngày
        Map<LocalDate, Double> dailyRevenue = transactions.stream()
                .collect(Collectors.groupingBy(
                        t -> t.getCreatedAt().atZone(zone).toLocalDate(),
                        Collectors.summingDouble(t -> t.getAmount().doubleValue())));

        // Tổng revenue
        double totalRevenue =
                dailyRevenue.values().stream().mapToDouble(Double::doubleValue).sum();

        // Average daily revenue
        long totalDays = ChronoUnit.DAYS.between(startDate, endDate) + 1;
        double averageDailyRevenue = totalDays > 0 ? totalRevenue / totalDays : 0.0;

        // Min/Max revenue
        Double minDailyRevenue = dailyRevenue.values().stream()
                .mapToDouble(Double::doubleValue)
                .min()
                .orElse(0.0);
        Double maxDailyRevenue = dailyRevenue.values().stream()
                .mapToDouble(Double::doubleValue)
                .max()
                .orElse(0.0);

        // Best/Worst days
        LocalDate bestRevenueDate = dailyRevenue.entrySet().stream()
                .max(Map.Entry.comparingByValue())
                .map(Map.Entry::getKey)
                .orElse(null);
        LocalDate worstRevenueDate = dailyRevenue.entrySet().stream()
                .min(Map.Entry.comparingByValue())
                .map(Map.Entry::getKey)
                .orElse(null);

        // Calculate trend (simple: compare first half vs second half)
        List<Double> revenueList = new ArrayList<>(dailyRevenue.values());
        int mid = revenueList.size() / 2;
        double firstHalfAvg = revenueList.subList(0, mid).stream()
                .mapToDouble(Double::doubleValue)
                .average()
                .orElse(0.0);
        double secondHalfAvg = revenueList.subList(mid, revenueList.size()).stream()
                .mapToDouble(Double::doubleValue)
                .average()
                .orElse(0.0);
        double revenueTrend = secondHalfAvg - firstHalfAvg;
        String trendDirection = DashboardHelper.determineTrend(revenueTrend);

        return RevenueStatisticsDTO.builder()
                .dailyRevenue(dailyRevenue)
                .totalRevenue(totalRevenue)
                .averageDailyRevenue(averageDailyRevenue)
                .minDailyRevenue(minDailyRevenue)
                .maxDailyRevenue(maxDailyRevenue)
                .bestRevenueDate(bestRevenueDate)
                .worstRevenueDate(worstRevenueDate)
                .revenueTrend(revenueTrend)
                .trendDirection(trendDirection)
                .formattedTotalRevenue(DashboardHelper.formatVND(totalRevenue))
                .formattedAverageRevenue(DashboardHelper.formatVND(averageDailyRevenue))
                .formattedMinRevenue(DashboardHelper.formatVND(minDailyRevenue))
                .formattedMaxRevenue(DashboardHelper.formatVND(maxDailyRevenue))
                .startDate(startDate)
                .endDate(endDate)
                .totalDays((int) totalDays)
                .build();
    }

    @Transactional(readOnly = true)
    public UserGrowthDTO getUserGrowth(int days) {
        ZoneId zone = ZoneId.of("Asia/Ho_Chi_Minh");
        LocalDateTime startDate = LocalDateTime.now().minusDays(days);
        LocalDate startLocalDate = startDate.toLocalDate();
        LocalDate endLocalDate = LocalDate.now();

        List<User> users =
                userRepository.findByCreatedAtAfter(startDate.atZone(zone).toInstant());

        Map<LocalDate, Long> dailyGrowth = users.stream()
                .collect(
                        Collectors.groupingBy(u -> u.getCreatedAt().atZone(zone).toLocalDate(), Collectors.counting()));

        Long totalNewUsers = (long) users.size();

        // Calculate average daily growth
        double averageDailyGrowth = days > 0 ? totalNewUsers.doubleValue() / days : 0.0;

        // Find max/min daily growth
        Long maxDailyGrowth =
                dailyGrowth.values().stream().mapToLong(Long::longValue).max().orElse(0L);
        Long minDailyGrowth =
                dailyGrowth.values().stream().mapToLong(Long::longValue).min().orElse(0L);

        // Find peak and lowest growth dates
        LocalDate peakGrowthDate = dailyGrowth.entrySet().stream()
                .max(Map.Entry.comparingByValue())
                .map(Map.Entry::getKey)
                .orElse(null);
        LocalDate lowestGrowthDate = dailyGrowth.entrySet().stream()
                .min(Map.Entry.comparingByValue())
                .map(Map.Entry::getKey)
                .orElse(null);

        // Calculate growth rate (compare with previous period)
        LocalDateTime prevStartDate = startDate.minusDays(days);
        List<User> prevUsers =
                userRepository.findByCreatedAtAfter(prevStartDate.atZone(zone).toInstant());
        Long prevTotalUsers = (long) prevUsers.size();

        Double growthRate = DashboardHelper.calculatePercentChange(totalNewUsers, prevTotalUsers);
        String growthTrend = DashboardHelper.determineTrend(growthRate);

        return UserGrowthDTO.builder()
                .dailyGrowth(dailyGrowth)
                .totalNewUsers(totalNewUsers)
                .averageDailyGrowth(averageDailyGrowth)
                .maxDailyGrowth(maxDailyGrowth)
                .minDailyGrowth(minDailyGrowth)
                .peakGrowthDate(peakGrowthDate)
                .lowestGrowthDate(lowestGrowthDate)
                .growthRate(growthRate)
                .growthTrend(growthTrend)
                .formattedAverageGrowth(String.format("%.2f users/day", averageDailyGrowth))
                .days(days)
                .startDate(startLocalDate)
                .endDate(endLocalDate)
                .build();
    }
}
