package capstone.dhop.site.service.implement;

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
import capstone.dhop.site.service.interfaces.AuthService;
import capstone.dhop.site.service.interfaces.BookingFeedbackService;
import capstone.dhop.site.service.interfaces.OpenAIService;
import capstone.dhop.site.service.interfaces.StatusHelperService;
import java.util.ArrayList;
import java.util.List;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.modelmapper.ModelMapper;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
@Slf4j(topic = "Booking Feedback Service")
class BookingFeedbackImpl implements BookingFeedbackService {
    private final BookingFeedbackRepository bookingFeedbackRepository;
    private final UserRepository userRepository;
    private final AuthService authService;
    private final BookingRepository bookingRepository;
    private final ModelMapper modelMapper;
    private final StatusHelperService statusHelperService;
    private final OpenAIService openAIService;

    @Override
    public List<BookingFeedbackResponse> getAllBookingFeedback(Long bookingId) {
        List<BookingFeedback> feedbacks;

        if (bookingId != null) {
            Booking booking = bookingRepository
                    .findBookingById(bookingId)
                    .orElseThrow(() -> new ApplicationException(ErrorConstant.BOOKING_NOT_FOUND));

            feedbacks = booking.getBookingFeedbacks().stream().toList();
        } else {
            feedbacks = bookingFeedbackRepository.findAll();
        }

        ArrayList<BookingFeedbackResponse> responses = new ArrayList<>();

        for (BookingFeedback bookingFeedback : feedbacks) {
            boolean inappropriateContent = openAIService.containsInappropriateContent(bookingFeedback.getComment());

            if (!inappropriateContent) {
                BookingFeedbackResponse bookingFeedbackResponse =
                        modelMapper.map(bookingFeedback, BookingFeedbackResponse.class);

                responses.add(bookingFeedbackResponse);
            }
        }

        return responses;
    }

    @Override
    public BookingFeedbackResponse addFeedback(BookingFeedbackRequest model) {
        if (openAIService.containsInappropriateContent(model.getComment())) {
            throw new ApplicationException(ErrorConstant.INAPPROPRIATE_CONTENT);
        }
        BookingFeedback bookingFeedback = modelMapper.map(model, BookingFeedback.class);
        User fromUser = authService.getCurrentUser();
        Booking booking = bookingRepository
                .findBookingById(model.getBookingId())
                .orElseThrow(() -> new ApplicationException(ErrorConstant.BOOKING_NOT_FOUND));

        // Chỉ cho phép feedback khi booking đã hoàn thành
        if (booking.getStatus() == null
                || !StatusEnum.BOOKING_COMPLETE
                        .getName()
                        .equals(booking.getStatus().getStatusName())) {
            throw new ApplicationException(ErrorConstant.BOOKING_CANT_NOT_FEEDBACK);
        }

        // Xác định toUser dựa trên loại booking (dancer hoặc choreographer)
        User toUser = null;
        if (booking.getDancer() != null) {
            // Dancer booking
            toUser = booking.getDancer().getUser();
        } else if (booking.getChoreography() != null) {
            // Choreographer booking
            toUser = booking.getChoreography().getUser();
        } else {
            throw new ApplicationException(ErrorConstant.BOOKING_NOT_FOUND);
        }

        if (toUser == null) {
            throw new ApplicationException(ErrorConstant.USER_NOT_FOUND);
        }

        // Kiểm tra quyền: chỉ customer của booking mới được tạo feedback
        if (!fromUser.getUserUUID().equals(booking.getCustomer().getUserUUID())) {
            throw new ApplicationException(ErrorConstant.NO_RIGHT_COMMENT);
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
        if (openAIService.containsInappropriateContent(model.getComment())) {
            throw new ApplicationException(ErrorConstant.INAPPROPRIATE_CONTENT);
        }
        BookingFeedback bookingFeedback = bookingFeedbackRepository
                .findByIdWithDetails(model.getId())
                .orElseThrow(() -> new ApplicationException(ErrorConstant.BOOKING_NOT_FOUND));
        if (model.getComment() != null && !model.getComment().isBlank()) {
            bookingFeedback.setComment(model.getComment());
        }
        if (model.getRating() != null) {
            bookingFeedback.setRating(model.getRating());
        }
        User fromUser = authService.getCurrentUser();
        if (!fromUser.getUserUUID().equals(bookingFeedback.getFromUser().getUserUUID())) {
            throw new ApplicationException(ErrorConstant.NO_RIGHT_COMMENT);
        }
        bookingFeedbackRepository.save(bookingFeedback);
        return modelMapper.map(bookingFeedback, BookingFeedbackResponse.class);
    }

    @Override
    public void deleteFeedback(Long id) {
        BookingFeedback bookingFeedback = bookingFeedbackRepository
                .findByIdWithDetails(id)
                .orElseThrow(() -> new ApplicationException(ErrorConstant.BOOKING_FEEDBACK_NOT_FOUND));
        bookingFeedbackRepository.delete(bookingFeedback);
    }
}
