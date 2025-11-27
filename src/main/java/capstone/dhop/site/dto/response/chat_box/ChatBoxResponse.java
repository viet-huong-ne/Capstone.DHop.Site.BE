package capstone.dhop.site.dto.response.chat_box;

import java.util.List;
import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class ChatBoxResponse {
    private String reply;
    private boolean recommendation;
    private List<?> items;
}
