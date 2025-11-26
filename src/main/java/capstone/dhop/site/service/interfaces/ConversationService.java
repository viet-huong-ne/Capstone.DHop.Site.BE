package capstone.dhop.site.service.interfaces;

import capstone.dhop.site.dto.request.chat.ConversationRequest;
import capstone.dhop.site.dto.request.chat.SearchUserRequest;
import capstone.dhop.site.dto.response.chat.ConversationResponse;
import capstone.dhop.site.dto.response.chat.ConversationSearchResult;

import java.util.List;

public interface ConversationService {

    List<ConversationResponse> myConversations();

    ConversationResponse create(ConversationRequest request);

    ConversationResponse getConversation(String conversationId);

    List<ConversationSearchResult> search(SearchUserRequest request);

    void updateParticipantsInfo(String userUUID, String newAvatar, String newName);

    void reportConversation(String conversationId);
}
