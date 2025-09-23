package capstone.dhop.site.dto.response;

import java.io.Serializable;
import lombok.Builder;
import lombok.Getter;

/** DTO for {@link capstone.dhop.site.model.User} */
@Getter
@Builder
public class UserResponse implements Serializable {
    Long id;
    String userUUID;
    Integer age;
    String avatar;
    String email;
    String name;
    String phone;
    boolean active;
}
