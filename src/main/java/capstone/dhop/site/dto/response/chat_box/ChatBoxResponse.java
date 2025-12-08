package capstone.dhop.site.dto.response.chat_box;

import java.util.List;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ChatBoxResponse {
    private String type;
    private String message;
    private List<?> data;
}
