package capstone.dhop.site.service.interfaces;

import capstone.dhop.site.dto.request.training.TrainingSessionRequest;
import capstone.dhop.site.dto.response.training.TrainingSessionResponse;
import org.springframework.web.bind.annotation.RequestParam;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

public interface TrainingSessionService {
    String checkIn(Long sessionId, Long userId);
    List<TrainingSessionResponse> updateStatusTrainingSession(List<Long> sessionIdList);
    boolean checkSessionAvailable(Long choreographerId, List<TrainingSessionRequest> sessions);
    TrainingSessionResponse updateDateTime(@RequestParam Long trainingSessionId, @RequestParam LocalDateTime date);
}
