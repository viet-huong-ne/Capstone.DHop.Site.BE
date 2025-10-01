package capstone.dhop.site.model.nosql;

import java.time.Instant;
import lombok.*;
import org.springframework.data.mongodb.core.mapping.Document;
import org.springframework.data.mongodb.core.mapping.MongoId;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Document(collection = "sessions")
public class Session {

    @MongoId
    private String id;

    private String sessionId;

    private String userUUID;

    private Instant createdAt;
}
