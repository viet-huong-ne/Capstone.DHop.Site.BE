package capstone.dhop.site.service.interfaces;

import capstone.dhop.site.dto.PageResponse;
import capstone.dhop.site.dto.request.complain.*;
import capstone.dhop.site.dto.response.complain.*;
import capstone.dhop.site.model.enums.RoleEnum;
import java.util.List;

public interface ComplainService {

    CreateComplainResponse createBookingComplains(CreateComplainRequest request);

    CancelComplainResponse cancelBookingComplains(CancelComplainRequest request);

    DenyComplainResponse denyBookingComplains(DenyComplainRequest request);

    ApproveComplainResponse approveBookingComplains(ApproveComplainRequest request);

    CompleteComplainResponse completeBookingComplains(CompleteComplainRequest request);

    PageResponse<List<ListComplainsResponse>> getAllBookingComplaintsFromUsers(
            Integer pageNo, Integer pageSize, String statusName, Long bookingId, String fromUserName);

    PageResponse<List<ListComplainsResponse>> getAllBookingComplaintsForUser(
            Integer pageNo, Integer pageSize, String statusName);

    GetComplainByBookingResponse getComplainByBookingId(Long bookingId);

    List<ComplainTypeResponse> getComplainTypesByRole(RoleEnum role);
}
