package capstone.dhop.site.dto.response.dancer;

import java.util.List;
import java.util.Map;
import lombok.*;

@Builder
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class CrewReplacementOptionsResponse {
    private Long bookingId;
    private String bookingStatus;

    /**
     * Map<currentCrewId, List<availableReplacementCrews>>
     * Mỗi crew hiện tại có danh sách crew có thể thay thế
     */
    private Map<Long, List<CrewReplacementOption>> replacementOptions;

    /**
     * Tổng số crew hiện tại trong booking
     */
    private Integer currentCrewCount;

    /**
     * Tổng số crew có thể thay thế (tổng tất cả options)
     */
    private Integer totalReplacementOptions;
}
