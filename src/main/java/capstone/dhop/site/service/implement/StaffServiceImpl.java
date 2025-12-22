package capstone.dhop.site.service.implement;

import static capstone.dhop.site.mapper.NotificationMapper.staffApproval;
import static capstone.dhop.site.model.enums.NotificationEventEnum.STAFF_APPROVED;
import static capstone.dhop.site.model.enums.NotificationEventEnum.STAFF_REJECTED;

import capstone.dhop.site.dto.PageResponse;
import capstone.dhop.site.dto.ResponseData;
import capstone.dhop.site.dto.request.staff.ApprovalAction;
import capstone.dhop.site.dto.response.chat.ChatMessageResponse;
import capstone.dhop.site.dto.response.chat.ComplainConversationResponse;
import capstone.dhop.site.dto.response.choreographer.ChoreographerResponse;
import capstone.dhop.site.dto.response.dancer.DancerResponse;
import capstone.dhop.site.dto.response.performance.PerformanceResponse;
import capstone.dhop.site.event.NotificationEvent;
import capstone.dhop.site.exception.ApplicationException;
import capstone.dhop.site.exception.ErrorConstant;
import capstone.dhop.site.mapper.ChatMessageMapper;
import capstone.dhop.site.mapper.ChoreographerMapper;
import capstone.dhop.site.mapper.PerformanceMapper;
import capstone.dhop.site.model.*;
import capstone.dhop.site.model.enums.StatusEnum;
import capstone.dhop.site.model.nosql.ChatMessage;
import capstone.dhop.site.model.nosql.Conversation;
import capstone.dhop.site.repository.ChoreographyRepository;
import capstone.dhop.site.repository.ComplainRepository;
import capstone.dhop.site.repository.DancerRepository;
import capstone.dhop.site.repository.UserRepository;
import capstone.dhop.site.repository.nosql.ChatRepository;
import capstone.dhop.site.repository.nosql.ConversationRepository;
import capstone.dhop.site.service.interfaces.ChatService;
import capstone.dhop.site.service.interfaces.PaginationService;
import capstone.dhop.site.service.interfaces.StaffService;
import capstone.dhop.site.service.interfaces.StatusHelperService;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.Base64;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Slf4j(topic = "Staff Service")
class StaffServiceImpl implements StaffService {

    private final DancerRepository dancerRepository;
    private final ChoreographyRepository choreographyRepository;
    private final StatusHelperService statusHelperService;
    private final PaginationService paginationService;
    private final ConversationRepository conversationRepository;
    private final ApplicationEventPublisher applicationEventPublisher;
    private final ChatService chatService;
    private final ChatRepository chatRepository;
    private final ComplainRepository complainRepository;
    private final UserRepository userRepository;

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

        String status = statusHelperService
                .get(StatusEnum.CHOREOGRAPHER_PENDING_APPROVAL)
                .getStatusName();

