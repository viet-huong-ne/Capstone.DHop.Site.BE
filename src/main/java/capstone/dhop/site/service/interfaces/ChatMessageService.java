package capstone.dhop.site.service.interfaces;

import capstone.dhop.site.dto.request.ChatMessageRequest;
import capstone.dhop.site.dto.response.ChatMessageResponse;

import java.util.List;

public interface ChatMessageService {

    ChatMessageResponse sendMessage(ChatMessageRequest request);

    List<ChatMessageResponse> getMessages(String conversationId);
}
