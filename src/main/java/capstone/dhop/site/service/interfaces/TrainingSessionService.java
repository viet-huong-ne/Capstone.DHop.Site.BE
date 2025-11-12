package capstone.dhop.site.service.interfaces;

import capstone.dhop.site.dto.request.training.TrainingSessionRequest;
import capstone.dhop.site.dto.request.training.TrainingSessionUpdateStatusRequest;
import capstone.dhop.site.dto.response.training.TrainingSessionResponse;
import capstone.dhop.site.dto.response.training.TrainingSessionUpdateStatusResponse;

import java.util.List;

public interface TrainingSessionService {
    String checkIn(Long sessionId, Long userId);

    boolean checkSessionAvailable(Long choreographerId, List<TrainingSessionRequest> sessions);

    List<TrainingSessionUpdateStatusResponse> updateStatus(List<TrainingSessionUpdateStatusRequest> request);
}
