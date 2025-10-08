package capstone.dhop.site.dto.request.extra.service;

import lombok.Data;

import java.util.List;

@Data
public class CreateExtraServiceRequest {
    private Long userId;
    private List<ExtraServiceRequest> extraServices;
}
