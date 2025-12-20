package capstone.dhop.site.service.interfaces;

import capstone.dhop.site.dto.PageResponse;
import capstone.dhop.site.dto.ResponseData;
import capstone.dhop.site.dto.request.staff.ApprovalAction;
import capstone.dhop.site.dto.response.chat.ChatMessageResponse;
import capstone.dhop.site.dto.response.chat.ComplainConversationResponse;
import capstone.dhop.site.dto.response.choreographer.ChoreographerResponse;
import capstone.dhop.site.dto.response.dancer.DancerResponse;
import capstone.dhop.site.dto.response.performance.PerformanceResponse;

import java.util.List;

public interface StaffService {

    PageResponse<List<DancerResponse>> getPendingDancers(int pageNo, int pageSize, String sortBy);

    PageResponse<List<ChoreographerResponse>> getPendingChoreographers(int pageNo, int pageSize, String sortBy);

    List<PerformanceResponse> viewPerformanceOfDancer(long id);

    List<PerformanceResponse> viewPerformanceOfChoreographer(long id);

    ResponseData processApprovalDancer(Long id, ApprovalAction action);

    ResponseData processApprovalChoreographer(Long id, ApprovalAction action);

    List<ChatMessageResponse> getAllReportConversation();

    ComplainConversationResponse getComplainChat(Long user1, Long user2);
}
