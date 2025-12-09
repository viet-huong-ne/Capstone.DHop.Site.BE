package capstone.dhop.site.dto.request.chat_box;

import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
public class ChatBoxRequest {
    private String message;
}
