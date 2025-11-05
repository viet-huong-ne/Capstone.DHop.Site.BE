package capstone.dhop.site.service.implement;

import capstone.dhop.site.dto.request.complain.ComplainRequest;
import capstone.dhop.site.dto.response.complain.ComplainResponse;
import capstone.dhop.site.dto.PageResponse;
import capstone.dhop.site.exception.ApplicationException;
import capstone.dhop.site.exception.ErrorConstant;
import capstone.dhop.site.model.Booking;
import capstone.dhop.site.model.Complain;
import capstone.dhop.site.model.Status;
import capstone.dhop.site.model.User;
import capstone.dhop.site.model.enums.StatusEnum;
import capstone.dhop.site.repository.BookingRepository;
import capstone.dhop.site.repository.ComplainRepository;
import capstone.dhop.site.service.interfaces.AuthService;
import capstone.dhop.site.service.interfaces.ComplainService;
import capstone.dhop.site.service.interfaces.StatusHelperService;
import java.time.Instant;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@AllArgsConstructor
@Slf4j(topic = "Complain Service")
class ComplainServiceImpl implements ComplainService {

    private final BookingRepository bookingRepository;
    private final ComplainRepository complainRepository;
    private final StatusHelperService statusHelperService;
    private final AuthService authService;

    @Override
    @Transactional
    public ComplainResponse createBookingComplains(ComplainRequest complainRequest) {
        // Lấy booking từ database
        Booking booking = bookingRepository
                .findById(complainRequest.getBookingId())
                .orElseThrow(() -> new ApplicationException(ErrorConstant.BOOKING_NOT_FOUND));

        // Kiểm tra trạng thái booking có thể complain không
        boolean checkBookingStatus =
                statusHelperService.get(StatusEnum.BOOKING_INACTIVATE).equals(booking.getStatus())
                        || statusHelperService.get(StatusEnum.BOOKING_PENDING).equals(booking.getStatus());
        if (checkBookingStatus) {
            throw new ApplicationException(ErrorConstant.CAN_NOT_COMPLAIN);
        }

        // Lấy User entity từ database bằng userUUID
        User currentUser = authService.getCurrentUser();
        // Lấy previous status của booking để lưu lại
        Status previousStatus = booking.getStatus();
        // Lấy status DISPUTED để cập nhật cho booking
        Status newStatus = statusHelperService.get(StatusEnum.BOOKING_DISPUTED);
        // Tạo complain mới
        Complain complain = Complain.builder()
                .content(complainRequest.getContent())
                .time(Instant.now())
                .booking(booking)
                .previousStatus(previousStatus)
                .status(newStatus)
                .user(currentUser)
                .build();

        // Lưu complain vào database
        Complain savedComplain = complainRepository.save(complain);

        // Cập nhật trạng thái booking thành DISPUTED
        booking.setStatus(statusHelperService.get(StatusEnum.BOOKING_DISPUTED));
        bookingRepository.save(booking);

        log.info(
                "Complain created successfully for booking ID: {} by user: {}",
                booking.getId(),
                currentUser.getUserUUID());

        // Trả về response
        return ComplainResponse.builder()
                .content(savedComplain.getContent())
                .complainPersonName(currentUser.getName())
                .complain(savedComplain.getTime())
                .build();
    }

    @Override
    @Transactional
    public ComplainResponse cancelBookingComplains(Long bookingId) {
        Booking booking = bookingRepository
                .findById(bookingId)
                .orElseThrow(() -> new ApplicationException(ErrorConstant.BOOKING_NOT_FOUND));

        Complain complain = complainRepository
                .findComplainByBooking(booking)
                .orElseThrow(() -> new ApplicationException(ErrorConstant.COMPLAIN_NOT_FOUND));
        // revert booking status back to previous
        booking.setStatus(complain.getPreviousStatus());
        bookingRepository.save(booking);

        // set complain status to previous status too (closed without action)
        complain.setStatus(complain.getPreviousStatus());
        complainRepository.save(complain);

        return ComplainResponse.builder()
                .content(complain.getContent())
                .complainPersonName(complain.getUser().getName())
                .complain(complain.getTime())
                .build();
    }

