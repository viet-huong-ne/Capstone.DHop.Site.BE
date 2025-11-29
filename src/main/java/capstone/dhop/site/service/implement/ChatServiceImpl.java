package capstone.dhop.site.service.implement;

import capstone.dhop.site.dto.request.chat.ChatMessageRequest;
import capstone.dhop.site.dto.response.chat.ChatMessageResponse;
import capstone.dhop.site.event.NotificationEvent;
import capstone.dhop.site.exception.ApplicationException;
import capstone.dhop.site.exception.ErrorConstant;
import capstone.dhop.site.mapper.ChatMessageMapper;
import capstone.dhop.site.mapper.NotificationMapper;
import capstone.dhop.site.model.User;
import capstone.dhop.site.model.enums.RoleEnum;
import capstone.dhop.site.model.nosql.ChatMessage;
import capstone.dhop.site.model.nosql.Conversation;
import capstone.dhop.site.model.nosql.ParticipantInfo;
import capstone.dhop.site.model.nosql.Session;
import capstone.dhop.site.repository.UserRepository;
import capstone.dhop.site.repository.nosql.ChatRepository;
import capstone.dhop.site.repository.nosql.ConversationRepository;
import capstone.dhop.site.repository.nosql.SessionRepository;
import capstone.dhop.site.service.interfaces.ChatService;
import com.corundumstudio.socketio.SocketIOServer;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.function.Function;
import java.util.stream.Collectors;

import static capstone.dhop.site.model.enums.NotificationEventEnum.CHAT_MESSAGE;

@Service
@RequiredArgsConstructor
@Slf4j(topic = "Chat Message Service")
class ChatServiceImpl implements ChatService {
    private final ConversationRepository conversationRepository;
    private final ChatRepository chatRepository;
    private final SocketIOServer socketIOServer;
    private final UserRepository userRepository;
    private final SessionRepository sessionRepository;
    private final ObjectMapper objectMapper;
    private final ApplicationEventPublisher applicationEventPublisher;

    @Override
    public List<ChatMessageResponse> getMessages(String conversationId) {
        String currentUserUUID =
                SecurityContextHolder.getContext().getAuthentication().getName();

        Conversation conversation = conversationRepository
                .findById(conversationId)
                .orElseThrow(() -> new ApplicationException(ErrorConstant.CONVERSATION_NOT_FOUND));

        validateConversationId(conversation, currentUserUUID);

        return chatRepository.findAllByConversationIdOrderByCreatedDateAsc(conversationId).stream()
                .map(ChatMessageMapper::build)
                .toList();
    }

    @Override
    public ChatMessageResponse sendMessage(ChatMessageRequest request) {
        String currentUserUUID =
                SecurityContextHolder.getContext().getAuthentication().getName();

        User currentUser = userRepository
                .findByUserUUID(currentUserUUID)
                .orElseThrow(() -> new ApplicationException(ErrorConstant.USER_NOT_FOUND));

        // Validate conversation id
        Conversation conversation = conversationRepository
                .findById(request.getConversationId())
                .orElseThrow(() -> new ApplicationException(ErrorConstant.CONVERSATION_NOT_FOUND));

        validateConversationId(conversation, currentUserUUID);

        ChatMessage chatMessage = chatRepository.save(ChatMessageMapper.build(request, currentUser));

        List<String> userUUIDList = conversation.getParticipants().stream()
                .map(ParticipantInfo::getUserUUID)
                .toList();

        Map<String, Session> sessionMap = sessionRepository.findAllByUserUUIDIn(userUUIDList).stream()
                .collect(Collectors.toMap(Session::getSessionId, Function.identity()));

        ChatMessageResponse chatMessageResponse = ChatMessageMapper.build(chatMessage);

        socketIOServer.getAllClients().forEach(client -> {
            Session session = sessionMap.get(client.getSessionId().toString());

            if (Objects.nonNull(session)) {
                String message;
                try {
                    chatMessageResponse.setMe(session.getUserUUID().equals(currentUserUUID));
                    message = objectMapper.writeValueAsString(chatMessageResponse);
                    client.sendEvent("message", message);
                } catch (JsonProcessingException e) {
                    throw new RuntimeException(e);
                }
            }
        });

        String receiverUUID = userUUIDList.stream()
                .filter(uuid -> !uuid.equals(currentUserUUID))
                .findFirst()
                .orElseThrow(() -> new ApplicationException(ErrorConstant.USER_NOT_FOUND));

        User receiver = userRepository.findByUserUUID(receiverUUID)
                .orElseThrow(() -> new ApplicationException(ErrorConstant.USER_NOT_FOUND));

        NotificationEvent event;
        if (receiver.hasRole(RoleEnum.CHOREOGRAPHY)) {
            event = new NotificationEvent(
                    this,
                    receiverUUID,
                    CHAT_MESSAGE,
                    NotificationMapper.newChatMessageSendToChoreographer(receiverUUID, conversation.getId())
            );
        } else if (receiver.hasRole(RoleEnum.DANCER)) {
            event = new NotificationEvent(
                    this,
                    receiverUUID,
                    CHAT_MESSAGE,
                    NotificationMapper.newChatMessageForDancer(receiverUUID, conversation.getId())
            );
        } else {
            event = new NotificationEvent(
                    this,
                    receiverUUID,
                    CHAT_MESSAGE,
                    NotificationMapper.newChatMessage(receiverUUID, conversation.getId())
            );
        }

        applicationEventPublisher.publishEvent(event);

        return ChatMessageMapper.build(chatMessage);
    }

    private static void validateConversationId(Conversation conversation, String currentUserUUID) {
        conversation.getParticipants().stream()
                .filter(participant -> participant.getUserUUID().equals(currentUserUUID))
                .findAny()
                .orElseThrow(() -> new ApplicationException(ErrorConstant.CONVERSATION_NOT_FOUND));
    }
}
