package capstone.dhop.site.dto.request.chat;

import capstone.dhop.site.model.enums.ConversationType;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.util.List;
import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
public class ConversationRequest {

    private ConversationType type;

    @Size(min = 1)
    @NotNull
    private List<String> participantIds;
}
