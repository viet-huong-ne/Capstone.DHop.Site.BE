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

import java.math.BigDecimal;
import java.time.*;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import capstone.dhop.site.service.interfaces.PlatformWalletService;
import capstone.dhop.site.service.interfaces.StatusHelperService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.hibernate.query.sqm.TemporalUnit;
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
    public ChoreographerDashboardResponse dashboardSummary(
            LocalDate start, LocalDate end, String bookingStatus, String sessionStatus, String teachingHours) {

        User user = authService.getCurrentUser();
        Long choreographyId = user.getChoreography().getId();
        Wallet wallet = user.getWallet();

        LocalDateTime from = start != null ? start.atStartOfDay() : null;
        LocalDateTime to = end != null ? end.atTime(23, 59, 59) : null;
        ZoneId zoneId = ZoneId.systemDefault();

        // === 1. BOOKINGS ===
        List<Booking> bookings = bookingRepository.findAllByChoreographyId(choreographyId).stream()
                .filter(b -> inRange(LocalDateTime.ofInstant(b.getCreatedAt(), zoneId), from, to))
                .filter(b ->
                        bookingStatus == null || b.getStatus().getStatusName().equals(bookingStatus))
                .toList();

        Long totalBookings = (long) bookings.size();

        // === 2. CUSTOMERS ===
        Long totalCustomers =
                bookings.stream().map(b -> b.getCustomer().getId()).distinct().count();

        // === 3. SESSIONS ===
        List<TrainingSession> sessions = trainingSessionRepository.getAllByChoreographerId(choreographyId).stream()
                .filter(s -> inRange(s.getScheduledTime(), from, to))
                .filter(s ->
                        sessionStatus == null || s.getStatus().getStatusName().equals(sessionStatus))
                .toList();

        Long totalSessions = (long) sessions.size();

        // === 4. REVENUE ===
        BigDecimal totalRevenue = BigDecimal.ZERO;

        if (wallet != null) {

            List<WalletTransaction> tx =
                    walletTransactionRepository
                            .findByWalletIdAndType(wallet.getId(), WalletTransactionType.PAYMENT)
                            .stream()
                            .filter(t -> {
                                LocalDateTime time = LocalDateTime.ofInstant(t.getCreatedAt(), zoneId);

                                boolean afterFrom = (from == null) || !time.isBefore(from);
                                boolean beforeTo = (to == null) || !time.isAfter(to);

                                return afterFrom && beforeTo;
                            })
                            .filter(t -> t.getBooking().getStatus() != null
                                    && "BOOKING_COMPLETE"
                                    .equals(t.getBooking().getStatus().getStatusName()))
                            .toList();

            totalRevenue = tx.stream().map(WalletTransaction::getAmount).reduce(BigDecimal.ZERO, BigDecimal::add);
        }
        // === 5. tong thoi gian buoi tap
        Double teachHours = trainingSessionRepository.getAllByChoreographerId(choreographyId).stream()
                .filter(s -> inRange(s.getScheduledTime(), from, to))
                .filter(s ->
                        teachingHours == null || s.getStatus().getStatusName().equals(teachingHours))
                .mapToDouble(s ->
                        s.getDurationMinutes() != null ? s.getDurationMinutes().doubleValue() / 60 : 0)
                .sum();

        return ChoreographerDashboardResponse.builder()
                .totalBookings(totalBookings)
                .totalCustomers(totalCustomers)
                .totalSessions(totalSessions)
                .totalRevenue(totalRevenue)
                .totalTeachingHours(teachHours)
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

            list.add(new ChartResponse(finalDate, revenueForDate));
        }

        return list;
    }

    @Override
    public List<ChartResponse> bookingsChart(LocalDate start, LocalDate end, String type) {

        User user = authService.getCurrentUser();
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

            list.add(new ChartResponse(finalDate, count));
        }

        return list;
    }

    @Override
    public Map<Integer, Long> feedbackByRating(LocalDate start, LocalDate end) {

        User user = authService.getCurrentUser();
        Long choreographyId = user.getChoreography().getId();

        LocalDateTime from = (start != null) ? start.atStartOfDay() : null;
        LocalDateTime to = (end != null) ? end.atTime(23, 59, 59) : null;

        return bookingFeedbackRepository.findFeedbackOfChoreographer(user.getId()).stream()
                .filter(f -> inRange(LocalDateTime.ofInstant(f.getCreatedAt(), ZoneId.systemDefault()), from, to))
                .collect(Collectors.groupingBy(
                        BookingFeedback::getRating, // key: số sao (1–5)
                        Collectors.counting() // value: tổng feedback
                ));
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

        UserStatisticResponse response = new UserStatisticResponse()
                .builder()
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

    public DashboardStatisticsDTO getStatisticsAdmin() {
        DashboardStatisticsDTO stats = new DashboardStatisticsDTO();

        stats.setTotalUsers(userRepository.count());
        stats.setTotalDancers(dancerRepository.count());
        stats.setTotalBookings(bookingRepository.count());
        stats.setActiveBookings(bookingRepository.countByStatus(StatusEnum.BOOKING_COMPLETE.toString()));

        ZoneId zone = ZoneId.of("Asia/Ho_Chi_Minh");
        Instant monthAgo = LocalDateTime.now().minusMonths(1).atZone(zone).toInstant();


        stats.setNewUsersThisMonth(userRepository.countByCreatedAtAfter(monthAgo));
        stats.setBookingsThisMonth(
                bookingRepository.countByCreatedAtAfter(
                        monthAgo
                )
        );

        // 🟩 Tính revenue từ dòng tiền vào/ra của platform wallet
        BigDecimal totalDeposit = walletTransactionRepository.sumByPlatformType(WalletTransactionType.PLATFORM_FEE);
        BigDecimal totalWithdraw = walletTransactionRepository.sumByPlatformType(WalletTransactionType.PLATFORM_FEE);

        BigDecimal revenue = totalDeposit.subtract(totalWithdraw);
        stats.setTotalRevenue(revenue.doubleValue());

        return stats;
    }


    public RevenueStatisticsDTO getRevenueStatistics(LocalDate startDate, LocalDate endDate) {

        ZoneId zone = ZoneId.of("Asia/Ho_Chi_Minh");

        Instant start = startDate.atStartOfDay(zone).toInstant();
        Instant end = endDate.atTime(23, 59, 59).atZone(zone).toInstant();

        // Lấy tất cả transaction là PLATFORM_FEE trong range thời gian
        List<WalletTransaction> transactions =
                walletTransactionRepository.findPlatformFeeBetween(start, end);

        // Tính revenue theo từng ngày
        Map<LocalDate, Double> dailyRevenue = transactions.stream()
                .collect(Collectors.groupingBy(
                        t -> t.getCreatedAt().atZone(zone).toLocalDate(),
                        Collectors.summingDouble(t -> t.getAmount().doubleValue())
                ));

        // Tổng revenue
        double totalRevenue = dailyRevenue.values().stream()
                .mapToDouble(Double::doubleValue)
                .sum();

        RevenueStatisticsDTO stats = new RevenueStatisticsDTO();
        stats.setDailyRevenue(dailyRevenue);
        stats.setTotalRevenue(totalRevenue);

        return stats;
    }


    public UserGrowthDTO getUserGrowth(int days) {
        LocalDateTime startDate = LocalDateTime.now().minusDays(days);
        List<User> users = userRepository.findByCreatedAtAfter(startDate.atZone(ZoneId.of("Asia/Ho_Chi_Minh")).toInstant());

        Map<LocalDate, Long> dailyGrowth = users.stream()
                .collect(Collectors.groupingBy(
                        u -> u.getCreatedAt().atZone(ZoneId.systemDefault()).toLocalDate(),
                        Collectors.counting()
                ));

        UserGrowthDTO growth = new UserGrowthDTO();
        growth.setDailyGrowth(dailyGrowth);
        growth.setTotalNewUsers((long) users.size());

        return growth;
    }
}
