package capstone.dhop.site.dto.response.chat;

import capstone.dhop.site.model.nosql.ChatMessage;
import capstone.dhop.site.model.nosql.ParticipantInfo;
import lombok.*;

import java.time.Instant;
import java.util.List;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ConversationResponse {

    private String id;

    private String type;

    private String participantsHash;

    private String conversationAvatar;

    private String conversationName;

    private List<ParticipantInfo> participants;

    private String lastMessage;

    private Instant modifiedDate;
}
