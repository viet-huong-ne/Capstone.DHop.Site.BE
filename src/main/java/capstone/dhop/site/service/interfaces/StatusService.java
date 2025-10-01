package capstone.dhop.site.service.interfaces;

import capstone.dhop.site.model.Status;
import java.util.List;

public interface StatusService {

    Status findStatusOrCreate(String statusType, String statusName, String description);

    List<Status> findByType(String statusType);

    void deactivateStatus(String statusType, String statusName);

    void reloadCache();
}
