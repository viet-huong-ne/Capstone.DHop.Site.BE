package capstone.dhop.site.service.interfaces;

import capstone.dhop.site.dto.PageResponse;
import capstone.dhop.site.dto.response.dancer.DancerResponse;

import java.util.List;

public interface StaffService {

    PageResponse<List<DancerResponse>> getAllPendingApprovalsDancers(int pageNo, int pageSize, String sortBy);
}
