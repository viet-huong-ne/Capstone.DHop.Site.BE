package capstone.dhop.site.event;

import lombok.Getter;
import org.springframework.context.ApplicationEvent;

@Getter
public class UserLoginEvent extends ApplicationEvent {
    private final String userUUID;
    private final String email;
    private final String message;

    public UserLoginEvent(Object source, String userUUID, String email, String message) {
        super(source);
        this.userUUID = userUUID;
        this.email = email;
        this.message = message;
    }
}
