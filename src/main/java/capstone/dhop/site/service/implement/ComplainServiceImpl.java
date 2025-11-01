package capstone.dhop.site.service.implement;

import capstone.dhop.site.constant.StatusConstant;
import capstone.dhop.site.dto.request.complain.ComplainRequest;
import capstone.dhop.site.dto.response.complain.ComplainResponse;
import capstone.dhop.site.dto.PageResponse;
import capstone.dhop.site.exception.ApplicationException;
import capstone.dhop.site.exception.ErrorConstant;
import capstone.dhop.site.model.Booking;
import capstone.dhop.site.model.Complain;
import capstone.dhop.site.model.Status;
import capstone.dhop.site.model.User;
import capstone.dhop.site.repository.BookingRepository;
import capstone.dhop.site.repository.ComplainRepository;
import capstone.dhop.site.repository.StatusRepository;
import capstone.dhop.site.repository.UserRepository;
import capstone.dhop.site.service.interfaces.ComplainService;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;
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
public class ComplainServiceImpl implements ComplainService {

    private final BookingRepository bookingRepository;
    private final ComplainRepository complainRepository;
    private final StatusRepository statusRepository;
    private final UserRepository userRepository;

    @Override
    @Transactional
    public ComplainResponse createBookingComplains(ComplainRequest complainRequest) {
        // Lấy booking từ database
        Booking booking = bookingRepository
                .findById(complainRequest.getBookingId())
                .orElseThrow(() -> new ApplicationException(ErrorConstant.BOOKING_NOT_FOUND));

        // Kiểm tra trạng thái booking có thể complain không
        if (StatusConstant.Booking.INACTIVATE.equals(booking.getBookingStatus())
                || StatusConstant.Booking.PENDING.equals(booking.getBookingStatus())) {
            throw new ApplicationException(ErrorConstant.CAN_NOT_COMPLAIN);
        }

        // Lấy current user từ SecurityContext
        String userUUID = SecurityContextHolder.getContext().getAuthentication().getName();

        // Lấy User entity từ database bằng userUUID
        User currentUser = userRepository
                .findByUserUUID(userUUID)
                .orElseThrow(() -> new ApplicationException(ErrorConstant.USER_NOT_FOUND));

        // Lấy previous status của booking để lưu lại
        Status previousStatus = statusRepository
                .findByStatusName(booking.getBookingStatus())
                .orElseThrow(() -> new ApplicationException(ErrorConstant.STATUS_NOT_FOUND));

        // Lấy status DISPUTED để cập nhật cho booking
        Status disputedStatus = statusRepository
                .findByStatusName(StatusConstant.Booking.COMPLAIN)
                .orElseThrow(() -> new ApplicationException(ErrorConstant.STATUS_NOT_FOUND));

        // Tạo complain mới
        Complain complain = Complain.builder()
                .content(complainRequest.getContent())
                .time(Instant.now())
                .booking(booking)
                .previousStatus(previousStatus)
                .status(disputedStatus)
                .user(currentUser)
                .build();

        // Lưu complain vào database
        Complain savedComplain = complainRepository.save(complain);

        // Cập nhật trạng thái booking thành DISPUTED
        booking.setBookingStatus(StatusConstant.Booking.COMPLAIN);
        bookingRepository.save(booking);

        log.info(
                "Complain created successfully for booking ID: {} by user: {}",
                booking.getId(),
                currentUser.getUserUUID());

        // Trả về response
        return ComplainResponse.builder()
                .content(savedComplain.getContent())
                .complainPersonName(currentUser.getName())
                .complain(LocalDateTime.ofInstant(savedComplain.getTime(), ZoneId.systemDefault()))
                .build();
    }

    @Override
    @Transactional
    public ComplainResponse cancelBookingComplains(Long bookingId) {
        Booking booking = bookingRepository
                .findById(bookingId)
                .orElseThrow(() -> new ApplicationException(ErrorConstant.BOOKING_NOT_FOUND));

        Complain latestComplain = complainRepository
                .findTopByBooking_IdOrderByCreatedAtDesc(booking.getId())
                .orElseThrow(() -> new ApplicationException(ErrorConstant.COMPLAIN_NOT_FOUND));

        // revert booking status back to previous
        booking.setBookingStatus(latestComplain.getPreviousStatus().getStatusName());
        bookingRepository.save(booking);

        // set complain status to previous status too (closed without action)
        latestComplain.setStatus(latestComplain.getPreviousStatus());
        complainRepository.save(latestComplain);

        return ComplainResponse.builder()
                .content(latestComplain.getContent())
                .complainPersonName(latestComplain.getUser().getName())
                .complain(LocalDateTime.ofInstant(latestComplain.getTime(), ZoneId.systemDefault()))
                .build();
    }

