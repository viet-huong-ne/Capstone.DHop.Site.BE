package capstone.dhop.site.service.implement;

import capstone.dhop.site.dto.request.choreographer.StudentLevelRequest;
import capstone.dhop.site.dto.response.choreographer.StudentLevelResponse;
import capstone.dhop.site.exception.ApplicationException;
import capstone.dhop.site.exception.ErrorConstant;
import capstone.dhop.site.model.StudentLevel;
import capstone.dhop.site.repository.StudentLevelRepository;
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

    @Override
    @Transactional(readOnly = true)
    public List<StudentLevelResponse> getAllLevels() {
        List<StudentLevel> levels = studentLevelRepository.findAllOrdered();
        return levels.stream().map(this::convertToResponse).collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public List<StudentLevelResponse> getActiveLevels() {
        List<StudentLevel> levels = studentLevelRepository.findActive();
        return levels.stream().map(this::convertToResponse).collect(Collectors.toList());
    }

    @Override
    @Transactional
    public StudentLevelResponse createLevel(StudentLevelRequest request) {
        StudentLevel level = StudentLevel.builder()
                .name(request.getName())
                .description(request.getDescription())
                .isActive(true)
                .build();

        StudentLevel saved = studentLevelRepository.save(level);
        return convertToResponse(saved);
    }

    @Override
    @Transactional
    public StudentLevelResponse updateLevel(Long id, StudentLevelRequest request) {
        StudentLevel level = studentLevelRepository
                .findById(id)
                .orElseThrow(() -> new ApplicationException(ErrorConstant.STUDENT_LEVEL_NOT_FOUND));

        level.setName(request.getName());
        level.setDescription(request.getDescription());

        StudentLevel saved = studentLevelRepository.save(level);
        return convertToResponse(saved);
    }

    @Override
    @Transactional
    public void deleteLevel(Long id) {
        StudentLevel level = studentLevelRepository
                .findById(id)
                .orElseThrow(() -> new ApplicationException(ErrorConstant.STUDENT_LEVEL_NOT_FOUND));
        studentLevelRepository.delete(level);
    }

    @Override
    @Transactional
    public void toggleActive(Long id) {
        StudentLevel level = studentLevelRepository
                .findById(id)
                .orElseThrow(() -> new ApplicationException(ErrorConstant.STUDENT_LEVEL_NOT_FOUND));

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
