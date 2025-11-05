package capstone.dhop.site.dto.request.user;

import java.util.List;
import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
public class UserAchievementsUpdate {
    private List<String> achievements;
}
