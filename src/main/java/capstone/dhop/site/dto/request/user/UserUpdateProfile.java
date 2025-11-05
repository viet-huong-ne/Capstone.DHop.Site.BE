package capstone.dhop.site.dto.request.user;

import java.io.Serializable;
import java.util.List;
import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
public class UserUpdateProfile implements Serializable {
    private String bio;
    private UserPerformanceUpdate performances;
    private UserAchievementsUpdate achievements;
    private List<UserExperienceUpdate> experiences;
}
