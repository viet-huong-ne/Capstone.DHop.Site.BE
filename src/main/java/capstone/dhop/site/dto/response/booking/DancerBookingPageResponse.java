package capstone.dhop.site.dto.response.booking;

import java.util.List;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Builder
public class DancerBookingPageResponse {
    private int pageNo;
    private int pageSize;
    private int totalPage;
    private long totalElements;
    private List<DancerBookingResponse> items;
}

