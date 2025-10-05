package capstone.dhop.site.dto.request.extra.service;

import lombok.Data;

import java.util.List;

@Data
public class DeleteExtraServiceRequest {
    private List<Long> ids;
}
