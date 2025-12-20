package capstone.dhop.site.dto.response.chat;

import java.util.List;
import lombok.*;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ComplainConversationResponse {
    private String id;

    private String title;

    private String participantsHash;

    private List<ChatMessageResponse> messages;
}
