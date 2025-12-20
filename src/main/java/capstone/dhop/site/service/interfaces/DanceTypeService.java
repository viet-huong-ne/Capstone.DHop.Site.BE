package capstone.dhop.site.service.interfaces;

import capstone.dhop.site.dto.request.danceType.DanceTypeRequest;
import capstone.dhop.site.dto.response.DanceTypeResponse;
import capstone.dhop.site.model.DanceType;
import java.util.List;
import java.util.Set;

public interface DanceTypeService {
    void importDanceType(List<DanceType> danceTypes);

    Set<DanceType> findBatchDanceType(List<Long> ids);

    List<DanceTypeResponse> getAllDanceType();

    List<DanceTypeResponse> getActiveDanceTypes();

    DanceTypeResponse getDanceTypeById(long id);

    DanceTypeResponse createDanceType(DanceTypeRequest request);

    DanceTypeResponse updateDanceType(long id, DanceTypeRequest request);

    void deleteDanceType(long id);
}
