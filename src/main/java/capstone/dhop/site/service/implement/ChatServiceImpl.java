package capstone.dhop.site.service.implement;

import capstone.dhop.site.dto.request.ChatMessageRequest;
import capstone.dhop.site.dto.response.ChatMessageResponse;
import capstone.dhop.site.exception.ApplicationException;
import capstone.dhop.site.exception.ErrorConstant;
import capstone.dhop.site.model.User;
import capstone.dhop.site.model.nosql.ChatMessage;
import capstone.dhop.site.model.nosql.Conversation;
import capstone.dhop.site.model.nosql.ParticipantInfo;
import capstone.dhop.site.model.nosql.Session;
import capstone.dhop.site.repository.UserRepository;
import capstone.dhop.site.repository.nosql.ChatRepository;
import capstone.dhop.site.repository.nosql.ConversationRepository;
import capstone.dhop.site.repository.nosql.SessionRepository;
import capstone.dhop.site.service.interfaces.ChatService;
import capstone.dhop.site.service.interfaces.UserService;
import com.corundumstudio.socketio.SocketIOServer;

import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
@Slf4j(topic = "Chat Message Service")
public class ChatServiceImpl implements ChatService {
    private final ConversationRepository conversationRepository;
    private final ChatRepository chatRepository;
    private final SocketIOServer socketIOServer;
    private final UserRepository userRepository;
    private final SessionRepository sessionRepository;
    private final ObjectMapper objectMapper;

    @Override
    public List<ChatMessageResponse> getMessages(String conversationId) {
        String currentUserUUID =
                SecurityContextHolder.getContext().getAuthentication().getName();

        Conversation conversation = conversationRepository
                .findById(conversationId)
                .orElseThrow(() -> new ApplicationException(ErrorConstant.CONVERSATION_NOT_FOUND));

        validateConversationId(conversation, currentUserUUID);

        return chatRepository.findAllByConversationIdOrderByCreatedDateAsc(conversationId).stream()
                .map(this::mapToResponse)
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

        ChatMessage chatMessage = chatRepository.save(ChatMessage.builder()
                .conversationId(request.getConversationId())
                .message(request.getMessage())
                .sender(ParticipantInfo.builder()
                        .name(currentUser.getName())
                        .avatar(currentUser.getAvatar())
                        .userUUID(currentUser.getUserUUID())
                        .build())
                .createdDate(Instant.now())
                .build());
        // Publish message to the current conversation room

        List<String> userUUIDList = conversation.getParticipants().stream().map(ParticipantInfo::getUserUUID).toList();

        Map<String, Session> sessionMap = sessionRepository.findAllByUserUUIDIn(userUUIDList)
                .stream()
                .collect(Collectors.toMap(
                        Session::getSessionId,
                        Function.identity()
                ));

        ChatMessageResponse chatMessageResponse = mapToResponse(chatMessage);
        socketIOServer.getAllClients().forEach(client -> {
            Session session = sessionMap.get(client.getSessionId().toString());

            if (Objects.nonNull(session)) {
                String message = null;
                try {
                    chatMessageResponse.setMe(session.getUserUUID().equals(currentUserUUID));
                    message = objectMapper.writeValueAsString(chatMessageResponse);
                    client.sendEvent("message", message);
                    log.info("Message {}", message);
                } catch (JsonProcessingException e) {
                    throw new RuntimeException(e);
                }
            }
        });
        return mapToResponse(chatMessage);
    }

    private static void validateConversationId(Conversation conversation, String currentUserUUID) {
        conversation.getParticipants().stream()
                .filter(participant -> participant.getUserUUID().equals(currentUserUUID))
                .findAny()
                .orElseThrow(() -> new ApplicationException(ErrorConstant.CONVERSATION_NOT_FOUND));
    }

    private ChatMessageResponse mapToResponse(ChatMessage chat) {
        if (chat == null) {
            return null;
        }

        String currentUserUUID =
                SecurityContextHolder.getContext().getAuthentication().getName();

        ChatMessageResponse response = new ChatMessageResponse();
        response.setId(chat.getId());
        response.setMessage(chat.getMessage());
        response.setSender(chat.getSender());
        response.setCreatedDate(chat.getCreatedDate().toString());
        response.setConversationId(chat.getConversationId());
        response.setMe(chat.getSender().getUserUUID().equals(currentUserUUID));

        return response;
    }
}
