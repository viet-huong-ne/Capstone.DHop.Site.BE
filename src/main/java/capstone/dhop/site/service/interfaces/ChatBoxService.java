package capstone.dhop.site.service.interfaces;

import capstone.dhop.site.dto.response.chat_box.ChatBoxResponse;

public interface ChatBoxService {
    ChatBoxResponse chat(String message);
}
