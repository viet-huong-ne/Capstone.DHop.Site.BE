package capstone.dhop.site.service.implement;

import capstone.dhop.site.model.Status;
import capstone.dhop.site.model.enums.StatusEnum;
import capstone.dhop.site.service.interfaces.StatusHelperService;
import capstone.dhop.site.service.interfaces.StatusService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
@Slf4j(topic = "Status Helper")
public class StatusHelperServiceImpl implements StatusHelperService {

    private final StatusService statusService;

    @Override
    public Status get(StatusEnum status) {
        return statusService.findStatusOrCreate(status.getType(), status.getName(), status.getDescription());
    }
}
