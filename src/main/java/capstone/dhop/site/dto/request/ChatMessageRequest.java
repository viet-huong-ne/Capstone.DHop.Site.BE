package capstone.dhop.site.dto.request;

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
