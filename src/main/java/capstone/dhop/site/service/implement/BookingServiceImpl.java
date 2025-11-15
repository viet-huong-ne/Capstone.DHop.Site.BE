package capstone.dhop.site.service.implement;

import capstone.dhop.site.dto.request.booking.BookingExtraServiceRequest;
import capstone.dhop.site.dto.request.booking.ChoreographyBookingRequest;
import capstone.dhop.site.dto.request.training.TrainingSessionRequest;
import capstone.dhop.site.dto.response.booking.BookingResponse;
import capstone.dhop.site.dto.response.booking.TotalPriceResponse;
import capstone.dhop.site.dto.response.extra_service.ExtraServiceResponse;
import capstone.dhop.site.dto.response.training.TrainingSessionResponse;
import capstone.dhop.site.exception.ApplicationException;
import capstone.dhop.site.exception.ErrorConstant;
import capstone.dhop.site.model.*;
import capstone.dhop.site.model.enums.StatusEnum;
import capstone.dhop.site.model.enums.WalletTransactionType;
import capstone.dhop.site.repository.*;
import capstone.dhop.site.service.interfaces.AuthService;
import capstone.dhop.site.service.interfaces.BookingService;
import capstone.dhop.site.service.interfaces.StatusHelperService;
import capstone.dhop.site.service.interfaces.TrainingSessionService;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Instant;
import java.time.LocalDateTime;
import java.util.*;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j(topic = "Booking Feedback Service")
class BookingServiceImpl implements BookingService {
    private final BookingRepository bookingRepository;
    private final StatusHelperService statusHelperService;
    private final AuthService authService;
    private final ChoreographyRepository choreographyRepository;
    private final AreaRepository areaRepository;
    private final ExtraServiceRepository extraServiceRepository;
    private final StatusRepository statusRepository;
    private final TrainingSessionService trainingSessionService;

    @Override
    public BookingResponse updateStatus(Long bookingId, String statusName) {
        Booking booking = bookingRepository
                .findById(bookingId)
                .orElseThrow(() -> new ApplicationException(ErrorConstant.BOOKING_NOT_FOUND));
        Status status = statusRepository
                .findByStatusName(statusName)
                .orElseThrow(() -> new ApplicationException(ErrorConstant.STATUS_NOT_FOUND));
        booking.setStatus(status);
        bookingRepository.save(booking);
        return BookingResponse.convert(booking);
    }

    @Override
    @Transactional
    public List<BookingResponse> getChoreographyBooking() {
        User user = authService.getCurrentUser();
        List<BookingResponse> responses = new ArrayList<>();
        List<Booking> bookings = bookingRepository.findByUserId(user.getId());
        List<Long> sessionIds = bookings.stream()
                .flatMap(b -> b.getTrainingSessions().stream())
                .map(TrainingSession::getId)
                .toList();
        trainingSessionService.updateStatusTrainingSession(sessionIds);
        for (Booking booking : bookings) {
            BookingResponse response = BookingResponse.convert(booking);
            responses.add(response);
        }
        return responses;
    }

