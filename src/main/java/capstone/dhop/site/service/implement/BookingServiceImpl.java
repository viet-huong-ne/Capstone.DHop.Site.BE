package capstone.dhop.site.service.implement;

import static capstone.dhop.site.model.enums.NotificationEventEnum.*;

import capstone.dhop.site.dto.request.booking.BookingConfirmCompletionRequest;
import capstone.dhop.site.dto.request.booking.BookingExtraServiceRequest;
import capstone.dhop.site.dto.request.booking.ChoreographyBookingRequest;
import capstone.dhop.site.dto.request.booking.DancerBookingCreateRequest;
import capstone.dhop.site.dto.request.booking.DancerBookingPriceRequest;
import capstone.dhop.site.dto.request.training.TrainingSessionRequest;
import capstone.dhop.site.dto.response.booking.*;
import capstone.dhop.site.dto.response.extra_service.ExtraServiceResponse;
import capstone.dhop.site.dto.response.training.TrainingSessionResponse;
import capstone.dhop.site.event.NotificationEvent;
import capstone.dhop.site.exception.ApplicationException;
import capstone.dhop.site.exception.ErrorConstant;
import capstone.dhop.site.mapper.NotificationMapper;
import capstone.dhop.site.model.*;
import capstone.dhop.site.model.enums.StatusEnum;
import capstone.dhop.site.model.enums.WalletTransactionType;
import capstone.dhop.site.repository.PlatformWalletRepository;
import capstone.dhop.site.repository.*;
import capstone.dhop.site.service.interfaces.*;
import capstone.dhop.site.service.interfaces.PlatformFeeService;
import jakarta.transaction.Transactional;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Instant;
import java.time.LocalDateTime;
import java.util.*;
import java.util.concurrent.atomic.AtomicInteger;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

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

    @Override
    public BookingResponse updateStatus(Long bookingId, String statusName) {
        Booking booking = bookingRepository
                .findBookingById(bookingId)
                .orElseThrow(() -> new ApplicationException(ErrorConstant.BOOKING_NOT_FOUND));
        Status status = statusRepository
                .findByStatusName(statusName)
                .orElseThrow(() -> new ApplicationException(ErrorConstant.STATUS_NOT_FOUND));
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
    public List<BookingResponse> getDancerBooking() {
        User user = authService.getCurrentUser();
        List<BookingResponse> responses = new ArrayList<>();
        List<Booking> bookings = bookingRepository.findByUserId(user.getId());
        for (Booking booking : bookings) {
            BookingResponse response = BookingResponse.convert(booking);
            responses.add(response);
        }
        return responses;
    }

    @Override
    @Transactional
    public DancerBookingCreateResponse createBookingForDancer(DancerBookingCreateRequest request) {
        User user = authService.getCurrentUser();

        // Fetch dancer with crewDanceGroups
        Dancer dancer = dancerRepository
                .findDancerDetailById(request.getDancerId())
                .orElseThrow(() -> new ApplicationException(ErrorConstant.DANCER_NOT_FOUND));

        Area area = areaRepository
                .findById(request.getAreaId())
                .orElseThrow(() -> new ApplicationException(ErrorConstant.AREA_NOT_FOUND));

        // ====== Validation: Kiểm tra bookingDate không trong quá khứ ======
        if (request.getBookingDate().isBefore(java.time.LocalDate.now())) {
            throw new ApplicationException(ErrorConstant.BOOKING_DATE_IN_PAST);
        }

        // ====== Validation: Kiểm tra startTime < endTime ======
        if (request.getStartTime().isAfter(request.getEndTime())
                || request.getStartTime().equals(request.getEndTime())) {
            throw new ApplicationException(ErrorConstant.INVALID_TIME_RANGE);
        }

        // ====== Kết hợp bookingDate + startTime/endTime thành LocalDateTime ======
        java.time.LocalDateTime startDateTime = request.getBookingDate().atTime(request.getStartTime());
        java.time.LocalDateTime endDateTime = request.getBookingDate().atTime(request.getEndTime());

        // Nếu endTime < startTime (ví dụ: 23:00 - 01:00), có thể là qua ngày hôm sau
        // Nếu cần hỗ trợ trường hợp này, có thể thêm logic:
        if (request.getEndTime().isBefore(request.getStartTime())) {
            // Kết thúc vào ngày hôm sau
            endDateTime = request.getBookingDate().plusDays(1).atTime(request.getEndTime());
        }

        // Convert LocalDateTime sang Instant (UTC)
        Instant startInstant =
                startDateTime.atZone(java.time.ZoneId.systemDefault()).toInstant();
        Instant endInstant =
                endDateTime.atZone(java.time.ZoneId.systemDefault()).toInstant();

        // ====== Kiểm tra số lượng thành viên có đủ không ======
        if (request.getNumberOfPeople() == null || request.getNumberOfPeople() <= 0) {
            throw new ApplicationException(ErrorConstant.CREW_MEMBER_NOT_NULL);
        }

        // Đếm số lượng crew members đang active
        long activeCrewCount = dancer.getCrewDanceGroups().stream()
                .filter(crew -> crew.getStatus().getStatusName().equals(StatusEnum.DANCE_CREW_ACTIVE.getName()))
                .count();

        // Kiểm tra xem có đủ số lượng thành viên không
        if (activeCrewCount < request.getNumberOfPeople()) {
            throw new ApplicationException(ErrorConstant.INSUFFICIENT_CREW_MEMBERS);
        }

        // ====== Xử lý chọn thành viên cụ thể (nếu có) ======
        Set<CrewDanceGroup> selectedCrews = new LinkedHashSet<>();
        if (request.getCrewId() != null && !request.getCrewId().isEmpty()) {
            // Validate số lượng crew được chọn phải bằng với numberOfPeople
            if (request.getCrewId().size() != request.getNumberOfPeople()) {
                throw new ApplicationException(ErrorConstant.INSUFFICIENT_CREW_MEMBERS);
            }

            // Validate và lấy các crew members được chọn
            for (CrewDanceGroup crewRequest : request.getCrewId()) {
                if (crewRequest.getId() == null) {
                    throw new ApplicationException(ErrorConstant.ID_NOT_NULL);
                }
                CrewDanceGroup crew = crewDanceGroupRepository
                        .findById(crewRequest.getId())
                        .orElseThrow(() -> new ApplicationException(ErrorConstant.DANCER_NOT_FOUND));

                // Kiểm tra crew này thuộc về dancer này
                if (!crew.getDancer().getId().equals(dancer.getId())) {
                    throw new ApplicationException(ErrorConstant.ACCESS_DENIED_);
                }

                // Kiểm tra crew này đang active
                if (!crew.getStatus().getStatusName().equals(StatusEnum.DANCE_CREW_ACTIVE.getName())) {
                    throw new ApplicationException(ErrorConstant.INSUFFICIENT_CREW_MEMBERS);
                }

                selectedCrews.add(crew);
            }
        } else {
            // Nếu không chọn cụ thể, ưu tiên member không có booking trùng lịch
            List<CrewDanceGroup> allActiveCrews = dancer.getCrewDanceGroups().stream()
                    .filter(crew -> crew.getStatus().getStatusName().equals(StatusEnum.DANCE_CREW_ACTIVE.getName()))
                    .collect(java.util.stream.Collectors.toList());

            // Phân loại: member rảnh vs member có booking trùng lịch
            List<CrewDanceGroup> availableCrews = new ArrayList<>();
            List<CrewDanceGroup> busyCrews = new ArrayList<>();

            for (CrewDanceGroup crew : allActiveCrews) {
                // Kiểm tra member có booking trùng lịch không
                List<Booking> crewBookings = bookingRepository
                        .findByUserId(dancer.getUser().getId())
                        .stream()
                        .filter(b ->
                                b.getDancer() != null && b.getDancer().getId().equals(dancer.getId()))
                        .filter(b -> b.getCrewDanceGroups() != null
                                && b.getCrewDanceGroups().stream()
                                        .anyMatch(c -> (c.getOriginalCrew() != null
                                                        && c.getOriginalCrew()
                                                                .getId()
                                                                .equals(crew.getId()))
                                                || (c.getOriginalCrew() == null
                                                        && c.getDancerName().equals(crew.getDancerName())
                                                        && c.getDancer()
                                                                .getId()
                                                                .equals(crew.getDancer()
                                                                        .getId()))))
                        .filter(b -> StatusEnum.BOOKING_ACTIVATE
                                        .getName()
                                        .equals(b.getStatus().getStatusName())
                                || StatusEnum.BOOKING_IN_PROGRESS
                                        .getName()
                                        .equals(b.getStatus().getStatusName())
                                || StatusEnum.BOOKING_WORK_DONE
                                        .getName()
                                        .equals(b.getStatus().getStatusName()))
                        .toList();

                boolean hasConflict = false;
                for (Booking existingBooking : crewBookings) {
                    if (existingBooking.getStartTime() != null && existingBooking.getEndTime() != null) {
                        boolean timeOverlap = (startInstant.isBefore(existingBooking.getEndTime())
                                && endInstant.isAfter(existingBooking.getStartTime()));
                        if (timeOverlap) {
                            hasConflict = true;
                            break;
                        }
                    }
                }

                if (hasConflict) {
                    busyCrews.add(crew);
                } else {
                    availableCrews.add(crew);
                }
            }

            // Ưu tiên chọn member rảnh trước, nếu không đủ thì mới chọn member có booking
            if (availableCrews.size() >= request.getNumberOfPeople()) {
                selectedCrews = availableCrews.stream()
                        .limit(request.getNumberOfPeople())
                        .collect(java.util.stream.Collectors.toCollection(LinkedHashSet::new));
            } else {
                // Lấy tất cả member rảnh + member bận cho đủ số lượng
                selectedCrews = new LinkedHashSet<>(availableCrews);
                int remaining = request.getNumberOfPeople() - availableCrews.size();
                busyCrews.stream().limit(remaining).forEach(selectedCrews::add);
            }
        }

        // ====== Validation: Kiểm tra lịch trình không trùng cho Crew Members ======
        // Dancer được phép có lịch diễn trùng ngày, nhưng Crew Members KHÔNG được trùng
        // Kiểm tra từng crew member có lịch trùng không
        for (CrewDanceGroup crew : selectedCrews) {
            // Lấy tất cả bookings của crew member này (qua dancer)
            List<Booking> crewBookings = bookingRepository
                    .findByUserId(dancer.getUser().getId())
                    .stream()
                    .filter(b -> b.getDancer() != null && b.getDancer().getId().equals(dancer.getId()))
                    .filter(b -> b.getCrewDanceGroups() != null
                            && b.getCrewDanceGroups().stream()
                                    .anyMatch(c -> (c.getOriginalCrew() != null
                                                    && c.getOriginalCrew()
                                                            .getId()
                                                            .equals(crew.getId()))
                                            || (c.getOriginalCrew() == null
                                                    && c.getDancerName().equals(crew.getDancerName())
                                                    && c.getDancer()
                                                            .getId()
                                                            .equals(crew.getDancer()
                                                                    .getId()))))
                    .filter(b -> StatusEnum.BOOKING_ACTIVATE
                                    .getName()
                                    .equals(b.getStatus().getStatusName())
                            || StatusEnum.BOOKING_IN_PROGRESS
                                    .getName()
                                    .equals(b.getStatus().getStatusName())
                            || StatusEnum.BOOKING_WORK_DONE
                                    .getName()
                                    .equals(b.getStatus().getStatusName()))
                    .toList();

            // Kiểm tra trùng thời gian
            for (Booking existingBooking : crewBookings) {
                if (existingBooking.getStartTime() != null && existingBooking.getEndTime() != null) {
                    boolean timeOverlap = (startInstant.isBefore(existingBooking.getEndTime())
                            && endInstant.isAfter(existingBooking.getStartTime()));
                    if (timeOverlap) {
                        throw new ApplicationException(ErrorConstant.CREW_SCHEDULE_CONFLICT);
                    }
                }
            }
        }

        Booking booking = Booking.builder()
                .address(request.getLocation())
                .detail(request.getDetail())
                .area(area)
                .bookingDate(startInstant) // Sử dụng startInstant làm bookingDate (ngày đặt)
                .customer(user)
                .dancer(dancer)
                .status(statusHelperService.get(StatusEnum.BOOKING_PENDING))
                .previousStatus(statusHelperService.get(StatusEnum.BOOKING_PENDING))
                .startTime(startInstant) // Giờ bắt đầu show (đã kết hợp ngày + giờ)
                .endTime(endInstant) // Giờ kết thúc show (đã kết hợp ngày + giờ)
                .numberOfTeamMember(request.getNumberOfPeople())
                .build();

        // ====== Tính giá theo thời gian ======
        BigDecimal dancerPrice = dancer.getPrice() != null ? dancer.getPrice() : BigDecimal.ZERO;
        long durationMinutes =
                java.time.Duration.between(startInstant, endInstant).toMinutes();
        BigDecimal durationHours =
                BigDecimal.valueOf(durationMinutes).divide(BigDecimal.valueOf(60), 2, RoundingMode.HALF_UP);
        BigDecimal bookingTotal = dancerPrice.multiply(durationHours);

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

        // ====== Tạo CrewDanceGroup cho booking ======
        Set<CrewDanceGroup> bookingCrews = new LinkedHashSet<>();
        for (CrewDanceGroup selectedCrew : selectedCrews) {
            CrewDanceGroup bookingCrew = CrewDanceGroup.builder()
                    .booking(booking)
                    .dancerName(selectedCrew.getDancerName())
                    .sex(selectedCrew.isSex())
                    .description(selectedCrew.getDescription())
                    .status(statusHelperService.get(StatusEnum.ACTIVE))
                    .dancer(dancer)
                    .originalCrew(selectedCrew) // Link về member gốc
                    .build();
            bookingCrews.add(bookingCrew);
        }
        booking.setCrewDanceGroups(bookingCrews);

        // ====== Tính tổng tiền KHÁCH PHẢI TRẢ (đã bao gồm dịch vụ, CHƯA trừ phí nền tảng) ======
        BigDecimal totalPrice = bookingTotal.add(serviceTotal); // ví dụ: 6_000_000

        // ====== Tính platform fee (20% TRÊN TỔNG BILL KHÁCH TRẢ) ======
        BigDecimal platformFee = platformFeeService.calculatePlatformFee(totalPrice); // 1_200_000

        // ====== Tiền thực nhận của dancer sau khi trừ phí nền tảng (80%) ======
        BigDecimal providerAmount = totalPrice.subtract(platformFee); // 4_800_000

        // ====== Gán giá vào booking ======
        booking.setPrice(totalPrice); // Tổng bill khách trả
        booking.setBasePrice(providerAmount); // Tiền công net trả cho dancer
        booking.setPlatformFee(platformFee); // Phí nền tảng

        // ====== Kiểm tra số dư ví (so với tổng bill khách phải trả) ======
        if (user.getWallet().getBalance().compareTo(totalPrice) < 0) {
            throw new ApplicationException(ErrorConstant.INSUFFICIENT_BALLANCE);
        }

        // ====== Trừ tiền từ ví (tổng bill khách phải trả, đã bao gồm phí nền tảng) ======
        booking.getCustomer()
                .getWallet()
                .setBalance(user.getWallet().getBalance().subtract(totalPrice));

        // ====== Tạo WalletTransaction ======
        Status successStatus = statusHelperService.get(StatusEnum.WALLET_STATUS_BOOKING_HOLDING);
        WalletTransaction holdTransaction = WalletTransaction.builder()
                .wallet(user.getWallet())
                .booking(booking)
                .type(WalletTransactionType.HOLDING)
                .amount(totalPrice)
                .description("Giữ tiền đơn hàng dancer (tổng bill đã bao gồm platform fee)")
                .status(successStatus)
                .build();
        booking.getCustomer().getWallet().getTransactions().add(holdTransaction);

        // ====== Tạo BookingTransaction ======
        BookingTransaction bookingTransaction = BookingTransaction.builder()
                .booking(booking)
                .price(totalPrice)
                .type("Đơn hàng đã thanh toán tiền đang chờ xác nhận của dancer")
                .status(statusHelperService.get(StatusEnum.BOOKING_TRANSACTION_PENDING))
                .build();
        booking.getBookingTransactions().add(bookingTransaction);

        // ====== Lưu booking ======
        Booking saved = bookingRepository.save(booking);

        // ====== Convert sang response ======
        String targetUserUUID = booking.getDancer().getUser().getUserUUID();
        applicationEventPublisher.publishEvent(new NotificationEvent(
                this,
                targetUserUUID,
                NEW_BOOKING,
                NotificationMapper.customerCreateNewBookingForDancer(booking.getId(), targetUserUUID)));
        return DancerBookingCreateResponse.convert(saved);
    }

    @Override
    public List<BookingResponse> getAllBooking(Long bookingId) {
        List<Booking> bookings = bookingRepository.findAllBookingsWithDetails();
        if (bookingId != null) {
            bookings =
                    bookings.stream().filter(bf -> bf.getId().equals(bookingId)).toList();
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
                .orElseThrow(() -> new ApplicationException(ErrorConstant.AREA_NOT_FOUND));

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

        // ====== TÍNH TỔNG TIỀN KHÁCH PHẢI TRẢ (đã bao gồm dịch vụ, CHƯA trừ phí nền tảng) ======
        BigDecimal totalPrice = trainingTotal.add(serviceTotal); // ví dụ: 6_000_000

        // ====== TÍNH PLATFORM FEE (20% TRÊN TỔNG BILL KHÁCH TRẢ) ======
        BigDecimal platformFee = platformFeeService.calculatePlatformFee(totalPrice); // 1_200_000

        // ====== TIỀN THỰC NHẬN CỦA CHOREOGRAPHER SAU KHI TRỪ PHÍ NỀN TẢNG (80%) ======
        BigDecimal providerAmount = totalPrice.subtract(platformFee); // 4_800_000

        // ====== Gán giá vào booking ======
        booking.setPrice(totalPrice); // Tổng bill khách trả
        booking.setBasePrice(providerAmount); // Tiền công net trả cho choreographer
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
                .type("Đơn hàng đã thanh toán tiên đang chờ xác nhận của biên đạo")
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
        return BookingResponse.convert(saved);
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

        booking.setBookingDate(null);

        bookingRepository.save(booking);

        Set<TrainingSessionResponse> trainingSessionResponses = new LinkedHashSet<>();
        if (booking.getTrainingSessions() != null
                && !booking.getTrainingSessions().isEmpty()) {
            for (TrainingSession session : booking.getTrainingSessions()) {
                trainingSessionResponses.add(TrainingSessionResponse.builder()
                        .id(session.getId())
                        .scheduledTime(session.getScheduledTime())
                        .durationMinutes(session.getDurationMinutes())
                        .endTime(session.getScheduledTime().plusMinutes(session.getDurationMinutes()))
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
    public Booking getBookingById(Long bookingId) {
        return bookingRepository
                .findById(bookingId)
                .orElseThrow(() -> new ApplicationException(ErrorConstant.BOOKING_NOT_FOUND));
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

            for (TrainingSessionRequest req : sortedRequests) {
                if (req.getScheduledTime().isBefore(LocalDateTime.now().plusHours(48))) {
                    throw new ApplicationException(ErrorConstant.TRAINING_SESSION_TOO_SOON);
                }
                BigDecimal durationHours = BigDecimal.valueOf(req.getDurationMinutes())
                        .divide(BigDecimal.valueOf(60), 2, RoundingMode.HALF_UP);
                trainingTotal = trainingTotal.add(choreography.getPrice().multiply(durationHours));
                TrainingSessionResponse session = TrainingSessionResponse.builder()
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
                ExtraServiceResponse service = ExtraServiceResponse.builder()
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
        totalPriceResponse.setBasePrice(
                trainingTotal.subtract(serviceTotal)); // Base price = training total - extra services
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

        // Convert LocalDateTime sang Instant
        Instant startInstant =
                startDateTime.atZone(java.time.ZoneId.systemDefault()).toInstant();
        Instant endInstant =
                endDateTime.atZone(java.time.ZoneId.systemDefault()).toInstant();

        // Tính giá theo thời gian
        BigDecimal dancerPrice = dancer.getPrice() != null ? dancer.getPrice() : BigDecimal.ZERO;
        long durationMinutes =
                java.time.Duration.between(startInstant, endInstant).toMinutes();
        BigDecimal durationHours =
                BigDecimal.valueOf(durationMinutes).divide(BigDecimal.valueOf(60), 2, RoundingMode.HALF_UP);
        BigDecimal bookingTotal = dancerPrice.multiply(durationHours);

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

        // Tổng giá
        bookingTotal = bookingTotal.add(serviceTotal);

        TotalPriceResponse totalPriceResponse = new TotalPriceResponse();
        totalPriceResponse.setTotalPrice(bookingTotal);
        totalPriceResponse.setPricePerHour(dancerPrice);
        totalPriceResponse.setDurationHours(durationHours);
        totalPriceResponse.setBasePrice(dancerPrice.multiply(durationHours));
        totalPriceResponse.setExtraServicesTotal(serviceTotal);
        totalPriceResponse.setExtraServices(extraServices);

        return totalPriceResponse;
    }

    @Override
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

        // Validate rating không được null (đã được validate ở DTO level)
        if (request.getRating() == null) {
            throw new ApplicationException(ErrorConstant.RATING_REQUIRED);
        }

        if (openAIService.containsInappropriateContent(request.getComment())) {
            throw new ApplicationException(ErrorConstant.INAPPROPRIATE_CONTENT);
        }
        // Tạo hoặc cập nhật BookingFeedback
        BookingFeedback feedback = booking.getBookingFeedbacks().stream()
                .filter(bf -> bf.getFromUser().getId().equals(customer.getId()))
                .findFirst()
                .orElse(null);
        if (feedback == null) {
            // Tạo mới feedback
            User dancerUser = booking.getDancer() != null ? booking.getDancer().getUser() : null;
            if (dancerUser == null) {
                throw new ApplicationException(ErrorConstant.DANCER_NOT_FOUND);
            }

            feedback = BookingFeedback.builder()
                    .booking(booking)
                    .fromUser(customer)
                    .toUser(dancerUser)
                    .rating(request.getRating())
                    .comment(request.getComment())
                    .status(statusHelperService.get(StatusEnum.BOOKING_FEEDBACK_VISIBLE))
                    .build();

            booking.getBookingFeedbacks().add(feedback);
        } else {
            // Cập nhật feedback hiện có
            feedback.setRating(request.getRating());
            feedback.setComment(request.getComment());
        }

        // Chuyển trạng thái booking thành COMPLETE
        Status completeStatus = statusHelperService.get(StatusEnum.BOOKING_COMPLETE);
        booking.setStatus(completeStatus);

        // ====== Xử lý chuyển tiền khi booking hoàn thành ======
        if (booking.getDancer() != null && booking.getPrice() != null) {
            // Dancer booking
            processPaymentToDancer(booking);
        } else if (booking.getChoreography() != null && booking.getPrice() != null) {
            // Choreographer booking
            processPaymentToChoreographer(booking);
        }

        // Lưu booking (cascade sẽ lưu feedback)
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
                .rating(request.getRating())
                .comment(request.getComment())
                .message("Xác nhận hoàn thành booking thành công")
                .build();
    }

    /**
     * Xử lý chuyển tiền cho dancer khi booking hoàn thành
     * - Tách tiền thành 2 phần: basePrice (tiền công) và platformFee (phí nền tảng)
     * - Chuyển basePrice vào ví dancer
     * - Chuyển platformFee vào ví nền tảng (platform wallet)
     * - Tìm WalletTransaction HOLDING ban đầu và cập nhật status
     * - Tạo WalletTransaction PAYMENT cho dancer và platform
     * - Cập nhật BookingTransaction status thành SUCCESS
     */
    private void processPaymentToDancer(Booking booking) {
        // Lấy dancer và wallet của dancer
        Dancer dancer = booking.getDancer();
        User dancerUser = dancer.getUser();
        Wallet dancerWallet = dancerUser.getWallet();

        if (dancerWallet == null) {
            log.warn("Dancer wallet not found for booking ID: {}", booking.getId());
            return;
        }

        // Tách tiền thành 2 phần: basePrice (tiền công) và platformFee (phí nền tảng)
        BigDecimal basePrice = booking.getBasePrice();
        BigDecimal platformFee = booking.getPlatformFee();

        // Validate
        if (basePrice == null || basePrice.compareTo(BigDecimal.ZERO) <= 0) {
            log.warn("Base price is invalid for booking ID: {}", booking.getId());
            return;
        }
        if (platformFee == null) {
            platformFee = BigDecimal.ZERO;
        }

        // Tìm WalletTransaction HOLDING ban đầu của booking này
        WalletTransaction holdingTransaction = booking.getCustomer().getWallet().getTransactions().stream()
                .filter(tx -> tx.getBooking() != null
                        && tx.getBooking().getId().equals(booking.getId())
                        && tx.getType() == WalletTransactionType.HOLDING)
                .findFirst()
                .orElse(null);

        // Cập nhật trạng thái của WalletTransaction HOLDING thành PAYED (nếu tìm thấy)
        if (holdingTransaction != null) {
            Status payedStatus = statusHelperService.get(StatusEnum.WALLET_STATUS_BOOKING_PAYED);
            holdingTransaction.setStatus(payedStatus);
        }

        // ====== PHẦN 1: Chuyển basePrice vào ví dancer ======
        BigDecimal currentDancerBalance =
                dancerWallet.getBalance() != null ? dancerWallet.getBalance() : BigDecimal.ZERO;
        dancerWallet.setBalance(currentDancerBalance.add(basePrice));
        walletRepository.save(dancerWallet);

        // Tạo WalletTransaction PAYMENT cho dancer (ghi nhận tiền công nhận được)
        Status paymentSuccessStatus = statusHelperService.get(StatusEnum.TRANSACTION_PAID);
        WalletTransaction dancerPaymentTransaction = WalletTransaction.builder()
                .wallet(dancerWallet)
                .booking(booking)
                .type(WalletTransactionType.PAYMENT)
                .amount(basePrice)
                .description("Thanh toán tiền công cho booking #" + booking.getId() + " đã hoàn thành")
                .status(paymentSuccessStatus)
                .build();

        dancerWallet.getTransactions().add(dancerPaymentTransaction);
        walletTransactionRepository.save(dancerPaymentTransaction);

        // ====== PHẦN 2: Chuyển platformFee vào ví nền tảng ======
        if (platformFee.compareTo(BigDecimal.ZERO) > 0) {
            PlatformWallet platformWallet = platformFeeService.getPlatformWallet();
            BigDecimal currentPlatformBalance =
                    platformWallet.getBalance() != null ? platformWallet.getBalance() : BigDecimal.ZERO;
            platformWallet.setBalance(currentPlatformBalance.add(platformFee));
            platformWalletRepository.save(platformWallet);

            // Tạo WalletTransaction DEPOSIT cho platform wallet
            WalletTransaction platformTransaction = WalletTransaction.builder()
                    .platformWallet(platformWallet)
                    .booking(booking)
                    .type(WalletTransactionType.DEPOSIT)
                    .amount(platformFee)
                    .description("Platform fee từ booking #" + booking.getId() + " (dancer)")
                    .status(paymentSuccessStatus)
                    .build();

            walletTransactionRepository.save(platformTransaction);
        }

        // Cập nhật BookingTransaction status thành SUCCESS
        BookingTransaction bookingTransaction = booking.getBookingTransactions().stream()
                .filter(bt -> StatusEnum.BOOKING_TRANSACTION_PENDING
                        .getName()
                        .equals(bt.getStatus().getStatusName()))
                .findFirst()
                .orElse(null);

        if (bookingTransaction != null) {
            Status transactionSuccessStatus = statusHelperService.get(StatusEnum.BOOKING_TRANSACTION_SUCCESS);
            bookingTransaction.setStatus(transactionSuccessStatus);
            bookingTransaction.setType("Đơn hàng đã thanh toán thành công cho dancer");
        }

    }

    /**
     * Xử lý chuyển tiền cho choreographer khi booking hoàn thành
     * - Tách tiền thành 2 phần: basePrice (tiền công) và platformFee (phí nền tảng)
     * - Chuyển basePrice vào ví choreographer
     * - Chuyển platformFee vào ví nền tảng (platform wallet)
     * - Tìm WalletTransaction HOLDING ban đầu và cập nhật status
     * - Tạo WalletTransaction PAYMENT cho choreographer và platform
     * - Cập nhật BookingTransaction status thành SUCCESS
     */
    private void processPaymentToChoreographer(Booking booking) {
        // Lấy choreographer và wallet của choreographer
        Choreography choreography = booking.getChoreography();
        if (choreography == null) {
            log.warn("Choreography not found for booking ID: {}", booking.getId());
            return;
        }

        User choreographerUser = choreography.getUser();
        Wallet choreographerWallet = choreographerUser.getWallet();

        if (choreographerWallet == null) {
            log.warn("Choreographer wallet not found for booking ID: {}", booking.getId());
            return;
        }

        // Tách tiền thành 2 phần: basePrice (tiền công) và platformFee (phí nền tảng)
        BigDecimal basePrice = booking.getBasePrice();
        BigDecimal platformFee = booking.getPlatformFee();

        // Validate
        if (basePrice == null || basePrice.compareTo(BigDecimal.ZERO) <= 0) {
            log.warn("Base price is invalid for booking ID: {}", booking.getId());
            return;
        }
        if (platformFee == null) {
            platformFee = BigDecimal.ZERO;
        }

        // Tìm WalletTransaction HOLDING ban đầu của booking này
        WalletTransaction holdingTransaction = booking.getCustomer().getWallet().getTransactions().stream()
                .filter(tx -> tx.getBooking() != null
                        && tx.getBooking().getId().equals(booking.getId())
                        && tx.getType() == WalletTransactionType.HOLDING)
                .findFirst()
                .orElse(null);

        // Cập nhật trạng thái của WalletTransaction HOLDING thành PAYED (nếu tìm thấy)
        if (holdingTransaction != null) {
            Status payedStatus = statusHelperService.get(StatusEnum.WALLET_STATUS_BOOKING_PAYED);
            holdingTransaction.setStatus(payedStatus);
        }

        // ====== PHẦN 1: Chuyển basePrice vào ví choreographer ======
        BigDecimal currentChoreographerBalance =
                choreographerWallet.getBalance() != null ? choreographerWallet.getBalance() : BigDecimal.ZERO;
        choreographerWallet.setBalance(currentChoreographerBalance.add(basePrice));
        walletRepository.save(choreographerWallet);

        // Tạo WalletTransaction PAYMENT cho choreographer (ghi nhận tiền công nhận được)
        Status paymentSuccessStatus = statusHelperService.get(StatusEnum.TRANSACTION_PAID);
        WalletTransaction choreographerPaymentTransaction = WalletTransaction.builder()
                .wallet(choreographerWallet)
                .booking(booking)
                .type(WalletTransactionType.PAYMENT)
                .amount(basePrice)
                .description("Thanh toán tiền công cho booking #" + booking.getId() + " đã hoàn thành")
                .status(paymentSuccessStatus)
                .build();

        choreographerWallet.getTransactions().add(choreographerPaymentTransaction);
        walletTransactionRepository.save(choreographerPaymentTransaction);

        // ====== PHẦN 2: Chuyển platformFee vào ví nền tảng ======
        if (platformFee.compareTo(BigDecimal.ZERO) > 0) {
            PlatformWallet platformWallet = platformFeeService.getPlatformWallet();
            BigDecimal currentPlatformBalance =
                    platformWallet.getBalance() != null ? platformWallet.getBalance() : BigDecimal.ZERO;
            platformWallet.setBalance(currentPlatformBalance.add(platformFee));
            platformWalletRepository.save(platformWallet);

            // Tạo WalletTransaction DEPOSIT cho platform wallet
            WalletTransaction platformTransaction = WalletTransaction.builder()
                    .platformWallet(platformWallet)
                    .booking(booking)
                    .type(WalletTransactionType.DEPOSIT)
                    .amount(platformFee)
                    .description("Platform fee từ booking #" + booking.getId() + " (choreographer)")
                    .status(paymentSuccessStatus)
                    .build();

            walletTransactionRepository.save(platformTransaction);
        }

        // Cập nhật BookingTransaction status thành SUCCESS
        BookingTransaction bookingTransaction = booking.getBookingTransactions().stream()
                .filter(bt -> StatusEnum.BOOKING_TRANSACTION_PENDING
                        .getName()
                        .equals(bt.getStatus().getStatusName()))
                .findFirst()
                .orElse(null);

        if (bookingTransaction != null) {
            Status transactionSuccessStatus = statusHelperService.get(StatusEnum.BOOKING_TRANSACTION_SUCCESS);
            bookingTransaction.setStatus(transactionSuccessStatus);
            bookingTransaction.setType("Đơn hàng đã thanh toán thành công cho choreographer");
        }

    }
}
