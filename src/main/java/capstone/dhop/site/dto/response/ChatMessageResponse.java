package capstone.dhop.site.dto.response;

import capstone.dhop.site.model.nosql.ParticipantInfo;
import lombok.*;

import java.time.Instant;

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
