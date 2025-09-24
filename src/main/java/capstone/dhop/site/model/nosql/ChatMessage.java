package capstone.dhop.site.model.nosql;

import java.time.Instant;
import lombok.*;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;
import org.springframework.data.mongodb.core.mapping.MongoId;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Document(collection = "chat_messages")
public class ChatMessage {
    @MongoId
    private String id;

    @Indexed
    private String conversationId;

    private String message;

    private ParticipantInfo sender;

    @Indexed
    private Instant createdDate;
}
