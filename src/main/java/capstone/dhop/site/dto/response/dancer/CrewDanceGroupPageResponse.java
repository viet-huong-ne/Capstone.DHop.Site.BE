package capstone.dhop.site.dto.response.dancer;

import java.util.List;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Builder
public class CrewDanceGroupPageResponse {
    private int pageNo;
    private int pageSize;
    private int totalPage;
    private long totalElements;
    private List<CrewDanceGroupResponse> items;
}

