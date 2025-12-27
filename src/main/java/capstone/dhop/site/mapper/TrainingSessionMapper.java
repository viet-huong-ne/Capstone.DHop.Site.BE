package capstone.dhop.site.mapper;

import capstone.dhop.site.dto.response.booking.BookingResponse;
import capstone.dhop.site.dto.response.training.TrainingSessionResponse;
import capstone.dhop.site.model.TrainingSession;
import capstone.dhop.site.util.DateTimeUtils;
import org.springframework.stereotype.Component;

@Component
public class TrainingSessionMapper {

    public static TrainingSessionResponse buildTrainingSession(TrainingSession session) {
        return buildTrainingSession(session, true);  // Default include details
    }

    public static TrainingSessionResponse buildTrainingSession(TrainingSession session, boolean includeDetails) {
        TrainingSessionResponse.TrainingSessionResponseBuilder builder = TrainingSessionResponse.builder()
                .id(session.getId())
                .durationMinutes(session.getDurationMinutes())
                .scheduledTime(DateTimeUtils.format(session.getScheduledTime()))
                .endTime(DateTimeUtils.format(session.getScheduledTime().plusMinutes(session.getDurationMinutes())))
                .sessionNo(session.getSessionNo())
                .statusCode(session.getStatus().getStatusName())
                .statusName(session.getStatus().getDescription());

        // Set bookingResponse nếu có booking
        if (session.getBooking() != null) {
            builder.bookingResponse(BookingResponse.convert(session.getBooking(), includeDetails));
        }

        return builder.build();
    }
}
