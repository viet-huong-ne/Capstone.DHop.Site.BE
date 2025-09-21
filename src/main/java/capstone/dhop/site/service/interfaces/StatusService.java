package capstone.dhop.site.service.interfaces;

import capstone.dhop.site.model.Status;

public interface StatusService {
    Status findStatusOrCreate(String name, String description);
}
