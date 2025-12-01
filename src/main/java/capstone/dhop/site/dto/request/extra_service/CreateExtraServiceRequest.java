package capstone.dhop.site.dto.request.extra_service;

import java.util.List;
import lombok.Data;

@Data
public class CreateExtraServiceRequest {
    private List<ExtraServiceRequest> extraServices;
}
