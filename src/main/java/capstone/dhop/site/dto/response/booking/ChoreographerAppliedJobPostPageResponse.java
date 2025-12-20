package capstone.dhop.site.dto.response.booking;

import io.swagger.v3.oas.annotations.media.Schema;
import java.util.List;
import lombok.*;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Response phân trang cho danh sách Job Posts CHOREOGRAPHER mà biên đạo đã apply")
public class ChoreographerAppliedJobPostPageResponse {

    @Schema(description = "Số trang hiện tại (bắt đầu từ 1)", example = "1")
    private Integer pageNo;

    @Schema(description = "Số lượng items mỗi trang", example = "10")
    private Integer pageSize;

    @Schema(description = "Tổng số trang", example = "5")
    private Integer totalPage;

    @Schema(description = "Tổng số items", example = "50")
    private Integer totalElements;

    @Schema(description = "Danh sách job posts đã apply")
    private List<ChoreographerAppliedJobPostResponse> items;
}

