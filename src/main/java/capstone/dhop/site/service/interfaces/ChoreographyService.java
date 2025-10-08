package capstone.dhop.site.service.interfaces;

import capstone.dhop.site.dto.response.TrainningSessionResponse;

import java.util.ArrayList;
import java.util.List;

public interface ChoreographyService {
    List<TrainningSessionResponse> getChoreographyBookingSchedule(Long id);
}
