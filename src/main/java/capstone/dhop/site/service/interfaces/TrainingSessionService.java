package capstone.dhop.site.service.interfaces;

import capstone.dhop.site.dto.request.training.TrainingSessionRequest;

import java.util.List;

public interface TrainingSessionService {
    void checkIn(Long sessionId, Long userId);
    boolean checkSessionAvailable(Long choreographerId , List<TrainingSessionRequest> sessions);
}
