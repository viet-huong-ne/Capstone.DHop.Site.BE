package capstone.dhop.site.dto.request.chat;

import jakarta.validation.constraints.NotBlank;
import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
public class ChatMessageRequest {

    @NotBlank
    private String conversationId;

    @NotBlank
    private String message;
}
