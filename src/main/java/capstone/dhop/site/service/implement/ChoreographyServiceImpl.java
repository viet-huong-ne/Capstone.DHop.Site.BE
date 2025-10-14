package capstone.dhop.site.service.implement;

import capstone.dhop.site.dto.response.booking.BookingResponse;
import capstone.dhop.site.dto.response.training.TrainingSessionResponse;
import capstone.dhop.site.model.TrainingSession;
import capstone.dhop.site.repository.TrainingSessionRepository;
import capstone.dhop.site.service.interfaces.ChoreographyService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.modelmapper.ModelMapper;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j(topic = "Choreography Service")
public class ChoreographyServiceImpl implements ChoreographyService {
    private final TrainingSessionRepository trainingSessionRepository;
    private final ModelMapper modelMapper;

    @Override
    public List<TrainingSessionResponse> getChoreographyBookingSchedule(Long id) {

        LocalDate startTime = LocalDate.now().minusDays(10);
        LocalDate endTime = startTime.plusDays(20);
        List<TrainingSession> choreographyBookingSchedule =
                trainingSessionRepository.getChoreographyBookingSchedule(id, startTime, endTime);

        return choreographyBookingSchedule.stream()
                .map(list -> TrainingSessionResponse.builder()
                        .bookingResponse(BookingResponse.convert(list.getBooking()))
                        .durationMinutes(list.getDurationMinutes())
                        .scheduledTime(list.getScheduledTime())
                        .sessionNo(list.getSessionNo())
                        .statusName(list.getStatus().getDescription())
                        .build())
                .toList();
    }
}
