package capstone.dhop.site.model.nosql;

import capstone.dhop.site.model.enums.ConversationType;
import lombok.*;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;
import org.springframework.data.mongodb.core.mapping.MongoId;

import java.time.Instant;
import java.util.List;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Document(collection = "conversation")
public class Conversation {

    @MongoId
    private String id;

    private ConversationType type;

    @Indexed(unique = true)
    private String participantsHash;

    private List<ParticipantInfo> participants;

    @Builder.Default
    private boolean report = false;

    private Instant createdDate;

    private Instant modifiedDate;
}
