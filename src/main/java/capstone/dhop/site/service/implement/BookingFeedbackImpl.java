package capstone.dhop.site.service.implement;

import capstone.dhop.site.dto.request.booking.BookingFeedbackRequest;
import capstone.dhop.site.dto.request.booking.UpdateBookingFeedbackRequest;
import capstone.dhop.site.dto.response.booking.BookingFeedbackResponse;
import capstone.dhop.site.exception.ApplicationException;
import capstone.dhop.site.exception.ErrorConstant;
import capstone.dhop.site.mapper.BookingFeedBackMapper;
import capstone.dhop.site.model.Booking;
import capstone.dhop.site.model.BookingFeedback;
import capstone.dhop.site.model.User;
import capstone.dhop.site.model.enums.StatusEnum;
import capstone.dhop.site.repository.BookingFeedbackRepository;
import capstone.dhop.site.service.interfaces.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
@RequiredArgsConstructor
@Slf4j(topic = "Booking Feedback Service")
class BookingFeedbackImpl implements BookingFeedbackService {
    private final BookingFeedbackRepository bookingFeedbackRepository;
    private final StatusHelperService statusHelperService;
    private final AuthService authService;
    private final UserService userService;
    private final BookingService bookingService;

    @Override
    public List<BookingFeedbackResponse> getAllBookingFeedback(Long bookingId) {
        return bookingFeedbackRepository.findAllByBooking(bookingId);
    }

    @Override
    public BookingFeedbackResponse addFeedback(BookingFeedbackRequest request) {

        User currentUser = authService.getCurrentUser();

        User toUser = userService.getUserById(request.getToUserId());

        Booking booking = bookingService.getBookingById(request.getBookingId());

        if (!currentUser.equals(booking.getCustomer())) {
            throw new ApplicationException(ErrorConstant.NO_RIGHT_COMMENT);
        }

        BookingFeedback bookingFeedback = BookingFeedback.builder()
                .fromUser(currentUser)
                .toUser(toUser)
                .comment(request.getComment())
                .status(statusHelperService.get(StatusEnum.BOOKING_FEEDBACK_VISIBLE))
                .booking(booking)
                .rating(request.getRating())
                .build();

        return BookingFeedBackMapper.build(bookingFeedbackRepository.save(bookingFeedback));
    }


    @Override
    public BookingFeedbackResponse updateFeedback(UpdateBookingFeedbackRequest request) {
        User currentUser = authService.getCurrentUser();
        User toUser = userService.getUserById(request.getToUserId());
        Booking booking = bookingService.getBookingById(request.getBookingId());

        BookingFeedback bookingFeedback = bookingFeedbackRepository
                .findById(request.getId())
                .map(feedback -> {
                    feedback.setToUser(toUser);
                    feedback.setRating(request.getRating());
                    feedback.setComment(request.getComment());
                    feedback.setFromUser(currentUser);
                    feedback.setBooking(booking);
                    return bookingFeedbackRepository.save(feedback);
                })
                .orElseThrow(() -> new ApplicationException(ErrorConstant.BOOKING_FEEDBACK_NOT_FOUND));

        return BookingFeedBackMapper.build(bookingFeedback);
    }

    @Override
    public void deleteFeedback(Long id) {
        BookingFeedback bookingFeedback = bookingFeedbackRepository
                .findById(id)
                .orElseThrow(() -> new ApplicationException(ErrorConstant.BOOKING_FEEDBACK_NOT_FOUND));
        bookingFeedbackRepository.delete(bookingFeedback);
    }
}
