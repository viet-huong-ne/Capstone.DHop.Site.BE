package capstone.dhop.site.dto.request.chat;

import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
public class SearchUserRequest {
    private String keyword;
}
