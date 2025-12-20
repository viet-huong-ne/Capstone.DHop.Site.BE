package capstone.dhop.site.dto.response.chat;

import lombok.*;

import java.util.List;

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
