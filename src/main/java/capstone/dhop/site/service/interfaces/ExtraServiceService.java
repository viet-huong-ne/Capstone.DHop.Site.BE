package capstone.dhop.site.service.interfaces;

import capstone.dhop.site.dto.request.extra_service.CreateExtraServiceRequest;
import capstone.dhop.site.dto.request.extra_service.DeleteExtraServiceRequest;
import capstone.dhop.site.dto.request.extra_service.UpdateExtraServiceListRequest;
import capstone.dhop.site.dto.response.extra_service.ExtraServiceResponse;
import java.util.List;

public interface ExtraServiceService {
    List<ExtraServiceResponse> getExtraServiceOfDancerOrChoreographer(Long userId);

    List<ExtraServiceResponse> createExtraServices(CreateExtraServiceRequest request);

    List<ExtraServiceResponse> updateExtraServices(UpdateExtraServiceListRequest request);

    void deleteExtraServices(DeleteExtraServiceRequest request);
}