        return paginationService.getPaginatedResponse(pageNo, pageSize, sortBy, pageable -> choreographyRepository
                .findAllPendingChoreographer(status, pageable)
                .map(ChoreographerMapper::toResponse));
    }

    @Override
    @Transactional
    public ResponseData processApprovalDancer(Long id, ApprovalAction action) {
        Dancer dancer = dancerRepository
                .findByDancerId(id)
                .orElseThrow(() -> new ApplicationException(ErrorConstant.DANCER_NOT_FOUND));

        User user = dancer.getUser();
        Status status = null;
        NotificationEvent event = null;

        if (action == ApprovalAction.approve) {
            event = new NotificationEvent(
                    this, user.getUserUUID(), STAFF_APPROVED, staffApproval(user.getUserUUID(), action));
            status = statusHelperService.get(StatusEnum.DANCER_ACTIVE);
            user.setActive(true);
        } else if (action == ApprovalAction.reject) {
            status = statusHelperService.get(StatusEnum.DANCER_DENY_APPROVAL);
            user.setActive(false);
            event = new NotificationEvent(
                    this, user.getUserUUID(), STAFF_REJECTED, staffApproval(user.getUserUUID(), action));
        }

        dancer.setStatus(status);
        dancerRepository.save(dancer);
        if (event != null) {
            applicationEventPublisher.publishEvent(event);
        }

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
        Status status = null;
        NotificationEvent event = null;

        if (action == ApprovalAction.approve) {
            event = new NotificationEvent(
                    this, user.getUserUUID(), STAFF_APPROVED, staffApproval(user.getUserUUID(), action));
            status = statusHelperService.get(StatusEnum.CHOREOGRAPHER_ACTIVE);
            Status performanceStatus = statusHelperService.get(StatusEnum.PERFORMANCE_ACTIVE);
            user.setActive(true);
            
            // Set all performances of the choreographer to PERFORMANCE_ACTIVE
            Set<Performance> performances = choreography.getPerformances();
            if (performances != null && !performances.isEmpty()) {
                performances.forEach(performance -> performance.setStatus(performanceStatus));
            }
        } else if (action == ApprovalAction.reject) {
            status = statusHelperService.get(StatusEnum.CHOREOGRAPHER_DENY_APPROVAL);
            Status performanceStatus = statusHelperService.get(StatusEnum.PERFORMANCE_FLAGGED);
            user.setActive(false);
            
            // Set all performances of the choreographer to PERFORMANCE_FLAGGED
            Set<Performance> performances = choreography.getPerformances();
            if (performances != null && !performances.isEmpty()) {
                performances.forEach(performance -> performance.setStatus(performanceStatus));
            }
            
            event = new NotificationEvent(
                    this, user.getUserUUID(), STAFF_REJECTED, staffApproval(user.getUserUUID(), action));
        }

        choreography.setStatus(status);
        choreographyRepository.save(choreography);
        if (event != null) {
            applicationEventPublisher.publishEvent(event);
        }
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
                .filter(conversation -> conversation.getParticipants() != null
                        && conversation.getParticipants().size() == 2)
                .flatMap(conversation -> chatService.getMessages(conversation.getId()).stream())
                .toList();
    }

    @Override
    public ComplainConversationResponse getComplainChat(Long user1, Long user2) {
        User byUser = userRepository
                .findUserById(user1)
                .orElseThrow(() -> new ApplicationException(ErrorConstant.USER_NOT_FOUND));
        User toUser = userRepository
                .findUserById(user2)
                .orElseThrow(() -> new ApplicationException(ErrorConstant.USER_NOT_FOUND));

        String participantHash = generateParticipantHash(List.of(byUser.getUserUUID(), toUser.getUserUUID()));

        Conversation conversation = conversationRepository
                .findByParticipantsHash(participantHash)
                .orElseThrow(() -> new ApplicationException(ErrorConstant.CONVERSATION_NOT_FOUND));

        List<ChatMessage> chatMessages =
                chatRepository.findAllByConversationIdOrderByCreatedDateAsc(conversation.getId());
        List<ChatMessageResponse> mappedChatMessages =
                chatMessages.stream().map(ChatMessageMapper::build).toList();

        return ComplainConversationResponse.builder()
                .id(conversation.getId())
                .title(String.format("Đoạn chat của %s và %s", byUser.getName(), toUser.getName()))
                .participantsHash(conversation.getParticipantsHash())
                .messages(mappedChatMessages)
                .build();
    }

    private String generateParticipantHash(List<String> ids) {
        String rawUserUUID = ids.stream().sorted().collect(Collectors.joining("_"));

        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");

            byte[] hashBytes = digest.digest(rawUserUUID.getBytes(StandardCharsets.UTF_8));

            return Base64.getUrlEncoder().withoutPadding().encodeToString(hashBytes);
        } catch (NoSuchAlgorithmException e) {
            return rawUserUUID;
        }
    }
}
