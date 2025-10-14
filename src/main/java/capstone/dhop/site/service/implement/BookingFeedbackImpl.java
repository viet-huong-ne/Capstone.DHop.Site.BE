package capstone.dhop.site.service.implement;

import capstone.dhop.site.constant.StatusConstant;
import capstone.dhop.site.dto.request.booking.BookingFeedbackRequest;
import capstone.dhop.site.dto.request.booking.UpdateBookingFeedbackRequest;
import capstone.dhop.site.dto.response.booking.BookingFeedbackResponse;
import capstone.dhop.site.exception.ApplicationException;
import capstone.dhop.site.exception.ErrorConstant;
import capstone.dhop.site.model.Booking;
import capstone.dhop.site.model.BookingFeedback;
import capstone.dhop.site.model.User;
import capstone.dhop.site.model.enums.StatusEnum;
import capstone.dhop.site.repository.BookingFeedbackRepository;
import capstone.dhop.site.repository.BookingRepository;
import capstone.dhop.site.repository.UserRepository;
import capstone.dhop.site.service.interfaces.BookingFeedbackService;
import capstone.dhop.site.service.interfaces.StatusHelperService;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.modelmapper.ModelMapper;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
@Slf4j(topic = "Booking Feedback Service")
public class BookingFeedbackImpl implements BookingFeedbackService {
    private final BookingFeedbackRepository bookingFeedbackRepository;
    private final UserRepository userRepository;
    private final BookingRepository bookingRepository;
    private final ModelMapper modelMapper;
    private final StatusHelperService statusHelperService;

    @Override
    public ArrayList<BookingFeedbackResponse> getAllBookingFeedback(Long bookingId) {
        List<BookingFeedback> bookingFeedbacks = bookingFeedbackRepository.findAll();
        if (bookingId != null) {
            bookingFeedbacks = bookingFeedbacks.stream()
                    .filter(bf -> bf.getBooking().getId().equals(bookingId)) // so sánh bookingId
                    .collect(Collectors.toList());
        }
        ArrayList<BookingFeedbackResponse> responses = new ArrayList<>();
        for (BookingFeedback bookingFeedback : bookingFeedbacks) {
            BookingFeedbackResponse bookingFeedbackResponse =
                    modelMapper.map(bookingFeedback, BookingFeedbackResponse.class);
            responses.add(bookingFeedbackResponse);
        }
        return responses;
    }

    @Override
    public BookingFeedbackResponse getBookingFeedbackByBookingId(Long id) {
        Booking booking = bookingRepository
                .findById(id)
                .orElseThrow(() -> new ApplicationException(ErrorConstant.BOOKING_NOT_FOUND));

        if (!booking.getBookingStatus().equals(StatusConstant.BookingTransaction.SUCCESS)) {
            throw new ApplicationException(ErrorConstant.BOOKING_CANT_NOT_FEEDBACK);
        }

        BookingFeedback feedback = bookingFeedbackRepository.findAll().stream()
                .filter(bf -> bf.getBooking().getId().equals(id))
                .findFirst()
                .orElseThrow(() -> new ApplicationException(ErrorConstant.BOOKING_FEEDBACK));

        return modelMapper.map(feedback, BookingFeedbackResponse.class);
    }

    @Override
    public BookingFeedbackResponse addFeedback(BookingFeedbackRequest model) {
        BookingFeedback bookingFeedback = modelMapper.map(model, BookingFeedback.class);
        User fromUser = userRepository
                .findById(model.getFromUserId())
                .orElseThrow(() -> new ApplicationException(ErrorConstant.USER_NOT_FOUND));
        User toUser = userRepository
                .findById(model.getToUserId())
                .orElseThrow(() -> new ApplicationException(ErrorConstant.USER_NOT_FOUND));
        Booking booking = bookingRepository
                .findById(model.getBookingId())
                .orElseThrow(() -> new ApplicationException(ErrorConstant.BOOKING_NOT_FOUND));
        if (!fromUser.equals(booking.getCustomer())) {
            throw new ApplicationException(ErrorConstant.NO_RIGHT_COMMENT);
        }

        if (!booking.getBookingStatus().equals(StatusConstant.BookingTransaction.SUCCESS)) {
            throw new ApplicationException(ErrorConstant.BOOKING_CANT_NOT_FEEDBACK);
        }

        bookingFeedback.setFromUser(fromUser);
        bookingFeedback.setToUser(toUser);
        bookingFeedback.setBooking(booking);
        bookingFeedback.setStatus(statusHelperService.get(StatusEnum.BOOKING_FEEDBACK_VISIBLE));
        bookingFeedback = bookingFeedbackRepository.save(bookingFeedback);
        return modelMapper.map(bookingFeedback, BookingFeedbackResponse.class);
    }

    @Override
    public BookingFeedbackResponse updateFeedback(UpdateBookingFeedbackRequest model) {

        BookingFeedback bookingFeedback = bookingFeedbackRepository
                .findById(model.getId())
                .orElseThrow(() -> new ApplicationException(ErrorConstant.BOOKING_FEEDBACK_NOT_FOUND));

        Booking booking = bookingFeedback.getBooking();

        if (model.getBookingId() != null) {
            booking = bookingRepository
                    .findById(model.getBookingId())
                    .orElseThrow(() -> new ApplicationException(ErrorConstant.BOOKING_NOT_FOUND));
            bookingFeedback.setBooking(booking);
        }

        if (!StatusConstant.BookingTransaction.SUCCESS.equals(booking.getBookingStatus())) {
            throw new ApplicationException(ErrorConstant.BOOKING_CANT_NOT_FEEDBACK);
        }

        if (model.getComment() != null && !model.getComment().isBlank()) {
            bookingFeedback.setComment(model.getComment().trim());
        }

        if (model.getRating() != null) {
            bookingFeedback.setRating(model.getRating());
        }

        if (model.getFromUserId() != null) {
            User fromUser = userRepository
                    .findById(model.getFromUserId())
                    .orElseThrow(() -> new ApplicationException(ErrorConstant.USER_NOT_FOUND));

            if (!fromUser.equals(booking.getCustomer())) {
                throw new ApplicationException(ErrorConstant.NO_RIGHT_COMMENT);
            }
            bookingFeedback.setFromUser(fromUser);
        }

        if (model.getToUserId() != null) {
            User toUser = userRepository
                    .findById(model.getToUserId())
                    .orElseThrow(() -> new ApplicationException(ErrorConstant.USER_NOT_FOUND));
            bookingFeedback.setToUser(toUser);
        }

        bookingFeedback = bookingFeedbackRepository.save(bookingFeedback);

        return modelMapper.map(bookingFeedback, BookingFeedbackResponse.class);
    }

    @Override
    public void deleteFeedback(Long id) {
        BookingFeedback bookingFeedback = bookingFeedbackRepository
                .findById(id)
                .orElseThrow(() -> new ApplicationException(ErrorConstant.BOOKING_NOT_FOUND));
        bookingFeedbackRepository.delete(bookingFeedback);
    }


}
