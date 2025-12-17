package capstone.dhop.site.service.implement;

import capstone.dhop.site.dto.request.choreographer.ChoreographerGoalRequest;
import capstone.dhop.site.dto.response.choreographer.ChoreographerGoalResponse;
import capstone.dhop.site.exception.ApplicationException;
import capstone.dhop.site.exception.ErrorConstant;
import capstone.dhop.site.model.ChoreographerGoal;
import capstone.dhop.site.model.Choreography;
import capstone.dhop.site.repository.ChoreographerGoalRepository;
import capstone.dhop.site.repository.ChoreographyRepository;
import capstone.dhop.site.service.interfaces.AuthService;
import capstone.dhop.site.service.interfaces.ChoreographerGoalService;
import java.util.List;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Slf4j(topic = "Choreographer Goal Service")
class ChoreographerGoalServiceImpl implements ChoreographerGoalService {
    private final ChoreographerGoalRepository choreographerGoalRepository;
    private final ChoreographyRepository choreographyRepository;
    private final AuthService authService;

    @Override
    @Transactional(readOnly = true)
    public List<ChoreographerGoalResponse> getAllGoals() {
        var currentUser = authService.getCurrentUser();
        Choreography choreography = choreographyRepository
                .findByUserId(currentUser.getId())
                .orElseThrow(() -> new ApplicationException(ErrorConstant.USER_NOT_FOUND));

        List<ChoreographerGoal> goals = choreographerGoalRepository.findByChoreographyId(choreography.getId());
        return goals.stream()
                .map(this::convertToResponse)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public List<ChoreographerGoalResponse> getActiveGoals() {
        var currentUser = authService.getCurrentUser();
        Choreography choreography = choreographyRepository
                .findByUserId(currentUser.getId())
                .orElseThrow(() -> new ApplicationException(ErrorConstant.USER_NOT_FOUND));

        List<ChoreographerGoal> goals =
                choreographerGoalRepository.findByChoreographyIdAndActive(choreography.getId());
        return goals.stream()
                .map(this::convertToResponse)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional
    public ChoreographerGoalResponse createGoal(ChoreographerGoalRequest request) {
        var currentUser = authService.getCurrentUser();
        Choreography choreography = choreographyRepository
                .findByUserId(currentUser.getId())
                .orElseThrow(() -> new ApplicationException(ErrorConstant.USER_NOT_FOUND));

        ChoreographerGoal goal = ChoreographerGoal.builder()
                .name(request.getName())
                .description(request.getDescription())
                .isActive(true)
                .choreography(choreography)
                .build();

        ChoreographerGoal saved = choreographerGoalRepository.save(goal);
        return convertToResponse(saved);
    }

    @Override
    @Transactional
    public ChoreographerGoalResponse updateGoal(Long id, ChoreographerGoalRequest request) {
        var currentUser = authService.getCurrentUser();
        Choreography choreography = choreographyRepository
                .findByUserId(currentUser.getId())
                .orElseThrow(() -> new ApplicationException(ErrorConstant.USER_NOT_FOUND));

        ChoreographerGoal goal = choreographerGoalRepository
                .findByIdAndChoreographyId(id, choreography.getId())
                .orElseThrow(() -> new ApplicationException(ErrorConstant.EXTRA_SERVICE_NOT_FOUND));

        goal.setName(request.getName());
        goal.setDescription(request.getDescription());

        ChoreographerGoal saved = choreographerGoalRepository.save(goal);
        return convertToResponse(saved);
    }

    @Override
    @Transactional
    public void deleteGoal(Long id) {
        var currentUser = authService.getCurrentUser();
        Choreography choreography = choreographyRepository
                .findByUserId(currentUser.getId())
                .orElseThrow(() -> new ApplicationException(ErrorConstant.USER_NOT_FOUND));

        ChoreographerGoal goal = choreographerGoalRepository
                .findByIdAndChoreographyId(id, choreography.getId())
                .orElseThrow(() -> new ApplicationException(ErrorConstant.EXTRA_SERVICE_NOT_FOUND));

        choreographerGoalRepository.delete(goal);
    }

    @Override
    @Transactional
    public void toggleActive(Long id) {
        var currentUser = authService.getCurrentUser();
        Choreography choreography = choreographyRepository
                .findByUserId(currentUser.getId())
                .orElseThrow(() -> new ApplicationException(ErrorConstant.USER_NOT_FOUND));

        ChoreographerGoal goal = choreographerGoalRepository
                .findByIdAndChoreographyId(id, choreography.getId())
                .orElseThrow(() -> new ApplicationException(ErrorConstant.EXTRA_SERVICE_NOT_FOUND));

        goal.setIsActive(!goal.getIsActive());
        choreographerGoalRepository.save(goal);
    }

    private ChoreographerGoalResponse convertToResponse(ChoreographerGoal goal) {
        return ChoreographerGoalResponse.builder()
                .id(goal.getId())
                .name(goal.getName())
                .description(goal.getDescription())
                .isActive(goal.getIsActive())
                .build();
    }
}

