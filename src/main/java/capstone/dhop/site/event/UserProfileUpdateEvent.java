package capstone.dhop.site.event;

import lombok.Builder;
import lombok.Getter;
import org.springframework.context.ApplicationEvent;

@Getter
public class UserProfileUpdateEvent extends ApplicationEvent {
    private final String userUUID;
    private final String newAvatar;
    private final String newName;

    public UserProfileUpdateEvent(Object source, String userUUID, String newAvatar, String newName) {
        super(source);
        this.userUUID = userUUID;
        this.newAvatar = newAvatar;
        this.newName = newName;
    }
}
