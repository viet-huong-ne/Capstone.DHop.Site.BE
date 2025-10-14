package capstone.dhop.site.service.interfaces;

import capstone.dhop.site.dto.PageResponse;
import capstone.dhop.site.dto.ResponseData;
import capstone.dhop.site.dto.request.staff.StaffRequest;
import capstone.dhop.site.dto.response.choreographer.ChoreographerResponse;
import capstone.dhop.site.dto.response.dancer.DancerResponse;
import capstone.dhop.site.dto.response.performance.PerformanceResponse;
import java.util.List;

public interface StaffService {

    PageResponse<List<DancerResponse>> getPendingDancers(int pageNo, int pageSize, String sortBy);

    PageResponse<List<ChoreographerResponse>> getPendingChoreographers(int pageNo, int pageSize, String sortBy);

    ResponseData staffApproveDancer(StaffRequest request);

    ResponseData staffApproveChoreographer(StaffRequest request);

    ResponseData staffDenyDancer(StaffRequest request);

    ResponseData staffDenyChoreographer(StaffRequest request);

    List<PerformanceResponse> viewPerformanceOfDancer(long id);

    List<PerformanceResponse> viewPerformanceOfChoreographer(long id);
}
