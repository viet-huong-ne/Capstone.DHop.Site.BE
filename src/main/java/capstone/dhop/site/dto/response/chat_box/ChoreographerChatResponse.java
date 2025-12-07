package capstone.dhop.site.dto.response.chat_box;

import capstone.dhop.site.model.Area;
import capstone.dhop.site.model.Choreography;
import capstone.dhop.site.model.DanceType;
import lombok.Builder;
import lombok.Getter;

import java.util.List;

@Getter
@Builder
public class ChoreographerChatResponse {
    private Long id;
    private String nickName;
    private Integer yearExperience;
    private List<String> danceTypes;
    private List<String> areas;

    public static ChoreographerChatResponse of(Choreography res) {
        return ChoreographerChatResponse.builder()
                .id(res.getId())
                .nickName(res.getNickName())
                .yearExperience(res.getYearExperience())
                .danceTypes(res.getDanceTypes().stream().map(DanceType::getType).toList())
                .areas(res.getAreas().stream().map(Area::getWard).toList())
                .build();
    }
}
