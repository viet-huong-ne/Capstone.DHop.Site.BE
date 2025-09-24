package capstone.dhop.site.service.implement;

import capstone.dhop.site.dto.request.ChatMessageRequest;
import capstone.dhop.site.dto.response.ChatMessageResponse;
import capstone.dhop.site.exception.ApplicationException;
import capstone.dhop.site.exception.ErrorConstant;
import capstone.dhop.site.model.User;
import capstone.dhop.site.model.nosql.ChatMessage;
import capstone.dhop.site.model.nosql.ParticipantInfo;
import capstone.dhop.site.repository.UserRepository;
import capstone.dhop.site.repository.nosql.ChatMessageRepository;
import capstone.dhop.site.repository.nosql.ConversationRepository;
import capstone.dhop.site.service.interfaces.ChatMessageService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j(topic = "Chat Message Service")
public class ChatMessageServiceImpl implements ChatMessageService {
    private final ConversationRepository conversationRepository;
    private final UserRepository userRepository;
    private final ChatMessageRepository chatMessageRepository;

    @Override
    public List<ChatMessageResponse> getMessages(String conversationId) {
        String currentUserUUID = SecurityContextHolder.getContext().getAuthentication().getName();

        //Validate conversation id
        conversationRepository.findById(conversationId)
                .orElseThrow(() -> new ApplicationException(ErrorConstant.CONVERSATION_NOT_FOUND))
                .getParticipants()
                .stream()
                .filter(participant -> participant.getUserUUID().equals(currentUserUUID))
                .findAny()
                .orElseThrow(() -> new ApplicationException(ErrorConstant.CONVERSATION_NOT_FOUND));

        return chatMessageRepository.findAllByConversationIdOrderByCreatedDateDesc(conversationId)
                .stream()
                .map(this::mapToResponse)
                .toList();
    }


    @Override
    public ChatMessageResponse sendMessage(ChatMessageRequest request) {
        String currentUserUUID = SecurityContextHolder.getContext().getAuthentication().getName();

        //Validate conversation id
        conversationRepository.findById(request.getConversationId())
                .orElseThrow(() -> new ApplicationException(ErrorConstant.CONVERSATION_NOT_FOUND))
                .getParticipants()
                .stream()
                .filter(participant -> participant.getUserUUID().equals(currentUserUUID))
                .findAny()
                .orElseThrow(() -> new ApplicationException(ErrorConstant.CONVERSATION_NOT_FOUND));

        User user = userRepository.findByUserUUID(currentUserUUID)
                .orElseThrow(() -> new ApplicationException(ErrorConstant.USER_NOT_FOUND));

        ParticipantInfo participantInfo = ParticipantInfo.builder()
                .name(user.getName())
                .avatar(user.getAvatar())
                .userUUID(user.getUserUUID())
                .build();

        ChatMessage chatMessage = ChatMessage.builder()
                .conversationId(request.getConversationId())
                .message(request.getMessage())
                .sender(participantInfo)
                .createdDate(Instant.now())
                .build();

        chatMessageRepository.save(chatMessage);

        return mapToResponse(chatMessage);
    }

    private ChatMessageResponse mapToResponse(ChatMessage chat) {
        if (chat == null) {
            return null;
        }

        String currentUserUUID = SecurityContextHolder.getContext().getAuthentication().getName();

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
