package capstone.dhop.site.dto.request.dancer;

import lombok.Builder;
import lombok.Getter;

import java.util.List;

@Getter
@Builder
public class CrewDanceGroupRequest {

    private Long dancerId;

    //Add many dancer at one time
    private List<String> dancerNames;
    //Add one dancer at one time
    private String dancerName;
    //Default status when dancer create first times in list
    private String defaultStatus;
}
