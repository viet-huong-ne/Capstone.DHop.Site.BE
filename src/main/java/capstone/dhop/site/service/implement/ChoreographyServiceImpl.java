package capstone.dhop.site.service.implement;

import capstone.dhop.site.dto.response.TrainningSessionResponse;
import capstone.dhop.site.model.TrainingSession;
import capstone.dhop.site.repository.TrainingSessionRepository;
import capstone.dhop.site.service.interfaces.ChoreographyService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.modelmapper.ModelMapper;
import org.springframework.stereotype.Service;


import java.time.LocalDate;
import java.util.ArrayList;

@Service
@RequiredArgsConstructor
@Slf4j(topic = "Choreography Service")
public class ChoreographyServiceImpl implements ChoreographyService {
    private final TrainingSessionRepository trainingSessionRepository;
    private final ModelMapper modelMapper;

    @Override
    public ArrayList<TrainningSessionResponse> getChoreographyBookingSchedule(Long id) {

        LocalDate startTime = LocalDate.now().minusDays(10);
        LocalDate  endTime = startTime.plusDays(20);
        ArrayList<TrainingSession> trainingSessions = trainingSessionRepository.getChoreographyBookingSchedule(id,startTime,endTime);
        ArrayList<TrainningSessionResponse> responses = new ArrayList<>();
        for (TrainingSession session : trainingSessions) {
            responses.add(modelMapper.map(session, TrainningSessionResponse.class));
        }
        return responses;
    }
}
