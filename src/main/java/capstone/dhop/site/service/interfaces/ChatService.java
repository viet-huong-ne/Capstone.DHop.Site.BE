package capstone.dhop.site.service.interfaces;

import capstone.dhop.site.dto.request.chat.ChatMessageRequest;
import capstone.dhop.site.dto.response.chat.ChatMessageResponse;
import java.util.List;

public interface ChatService {

    ChatMessageResponse sendMessage(ChatMessageRequest request);

    List<ChatMessageResponse> getMessages(String conversationId);
}
