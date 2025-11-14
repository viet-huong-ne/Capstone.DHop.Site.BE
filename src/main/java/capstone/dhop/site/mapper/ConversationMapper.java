package capstone.dhop.site.mapper;

import capstone.dhop.site.dto.request.chat.ConversationRequest;
import capstone.dhop.site.dto.response.chat.ConversationResponse;
import capstone.dhop.site.model.User;
import capstone.dhop.site.model.nosql.ChatMessage;
import capstone.dhop.site.model.nosql.Conversation;
import capstone.dhop.site.model.nosql.ParticipantInfo;
import capstone.dhop.site.repository.nosql.ChatRepository;
import java.time.Instant;
import java.util.List;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;

@Component
public class ConversationMapper {
    public static ConversationResponse build(Conversation conversation, ChatRepository chatRepository) {
        if (conversation == null) {
            return null;
        }

        ChatMessage lastMessage =
                chatRepository.findTopByConversationIdOrderByCreatedDateDesc(conversation.getId()).stream()
                        .findFirst()
                        .orElse(null);

        String currentUserUUID =
                SecurityContextHolder.getContext().getAuthentication().getName();

        List<ParticipantInfo> participants = conversation.getParticipants();

        ConversationResponse conversationResponse = new ConversationResponse();
        conversationResponse.setId(conversation.getId());
        conversationResponse.setParticipantsHash(conversation.getParticipantsHash());
        conversationResponse.setParticipants(participants);

        if (lastMessage != null) {
            conversationResponse.setLastMessage(
                    lastMessage.getMessage() != null
                                    && !lastMessage.getMessage().isEmpty()
                            ? lastMessage.getMessage()
                            : "");

            conversationResponse.setModifiedDate(lastMessage.getCreatedDate());
        } else {
            conversationResponse.setLastMessage("");
            conversationResponse.setModifiedDate(conversation.getCreatedDate());
        }

        participants.stream()
                .filter(participantInfo -> !currentUserUUID.equals(participantInfo.getUserUUID()))
                .findFirst()
                .ifPresent(participantInfo -> {
                    conversationResponse.setConversationAvatar(participantInfo.getAvatar());
                    conversationResponse.setConversationName(participantInfo.getName());
                });

        return conversationResponse;
    }

    public static ParticipantInfo buildParticipantInfo(User participantInfo) {
        return ParticipantInfo.builder()
                .userUUID(participantInfo.getUserUUID())
                .avatar(participantInfo.getAvatar())
                .name(participantInfo.getName())
                .build();
    }

    public static Conversation buildConversation(
            ConversationRequest request, String participantHash, List<ParticipantInfo> participantInfos) {
        return Conversation.builder()
                .type(request.getType())
                .participantsHash(participantHash)
                .modifiedDate(Instant.now())
                .createdDate(Instant.now())
                .participants(participantInfos)
                .build();
    }
}
