package capstone.dhop.site.service.interfaces;

import capstone.dhop.site.dto.request.ConversationRequest;
import capstone.dhop.site.dto.response.ConversationResponse;
import java.util.List;

public interface ConversationService {

    List<ConversationResponse> myConversations();

    ConversationResponse create(ConversationRequest request);
}
