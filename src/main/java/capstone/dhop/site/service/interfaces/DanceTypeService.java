package capstone.dhop.site.service.interfaces;

import capstone.dhop.site.model.DanceType;
import java.util.List;
import java.util.Set;

public interface DanceTypeService {
    void importDanceType(List<DanceType> danceTypes);

    Set<DanceType> findBatchDanceType(List<Long> ids);
}
