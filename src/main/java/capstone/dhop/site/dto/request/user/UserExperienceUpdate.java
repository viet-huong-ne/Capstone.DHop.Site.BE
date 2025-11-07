package capstone.dhop.site.dto.request.user;

import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
public class UserExperienceUpdate {
    private String title;
    private String subject;
    private String year;
}
