package capstone.dhop.site.service.interfaces;

import capstone.dhop.site.dto.request.choreographer.StudentLevelRequest;
import capstone.dhop.site.dto.response.choreographer.StudentLevelResponse;
import java.util.List;

public interface StudentLevelService {
    List<StudentLevelResponse> getAllLevels();

    List<StudentLevelResponse> getActiveLevels();

    StudentLevelResponse createLevel(StudentLevelRequest request);

    StudentLevelResponse updateLevel(Long id, StudentLevelRequest request);

    void deleteLevel(Long id);

    void toggleActive(Long id);
}

