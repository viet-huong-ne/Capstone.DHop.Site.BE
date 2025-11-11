package capstone.dhop.site.dto.response.chat;

import lombok.Builder;
import lombok.Getter;

import java.time.Instant;

@Getter
@Builder
public class ConversationSearchResult {
    private String conversationId;

    private String userUUID;
    private String name;
    private String avatar;
    private String role;

    private Instant modifiedDate;
}

