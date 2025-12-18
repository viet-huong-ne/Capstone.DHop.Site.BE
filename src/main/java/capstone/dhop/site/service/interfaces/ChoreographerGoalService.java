package capstone.dhop.site.service.interfaces;

import capstone.dhop.site.dto.request.choreographer.ChoreographerGoalRequest;
import capstone.dhop.site.dto.response.choreographer.ChoreographerGoalResponse;
import java.util.List;

public interface ChoreographerGoalService {
    List<ChoreographerGoalResponse> getAllGoals();

    List<ChoreographerGoalResponse> getActiveGoals();

    ChoreographerGoalResponse createGoal(ChoreographerGoalRequest request);

    ChoreographerGoalResponse updateGoal(Long id, ChoreographerGoalRequest request);

    void deleteGoal(Long id);

    void toggleActive(Long id);
}

