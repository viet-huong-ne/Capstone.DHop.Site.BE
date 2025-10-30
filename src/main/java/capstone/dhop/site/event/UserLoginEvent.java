package capstone.dhop.site.event;

import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
public class UserLoginEvent {
    private String userUUID;
    private String email;
    private String message;
}
