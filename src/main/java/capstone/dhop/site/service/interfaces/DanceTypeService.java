package capstone.dhop.site.service.interfaces;

import capstone.dhop.site.model.DanceType;
import java.util.List;

public interface DanceTypeService {
    void importDanceType(List<DanceType> danceTypes);

    List<DanceType> findBatchDanceType(List<Long> ids);
}
