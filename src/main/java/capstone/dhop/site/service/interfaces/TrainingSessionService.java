package capstone.dhop.site.service.interfaces;

import capstone.dhop.site.dto.request.training.TrainingSessionRequest;
import capstone.dhop.site.dto.response.training.TrainingSessionResponse;
import java.time.Instant;
import java.time.LocalDateTime;
import java.util.List;
import org.springframework.web.bind.annotation.RequestParam;

public interface TrainingSessionService {
    String checkIn(Long sessionId, Long userId);

    List<TrainingSessionResponse> updateStatusTrainingSession(List<Long> sessionIdList);

    boolean checkSessionAvailable(Long choreographerId, List<TrainingSessionRequest> sessions);

    TrainingSessionResponse updateDateTime(@RequestParam Long trainingSessionId, @RequestParam LocalDateTime date);

    boolean checkDancerBookingAvailable(Long dancerId, Instant startTime, Instant endTime);

    void checkCountTrainingSession(Long bookingId);
}
