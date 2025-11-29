package capstone.dhop.site.service.interfaces;

import capstone.dhop.site.dto.PageResponse;
import capstone.dhop.site.dto.request.complain.ApproveComplainRequest;
import capstone.dhop.site.dto.request.complain.CompleteComplainRequest;
import capstone.dhop.site.dto.request.complain.CreateComplainRequest;
import capstone.dhop.site.dto.request.complain.DenyComplainRequest;
import capstone.dhop.site.dto.response.complain.*;
import capstone.dhop.site.model.enums.RoleEnum;

import java.util.List;

public interface ComplainService {

    CreateComplainResponse createBookingComplains(CreateComplainRequest request);

    CancelComplainResponse cancelBookingComplains(long complainId);

    DenyComplainResponse denyBookingComplains(long complainId, DenyComplainRequest request);

    ApproveComplainResponse approveBookingComplains(long complainId, ApproveComplainRequest request);

    CompleteComplainResponse completeBookingComplains(long complainId, CompleteComplainRequest request);

    PageResponse<List<ListComplainsResponse>> getAllBookingComplaintsFromUsers(
            Integer pageNo, Integer pageSize, String statusName, Long bookingId, String fromUserName);

    PageResponse<List<ListComplainsResponse>> getAllBookingComplaintsForUser(
            Integer pageNo, Integer pageSize, String statusName);

    GetComplainByBookingResponse getComplainByBookingId(Long bookingId);

    List<ComplainTypeResponse> getComplainTypesByRole(RoleEnum role);
}
