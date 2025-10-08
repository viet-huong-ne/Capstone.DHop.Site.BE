package capstone.dhop.site.dto.response.chat;

import capstone.dhop.site.model.nosql.ParticipantInfo;
import java.time.Instant;
import java.util.List;
import lombok.*;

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

    private Instant createdDate;

    private Instant modifiedDate;
}
