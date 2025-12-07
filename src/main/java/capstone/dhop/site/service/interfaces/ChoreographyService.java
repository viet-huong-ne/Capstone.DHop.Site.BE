package capstone.dhop.site.service.interfaces;

import capstone.dhop.site.dto.ResponseData;
import capstone.dhop.site.dto.request.choreographer.ChoreographerUpdateRequest;
import capstone.dhop.site.dto.request.user.UserUpdateProfile;
import capstone.dhop.site.dto.response.choreographer.ChoreographerDetailResponse;
import capstone.dhop.site.dto.response.choreographer.ChoreographerFeedbackPageResponse;
import capstone.dhop.site.dto.response.training.TrainingSessionResponse;
import java.time.LocalDate;
import java.util.List;
import org.springframework.data.domain.Pageable;

public interface ChoreographyService {
    List<TrainingSessionResponse> getChoreographyBookingSchedule(Long id, LocalDate startTime, LocalDate endTime);

    ChoreographerDetailResponse getChoreography(Long id);

    void choreographerUpdateProfile(UserUpdateProfile request);

    void choreographerUpdateInformation(ChoreographerUpdateRequest request);

    ChoreographerFeedbackPageResponse getChoreographerById(Long choreographerId, Pageable pageable);

    ResponseData resubmitChoreographerApplication();
}
