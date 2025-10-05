package capstone.dhop.site.service.interfaces;

import capstone.dhop.site.dto.response.TrainningSessionResponse;

import java.util.ArrayList;

public interface ChoreographyService {
    ArrayList<TrainningSessionResponse> getChoreographyBookingSchedule(Long id);
}
