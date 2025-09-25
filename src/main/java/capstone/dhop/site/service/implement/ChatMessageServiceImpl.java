package capstone.dhop.site.service.implement;

import capstone.dhop.site.dto.request.ChatMessageRequest;
import capstone.dhop.site.dto.response.ChatMessageResponse;
import capstone.dhop.site.exception.ApplicationException;
import capstone.dhop.site.exception.ErrorConstant;
import capstone.dhop.site.model.User;
import capstone.dhop.site.model.nosql.ChatMessage;
import capstone.dhop.site.model.nosql.ParticipantInfo;
import capstone.dhop.site.repository.nosql.ChatMessageRepository;
import capstone.dhop.site.repository.nosql.ConversationRepository;
import capstone.dhop.site.service.interfaces.ChatMessageService;
import capstone.dhop.site.service.interfaces.UserService;
import com.corundumstudio.socketio.SocketIOServer;
import java.time.Instant;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
@Slf4j(topic = "Chat Message Service")
public class ChatMessageServiceImpl implements ChatMessageService {
    private final ConversationRepository conversationRepository;
    private final ChatMessageRepository chatMessageRepository;
    private final SocketIOServer socketIOServer;
    private final UserService userService;

    @Override
    public List<ChatMessageResponse> getMessages(String conversationId) {
        String currentUserUUID =
                SecurityContextHolder.getContext().getAuthentication().getName();

        // Validate conversation id
        conversationRepository
                .findById(conversationId)
                .orElseThrow(() -> new ApplicationException(ErrorConstant.CONVERSATION_NOT_FOUND))
                .getParticipants()
                .stream()
                .filter(participant -> participant.getUserUUID().equals(currentUserUUID))
                .findAny()
                .orElseThrow(() -> new ApplicationException(ErrorConstant.CONVERSATION_NOT_FOUND));

        return chatMessageRepository.findAllByConversationIdOrderByCreatedDateDesc(conversationId).stream()
                .map(this::mapToResponse)
                .toList();
    }

    @Override
    public ChatMessageResponse sendMessage(ChatMessageRequest request) {
        String currentUserUUID =
                SecurityContextHolder.getContext().getAuthentication().getName();

        User currentUser = userService.getCurrentUser(currentUserUUID);
        // Validate conversation id
        validationConversationId(request, currentUserUUID);

        ParticipantInfo participantInfo = ParticipantInfo.builder()
                .name(currentUser.getName())
                .avatar(currentUser.getAvatar())
                .userUUID(currentUser.getUserUUID())
                .build();

        ChatMessage chatMessage = ChatMessage.builder()
                .conversationId(request.getConversationId())
                .message(request.getMessage())
                .sender(participantInfo)
                .createdDate(Instant.now())
                .build();

        CompletableFuture.runAsync(() -> {
            chatMessageRepository.save(chatMessage);
            log.info("Chat message sent to user {}", currentUser.getName());
        });

        // Publish message to the current conversation room
        //        socketIOServer.getRoomOperations(request.getConversationId())
        //                .sendEvent("message", chatMessage.getMessage());
        socketIOServer.getAllClients().forEach(chatClient -> {
            chatClient.sendEvent("message", chatMessage.getMessage());
        });

        return mapToResponse(chatMessage);
    }

    private void validationConversationId(ChatMessageRequest request, String currentUserUUID) {
        conversationRepository
                .findById(request.getConversationId())
                .orElseThrow(() -> new ApplicationException(ErrorConstant.CONVERSATION_NOT_FOUND))
                .getParticipants()
                .stream()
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
        response.setCreatedDate(chat.getCreatedDate());
        response.setConversationId(chat.getConversationId());
        response.setMe(chat.getSender().getUserUUID().equals(currentUserUUID));

        return response;
    }
}
