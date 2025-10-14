package capstone.dhop.site.service.interfaces;

import capstone.dhop.site.dto.PageResponse;
import capstone.dhop.site.dto.ResponseData;
import capstone.dhop.site.dto.request.staff.StaffApprovalRequest;
import capstone.dhop.site.dto.response.choreographer.ChoreographerResponse;
import capstone.dhop.site.dto.response.dancer.DancerResponse;
import java.util.List;

public interface StaffService {

    PageResponse<List<DancerResponse>> getPendingDancers(int pageNo, int pageSize, String sortBy);

    PageResponse<List<ChoreographerResponse>> getPendingChoreographers(int pageNo, int pageSize, String sortBy);

    ResponseData staffApproveDancer(StaffApprovalRequest request);

    ResponseData staffApproveChoreographer(StaffApprovalRequest request);

    ResponseData staffDenyDancer(StaffApprovalRequest request);

    ResponseData staffDenyChoreographer(StaffApprovalRequest request);
}
