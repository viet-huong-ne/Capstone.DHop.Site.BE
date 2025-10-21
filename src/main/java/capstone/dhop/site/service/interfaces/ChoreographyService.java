package capstone.dhop.site.service.interfaces;

import capstone.dhop.site.dto.response.choreographer.ChoreographerDetailResponse;
import capstone.dhop.site.dto.response.choreographer.ChoreographyResponse;
import capstone.dhop.site.dto.response.training.TrainingSessionResponse;
import java.util.List;

public interface ChoreographyService {
    List<TrainingSessionResponse> getChoreographyBookingSchedule(Long id);

    ChoreographerDetailResponse getChoreography(Long id);
}
