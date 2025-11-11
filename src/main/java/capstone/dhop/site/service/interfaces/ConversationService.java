package capstone.dhop.site.service.interfaces;

import capstone.dhop.site.dto.request.chat.ConversationRequest;
import capstone.dhop.site.dto.response.chat.ConversationResponse;

import java.util.List;

public interface ConversationService {

    List<ConversationResponse> myConversations();

    ConversationResponse create(ConversationRequest request);

    List<ConversationResponse> searchConversation(String conversationName);

    void updateParticipantsInfo(String userUUID, String newAvatar, String newName);
}
