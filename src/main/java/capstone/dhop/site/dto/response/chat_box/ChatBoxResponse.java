package capstone.dhop.site.dto.response.chat_box;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.util.List;

@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ChatBoxResponse {
    private String type;
    private String message;
    private List<?> data;
}
