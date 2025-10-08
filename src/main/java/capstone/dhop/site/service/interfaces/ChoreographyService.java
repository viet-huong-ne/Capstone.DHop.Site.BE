package capstone.dhop.site.service.interfaces;

import capstone.dhop.site.dto.response.training.TrainingSessionResponse;
import java.util.ArrayList;

public interface ChoreographyService {
    ArrayList<TrainingSessionResponse> getChoreographyBookingSchedule(Long id);
}
