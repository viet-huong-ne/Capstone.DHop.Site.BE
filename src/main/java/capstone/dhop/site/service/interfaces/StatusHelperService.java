package capstone.dhop.site.service.interfaces;

import capstone.dhop.site.model.Status;
import capstone.dhop.site.model.enums.StatusEnum;

public interface StatusHelperService {

    Status get(StatusEnum status);
}