    @Override
    @Transactional
    public ComplainResponse denyBookingComplains(Long bookingId) {
        Booking booking = bookingRepository
                .findById(bookingId)
                .orElseThrow(() -> new ApplicationException(ErrorConstant.BOOKING_NOT_FOUND));

        Complain latestComplain = complainRepository
                .findTopByBooking_IdOrderByCreatedAtDesc(booking.getId())
                .orElseThrow(() -> new ApplicationException(ErrorConstant.COMPLAIN_NOT_FOUND));

        // restore booking to previous status
        booking.setBookingStatus(latestComplain.getPreviousStatus().getStatusName());
        bookingRepository.save(booking);

        // set complain status to DENY
        latestComplain.setStatus(statusRepository
                .findByStatusName(StatusConstant.Complain.COMPLAIN_DENY)
                .orElseThrow(() -> new ApplicationException(ErrorConstant.STATUS_NOT_FOUND)));
        complainRepository.save(latestComplain);

        return ComplainResponse.builder()
                .content(latestComplain.getContent())
                .complainPersonName(latestComplain.getUser().getName())
                .complain(LocalDateTime.ofInstant(latestComplain.getTime(), ZoneId.systemDefault()))
                .build();
    }

    @Override
    @Transactional
    public ComplainResponse approveBookingComplains(Long bookingId) {
        Booking booking = bookingRepository
                .findById(bookingId)
                .orElseThrow(() -> new ApplicationException(ErrorConstant.BOOKING_NOT_FOUND));

        Complain latestComplain = complainRepository
                .findTopByBooking_IdOrderByCreatedAtDesc(booking.getId())
                .orElseThrow(() -> new ApplicationException(ErrorConstant.COMPLAIN_NOT_FOUND));

        // ensure booking is in COMPLAIN state
        booking.setBookingStatus(StatusConstant.Booking.COMPLAIN);
        bookingRepository.save(booking);

        // set complain status to REVIEW_PROGRESS
        latestComplain.setStatus(statusRepository
                .findByStatusName(StatusConstant.Complain.COMPLAIN_REVIEW_PROGRESS)
                .orElseThrow(() -> new ApplicationException(ErrorConstant.STATUS_NOT_FOUND)));
        complainRepository.save(latestComplain);

        return ComplainResponse.builder()
                .content(latestComplain.getContent())
                .complainPersonName(latestComplain.getUser().getName())
                .complain(LocalDateTime.ofInstant(latestComplain.getTime(), ZoneId.systemDefault()))
                .build();
    }

    @Override
    @Transactional
    public ComplainResponse completeBookingComplains(Long bookingId) {
        Booking booking = bookingRepository
                .findById(bookingId)
                .orElseThrow(() -> new ApplicationException(ErrorConstant.BOOKING_NOT_FOUND));

        Complain latestComplain = complainRepository
                .findTopByBooking_IdOrderByCreatedAtDesc(booking.getId())
                .orElseThrow(() -> new ApplicationException(ErrorConstant.COMPLAIN_NOT_FOUND));

        // move complain to COMPLETED
        latestComplain.setStatus(statusRepository
                .findByStatusName(StatusConstant.Complain.COMPLAIN_COMPLETED)
                .orElseThrow(() -> new ApplicationException(ErrorConstant.STATUS_NOT_FOUND)));
        complainRepository.save(latestComplain);

        // restore booking to previous status before COMPLAIN
        booking.setBookingStatus(latestComplain.getPreviousStatus().getStatusName());
        bookingRepository.save(booking);

        return ComplainResponse.builder()
                .content(latestComplain.getContent())
                .complainPersonName(latestComplain.getUser().getName())
                .complain(LocalDateTime.ofInstant(latestComplain.getTime(), ZoneId.systemDefault()))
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
