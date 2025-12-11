package capstone.dhop.site.dto.response.chat_box;

import capstone.dhop.site.model.Area;
import capstone.dhop.site.model.DanceType;
import capstone.dhop.site.model.Dancer;
import lombok.Builder;
import lombok.Getter;

import java.util.List;

@Getter
@Builder
public class DanceChatResponse {
    private Long id;
    private String danceCrewName;
    private String avatar;
    private Integer yearExperience;
    private Integer teamSize;
    private List<String> danceTypes;
    private List<String> areas;

    public static DanceChatResponse of(Dancer res) {
        return DanceChatResponse.builder()
                .id(res.getId())
                .avatar(res.getUser() != null ? res.getUser().getAvatar() : null)
                .danceCrewName(res.getDanceCrewName())
                .yearExperience(res.getYearExperience())
                .danceTypes(res.getDanceTypes().stream().map(DanceType::getType).toList())
                .areas(res.getAreas().stream().map(Area::getWard).toList())
                .build();
    }
}
