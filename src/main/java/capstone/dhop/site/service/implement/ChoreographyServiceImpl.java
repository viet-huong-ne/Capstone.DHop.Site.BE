package capstone.dhop.site.service.implement;

import capstone.dhop.site.dto.response.training.TrainingSessionResponse;
import capstone.dhop.site.model.TrainingSession;
import capstone.dhop.site.repository.TrainingSessionRepository;
import capstone.dhop.site.service.interfaces.ChoreographyService;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.modelmapper.ModelMapper;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
@Slf4j(topic = "Choreography Service")
public class ChoreographyServiceImpl implements ChoreographyService {
    private final TrainingSessionRepository trainingSessionRepository;
    private final ModelMapper modelMapper;

    @Override
    public ArrayList<TrainingSessionResponse> getChoreographyBookingSchedule(Long id) {

        Instant startTime = Instant.now();
        Instant endTime = Instant.now().plus(20, ChronoUnit.DAYS);
        ArrayList<TrainingSession> trainingSessions =
                trainingSessionRepository.getChoreographyBookingSchedule(id, startTime, endTime);
        ArrayList<TrainingSessionResponse> responses = new ArrayList<>();
        for (TrainingSession session : trainingSessions) {
            responses.add(modelMapper.map(session, TrainingSessionResponse.class));
        }
        return responses;
    }
}
