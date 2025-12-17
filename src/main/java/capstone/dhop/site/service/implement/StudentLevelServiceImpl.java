package capstone.dhop.site.service.implement;

import capstone.dhop.site.dto.request.choreographer.StudentLevelRequest;
import capstone.dhop.site.dto.response.choreographer.StudentLevelResponse;
import capstone.dhop.site.exception.ApplicationException;
import capstone.dhop.site.exception.ErrorConstant;
import capstone.dhop.site.model.Choreography;
import capstone.dhop.site.model.StudentLevel;
import capstone.dhop.site.repository.ChoreographyRepository;
import capstone.dhop.site.repository.StudentLevelRepository;
import capstone.dhop.site.service.interfaces.AuthService;
import capstone.dhop.site.service.interfaces.StudentLevelService;
import java.util.List;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Slf4j(topic = "Student Level Service")
class StudentLevelServiceImpl implements StudentLevelService {
    private final StudentLevelRepository studentLevelRepository;
    private final ChoreographyRepository choreographyRepository;
    private final AuthService authService;

    @Override
    @Transactional(readOnly = true)
    public List<StudentLevelResponse> getAllLevels() {
        var currentUser = authService.getCurrentUser();
        Choreography choreography = choreographyRepository
                .findByUserId(currentUser.getId())
                .orElseThrow(() -> new ApplicationException(ErrorConstant.USER_NOT_FOUND));

        List<StudentLevel> levels = studentLevelRepository.findByChoreographyId(choreography.getId());
        return levels.stream()
                .map(this::convertToResponse)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public List<StudentLevelResponse> getActiveLevels() {
        var currentUser = authService.getCurrentUser();
        Choreography choreography = choreographyRepository
                .findByUserId(currentUser.getId())
                .orElseThrow(() -> new ApplicationException(ErrorConstant.USER_NOT_FOUND));

        List<StudentLevel> levels = studentLevelRepository.findByChoreographyIdAndActive(choreography.getId());
        return levels.stream()
                .map(this::convertToResponse)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional
    public StudentLevelResponse createLevel(StudentLevelRequest request) {
        var currentUser = authService.getCurrentUser();
        Choreography choreography = choreographyRepository
                .findByUserId(currentUser.getId())
                .orElseThrow(() -> new ApplicationException(ErrorConstant.USER_NOT_FOUND));

        StudentLevel level = StudentLevel.builder()
                .name(request.getName())
                .description(request.getDescription())
                .isActive(true)
                .choreography(choreography)
                .build();

        StudentLevel saved = studentLevelRepository.save(level);
        return convertToResponse(saved);
    }

    @Override
    @Transactional
    public StudentLevelResponse updateLevel(Long id, StudentLevelRequest request) {
        var currentUser = authService.getCurrentUser();
        Choreography choreography = choreographyRepository
                .findByUserId(currentUser.getId())
                .orElseThrow(() -> new ApplicationException(ErrorConstant.USER_NOT_FOUND));

        StudentLevel level = studentLevelRepository
                .findByIdAndChoreographyId(id, choreography.getId())
                .orElseThrow(() -> new ApplicationException(ErrorConstant.EXTRA_SERVICE_NOT_FOUND));

        level.setName(request.getName());
        level.setDescription(request.getDescription());

        StudentLevel saved = studentLevelRepository.save(level);
        return convertToResponse(saved);
    }

    @Override
    @Transactional
    public void deleteLevel(Long id) {
        var currentUser = authService.getCurrentUser();
        Choreography choreography = choreographyRepository
                .findByUserId(currentUser.getId())
                .orElseThrow(() -> new ApplicationException(ErrorConstant.USER_NOT_FOUND));

        StudentLevel level = studentLevelRepository
                .findByIdAndChoreographyId(id, choreography.getId())
                .orElseThrow(() -> new ApplicationException(ErrorConstant.EXTRA_SERVICE_NOT_FOUND));

        studentLevelRepository.delete(level);
    }

    @Override
    @Transactional
    public void toggleActive(Long id) {
        var currentUser = authService.getCurrentUser();
        Choreography choreography = choreographyRepository
                .findByUserId(currentUser.getId())
                .orElseThrow(() -> new ApplicationException(ErrorConstant.USER_NOT_FOUND));

        StudentLevel level = studentLevelRepository
                .findByIdAndChoreographyId(id, choreography.getId())
                .orElseThrow(() -> new ApplicationException(ErrorConstant.EXTRA_SERVICE_NOT_FOUND));

        level.setIsActive(!level.getIsActive());
        studentLevelRepository.save(level);
    }

    private StudentLevelResponse convertToResponse(StudentLevel level) {
        return StudentLevelResponse.builder()
                .id(level.getId())
                .name(level.getName())
                .description(level.getDescription())
                .isActive(level.getIsActive())
                .build();
    }
}