    @Override
    public List<BookingResponse> getAllBooking(Long bookingId) {
        List<Booking> bookings = bookingRepository.findAll();
        if (bookingId != null) {
            bookings = bookings.stream()
                    .filter(bf -> bf.getId().equals(bookingId))
                    .collect(Collectors.toList());
        }
        List<Long> sessionIds = bookings.stream()
                .flatMap(b -> b.getTrainingSessions().stream())
                .map(TrainingSession::getId)
                .toList();
        trainingSessionService.updateStatusTrainingSession(sessionIds);
        List<BookingResponse> responses = new ArrayList<>();
        for (Booking booking : bookings) {
            BookingResponse response = BookingResponse.convert(booking);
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

        Area area = areaRepository
                .findById(request.getAreaId())
                .orElseThrow(() -> new ApplicationException(ErrorConstant.USER_NOT_FOUND));

        Booking booking = Booking.builder()
                .address(request.getLocation())
                .detail(request.getDetail())
                .area(area)
                .bookingDate(Instant.now())
                .customer(user)
                .choreography(choreography)
                .status(statusHelperService.get(StatusEnum.BOOKING_PENDING))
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
            booking.setNumberOfTrainingSessions(counter.get() - 1);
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

        // ====== Gán tổng giá ======
        trainingTotal = trainingTotal.add(serviceTotal);
        booking.setPrice(trainingTotal);
        if (user.getWallet().getBalance().compareTo(trainingTotal) < 0) {
            throw new ApplicationException(ErrorConstant.INSUFFICIENT_BALLANCE);
        }

        booking.getCustomer()
                .getWallet()
                .setBalance(user.getWallet().getBalance().subtract(trainingTotal));
        Status successStatus = statusHelperService.get(StatusEnum.WALLET_STATUS_BOOKING_HOLDING);
        WalletTransaction holdTransaction = WalletTransaction.builder()
                .wallet(user.getWallet())
                .booking(booking)
                .type(WalletTransactionType.HOLDING)
                .amount(trainingTotal)
                .description("Giữ tiền đơn hàng")
                .status(successStatus)
                .build();
        booking.getCustomer().getWallet().getTransactions().add(holdTransaction);
        BookingTransaction bookingTransaction = BookingTransaction
                .builder()
                .booking(booking)
                .price(trainingTotal)
                .type("Đơn hàng đã thanh toán tiên đang chờ xác nhận của biên đạo")
                .status(statusHelperService.get(StatusEnum.BOOKING_TRANSACTION_PENDING))
                .build();
        booking.getBookingTransactions().add(bookingTransaction);
        Booking saved = bookingRepository.save(booking);
        return BookingResponse.convert(saved);
    }

    @Override
    @Transactional
    public Void cancelWhenPending(Long bookingId) {
        Booking booking = bookingRepository
                .findById(bookingId)
                .orElseThrow(() -> new ApplicationException(ErrorConstant.BOOKING_NOT_FOUND));

        if (booking.getStatus().getStatusName().equals(StatusEnum.BOOKING_PENDING.toString())) {
            // Cập nhật trạng thái booking
            Status cancelledStatus = statusHelperService.get(StatusEnum.BOOKING_CANCELLED);
            booking.setStatus(cancelledStatus);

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

            bookingRepository.save(booking);
        }

        return null;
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
            AtomicInteger counter = new AtomicInteger(1);
            Set<TrainingSessionResponse> sessions = new LinkedHashSet<>();

            List<TrainingSessionRequest> sortedRequests = request.getTrainingSessionRequests().stream()
                    .sorted(Comparator.comparing(TrainingSessionRequest::getScheduledTime))
                    .toList();

            for (TrainingSessionRequest req : sortedRequests) {
                if (req.getScheduledTime().isBefore(LocalDateTime.now().plusHours(48))) {
                    throw new ApplicationException(ErrorConstant.TRAINING_SESSION_TOO_SOON);
                }
                BigDecimal durationHours = BigDecimal.valueOf(req.getDurationMinutes())
                        .divide(BigDecimal.valueOf(60), 2, RoundingMode.HALF_UP);
                trainingTotal = trainingTotal.add(choreography.getPrice().multiply(durationHours));
                TrainingSessionResponse session = TrainingSessionResponse
                        .builder()
                        .scheduledTime(req.getScheduledTime())
                        .durationMinutes(req.getDurationMinutes())
                        .totalPrice(choreography.getPrice().multiply(durationHours))
                        .endTime(req.getScheduledTime().plusMinutes(req.getDurationMinutes()))
                        .build();
                sessions.add(session);
            }
            totalPriceResponse.setTrainingSessions(sessions);
        }
        BigDecimal serviceTotal = BigDecimal.ZERO;
        if (request.getBookingExtraServiceRequests() != null
                && !request.getBookingExtraServiceRequests().isEmpty()) {
            Set<ExtraServiceResponse> extraServices = new LinkedHashSet<>();
            for (BookingExtraServiceRequest req : request.getBookingExtraServiceRequests()) {
                ExtraService extra = extraServiceRepository
                        .findById(req.getExtraServiceId())
                        .orElseThrow(() -> new ApplicationException(ErrorConstant.EXTRA_SERVICE_NOT_FOUND));

                BigDecimal extraCost = extra.getPrice().multiply(BigDecimal.valueOf(req.getQuantity()));
                serviceTotal = serviceTotal.add(extraCost);
                ExtraServiceResponse service = ExtraServiceResponse
                        .builder()
                        .price(extra.getPrice())
                        .name(extra.getName())
                        .description(extra.getDescription())
                        .quantity(req.getQuantity())
                        .build();
                extraServices.add(service);
            }
            totalPriceResponse.setExtraServices(extraServices);
        }
        trainingTotal = trainingTotal.add(serviceTotal);
        totalPriceResponse.setTotalPrice(trainingTotal);
        totalPriceResponse.setPricePerHour(choreography.getPrice());

        return totalPriceResponse;
    }
}
