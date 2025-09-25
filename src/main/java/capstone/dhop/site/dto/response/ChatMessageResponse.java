package capstone.dhop.site.dto.response;

import capstone.dhop.site.model.nosql.ParticipantInfo;
import java.time.Instant;
import lombok.*;

@Getter
@Setter
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class ChatMessageResponse {

    private String id;

    private String conversationId;

    private boolean me;

    private String message;

    private ParticipantInfo sender;

    private Instant createdDate;
}