    @Override
    @Transactional
    public ComplainResponse denyBookingComplains(Long bookingId) {
        Booking booking = bookingRepository
                .findById(bookingId)
                .orElseThrow(() -> new ApplicationException(ErrorConstant.BOOKING_NOT_FOUND));

        Complain complain = complainRepository
                .findComplainByBooking(booking)
                .orElseThrow(() -> new ApplicationException(ErrorConstant.COMPLAIN_NOT_FOUND));

        // restore booking to previous status
        booking.setStatus(complain.getPreviousStatus());
        bookingRepository.save(booking);

        // set complain status to DENY
        complain.setStatus(statusHelperService.get(StatusEnum.COMPLAIN_DENY));
        complainRepository.save(complain);

        return ComplainResponse.builder()
                .content(complain.getContent())
                .complainPersonName(complain.getUser().getName())
                .complain(complain.getTime())
                .build();
    }

    @Override
    @Transactional
    public ComplainResponse approveBookingComplains(Long bookingId) {
        Booking booking = bookingRepository
                .findById(bookingId)
                .orElseThrow(() -> new ApplicationException(ErrorConstant.BOOKING_NOT_FOUND));

        Complain complain = complainRepository
                .findComplainByBooking(booking)
                .orElseThrow(() -> new ApplicationException(ErrorConstant.COMPLAIN_NOT_FOUND));

        // ensure booking is in COMPLAIN state
        booking.setStatus(statusHelperService.get(StatusEnum.BOOKING_COMPLAIN));
        bookingRepository.save(booking);

        // set complain status to REVIEW_PROGRESS
        complain.setStatus(statusHelperService.get(StatusEnum.COMPLAIN_REVIEW_PROGRESS));
        complainRepository.save(complain);

        return ComplainResponse.builder()
                .content(complain.getContent())
                .complainPersonName(complain.getUser().getName())
                .complain(complain.getTime())
                .build();
    }

    @Override
    @Transactional
    public ComplainResponse completeBookingComplains(Long bookingId) {
        Booking booking = bookingRepository
                .findById(bookingId)
                .orElseThrow(() -> new ApplicationException(ErrorConstant.BOOKING_NOT_FOUND));

        Complain complain = complainRepository
                .findComplainByBooking(booking)
                .orElseThrow(() -> new ApplicationException(ErrorConstant.COMPLAIN_NOT_FOUND));

        // move complain to COMPLETED
        complain.setStatus(statusHelperService.get(StatusEnum.COMPLAIN_COMPLEETED));
        complainRepository.save(complain);

        // restore booking to previous status before COMPLAIN
        booking.setStatus(complain.getPreviousStatus());
        bookingRepository.save(booking);

        return ComplainResponse.builder()
                .content(complain.getContent())
                .complainPersonName(complain.getUser().getName())
                .complain(complain.getTime())
                .build();
    }

    @Override
    @Transactional(readOnly = true)
    public PageResponse<java.util.List<ComplainResponse>> listComplaints(Integer pageNo, Integer pageSize, String statusName) {
        int safePageNo = pageNo == null || pageNo < 0 ? 0 : pageNo;
        int safePageSize = pageSize == null || pageSize <= 0 ? 20 : pageSize;
        Pageable pageable = PageRequest.of(safePageNo, safePageSize);

        Page<Complain> page = (statusName == null || statusName.isBlank())
                ? complainRepository.findAll(pageable)
                : complainRepository.findAllByStatus_StatusName(statusName, pageable);

        PageResponse<java.util.List<ComplainResponse>> response = PageResponse.of(
                safePageNo,
                safePageSize,
                page.map(c -> ComplainResponse.builder()
                        .content(c.getContent())
                        .complainPersonName(c.getUser().getName())
                        .statusName(c.getStatus().getStatusName())
                        .complain(LocalDateTime.ofInstant(c.getTime(), ZoneId.systemDefault()))
                        .build()));
        return response;
    }
}
