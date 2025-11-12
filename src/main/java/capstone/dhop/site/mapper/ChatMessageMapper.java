package capstone.dhop.site.mapper;

import capstone.dhop.site.dto.request.chat.ChatMessageRequest;
import capstone.dhop.site.dto.response.chat.ChatMessageResponse;
import capstone.dhop.site.model.User;
import capstone.dhop.site.model.nosql.ChatMessage;
import capstone.dhop.site.model.nosql.ParticipantInfo;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;

import java.time.Instant;

@Component
public class ChatMessageMapper {
    public static ChatMessageResponse build(ChatMessage chat) {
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

    public static ChatMessage build(ChatMessageRequest request, User currentUser) {
        return ChatMessage.builder()
                .conversationId(request.getConversationId())
                .message(request.getMessage())
                .sender(ParticipantInfo.builder()
                        .name(currentUser.getName())
                        .avatar(currentUser.getAvatar())
                        .userUUID(currentUser.getUserUUID())
                        .build())
                .createdDate(Instant.now())
                .build();
    }
}
