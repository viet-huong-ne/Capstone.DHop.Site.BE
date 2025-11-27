package capstone.dhop.site.service.implement;

import capstone.dhop.site.dto.PageResponse;
import capstone.dhop.site.dto.ResponseData;
import capstone.dhop.site.dto.request.staff.ApprovalAction;
import capstone.dhop.site.dto.response.chat.ChatMessageResponse;
import capstone.dhop.site.dto.response.choreographer.ChoreographerResponse;
import capstone.dhop.site.dto.response.dancer.DancerResponse;
import capstone.dhop.site.dto.response.performance.PerformanceResponse;
import capstone.dhop.site.event.NotificationEvent;
import capstone.dhop.site.exception.ApplicationException;
import capstone.dhop.site.exception.ErrorConstant;
import capstone.dhop.site.mapper.PerformanceMapper;
import capstone.dhop.site.model.*;
import capstone.dhop.site.model.enums.StatusEnum;
import capstone.dhop.site.model.nosql.Conversation;
import capstone.dhop.site.repository.ChoreographyRepository;
import capstone.dhop.site.repository.DancerRepository;
import capstone.dhop.site.repository.nosql.ChatRepository;
import capstone.dhop.site.repository.nosql.ConversationRepository;
import capstone.dhop.site.service.interfaces.ChatService;
import capstone.dhop.site.service.interfaces.PaginationService;
import capstone.dhop.site.service.interfaces.StaffService;
import capstone.dhop.site.service.interfaces.StatusHelperService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Set;

import static capstone.dhop.site.mapper.NotificationMapper.staffApproval;
import static capstone.dhop.site.model.enums.NotificationEventEnum.STAFF_APPROVED;
import static capstone.dhop.site.model.enums.NotificationEventEnum.STAFF_REJECTED;

@Service
@RequiredArgsConstructor
@Slf4j(topic = "Staff Service")
class StaffServiceImpl implements StaffService {

    private final DancerRepository dancerRepository;
    private final ChoreographyRepository choreographyRepository;
    private final StatusHelperService statusHelperService;
    private final PaginationService paginationService;
    private final ConversationRepository conversationRepository;
    private final ChatRepository chatRepository;
    private final ApplicationEventPublisher applicationEventPublisher;
    private final ChatService chatService;

    @Override
    @Transactional(readOnly = true)
    public PageResponse<List<DancerResponse>> getPendingDancers(int pageNo, int pageSize, String sortBy) {

        Status status = statusHelperService.get(StatusEnum.DANCER_PENDING_APPROVAL);

        return paginationService.getPaginatedResponse(
                pageNo, pageSize, sortBy, pageable -> dancerRepository.findAllPendingApprovalDancers(status, pageable));
    }

    @Override
    @Transactional(readOnly = true)
    public PageResponse<List<ChoreographerResponse>> getPendingChoreographers(int pageNo, int pageSize, String sortBy) {

        Status status = statusHelperService.get(StatusEnum.CHOREOGRAPHER_PENDING_APPROVAL);

        return paginationService.getPaginatedResponse(
                pageNo,
                pageSize,
                sortBy,
                pageable -> choreographyRepository.findAllPendingChoreographer(status, pageable));
    }

    @Override
    @Transactional
    public ResponseData processApprovalDancer(Long id, ApprovalAction action) {
        Dancer dancer = dancerRepository
                .findByDancerId(id)
                .orElseThrow(() -> new ApplicationException(ErrorConstant.DANCER_NOT_FOUND));

        User user = dancer.getUser();
        user.setActive(true);

        Status newStatus =
                switch (action) {
                    case approve -> {
                        applicationEventPublisher.publishEvent(new NotificationEvent(
                                this, user.getUserUUID(), STAFF_APPROVED, staffApproval(user.getUserUUID(), action)));
                        yield statusHelperService.get(StatusEnum.DANCER_ACTIVE);
                    }
                    case reject -> {
                        applicationEventPublisher.publishEvent(new NotificationEvent(
                                this, user.getUserUUID(), STAFF_REJECTED, staffApproval(user.getUserUUID(), action)));
                        yield statusHelperService.get(StatusEnum.DANCER_DENY_APPROVAL);
                    }
                };

        dancer.setStatus(newStatus);
        dancerRepository.save(dancer);

        return ResponseData.builder()
                .code(200)
                .message(String.format(
                        "Dancer has been %s successfully!", action.name().toLowerCase()))
                .build();
    }

    @Override
    @Transactional
    public ResponseData processApprovalChoreographer(Long id, ApprovalAction action) {
        Choreography choreography = choreographyRepository
                .findByChoreographerId(id)
                .orElseThrow(() -> new ApplicationException(ErrorConstant.CHOREOGRAPHER_NOT_FOUND));

        User user = choreography.getUser();
        user.setActive(true);

        Status newStatus =
                switch (action) {
                    case approve -> {
                        applicationEventPublisher.publishEvent(new NotificationEvent(
                                this, user.getUserUUID(), STAFF_APPROVED, staffApproval(user.getUserUUID(), action)));
                        yield statusHelperService.get(StatusEnum.CHOREOGRAPHER_ACTIVE);
                    }
                    case reject -> {
                        applicationEventPublisher.publishEvent(new NotificationEvent(
                                this, user.getUserUUID(), STAFF_REJECTED, staffApproval(user.getUserUUID(), action)));
                        yield statusHelperService.get(StatusEnum.CHOREOGRAPHER_DENY_APPROVAL);
                    }
                };

        choreography.setStatus(newStatus);
        choreographyRepository.save(choreography);

        return ResponseData.builder()
                .code(200)
                .message(String.format(
                        "choreographer has been %s successfully!", action.name().toLowerCase()))
                .build();
    }

    @Override
    @Transactional(readOnly = true)
    public List<PerformanceResponse> viewPerformanceOfDancer(long id) {
        Dancer dancer = dancerRepository
                .findByDancerId(id)
                .orElseThrow(() -> new ApplicationException(ErrorConstant.DANCER_NOT_FOUND));
        Set<Performance> performances = dancer.getPerformances();
        return performances.stream().map(PerformanceMapper::from).toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<PerformanceResponse> viewPerformanceOfChoreographer(long id) {
        Choreography choreography = choreographyRepository
                .findByChoreographerId(id)
                .orElseThrow(() -> new ApplicationException(ErrorConstant.CHOREOGRAPHER_NOT_FOUND));
        Set<Performance> performances = choreography.getPerformances();
        return performances.stream().map(PerformanceMapper::from).toList();
    }

    @Override
    public List<ChatMessageResponse> getAllReportConversation() {
        List<Conversation> conversations = conversationRepository.findAllByReport();
        return conversations.stream()
                .filter(conversation -> conversation.getParticipants() != null && conversation.getParticipants().size() == 2)
                .flatMap(conversation -> chatService.getMessages(conversation.getId()).stream())
                .toList();
    }
}
