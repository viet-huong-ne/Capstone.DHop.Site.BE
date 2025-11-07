package capstone.dhop.site.dto.request.user;

import lombok.Builder;
import lombok.Getter;

import java.io.Serializable;
import java.util.List;

@Getter
@Builder
public class UserUpdateProfile implements Serializable {
    private String bio;
    private UserPerformanceUpdate performances;
    private List<String> achievements;
    private List<UserExperienceUpdate> experiences;
}
