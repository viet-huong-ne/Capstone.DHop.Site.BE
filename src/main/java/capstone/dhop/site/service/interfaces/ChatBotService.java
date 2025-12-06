package capstone.dhop.site.service.interfaces;

import capstone.dhop.site.dto.response.chat_box.ChatBoxResponse;

public interface ChatBotService {

    ChatBoxResponse chatAndSearch(String userQuery);
}
