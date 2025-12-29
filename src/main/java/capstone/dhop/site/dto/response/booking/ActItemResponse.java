package capstone.dhop.site.dto.response.booking;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * DTO trả về chi tiết từng act (tiết mục) trong booking DANCER.
 */
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ActItemResponse {

    @Schema(example = "1", description = "ID của act item")
    private Long id;

    @Schema(example = "Flower - Jisoo", description = "Tên bài hát / tiết mục")
    private String songName;

    @Schema(example = "1", description = "ID thể loại nhảy")
    private Long danceTypeId;

    @Schema(example = "K-Pop", description = "Tên thể loại nhảy")
    private String danceTypeName;

    @Schema(example = "5", description = "Thời lượng tiết mục (phút)")
    private Integer durationMinutes;

    @Schema(example = "Nhảy cover đúng MV, đội hình 5 người", description = "Mô tả chi tiết yêu cầu cho act này")
    private String description;

    @Schema(example = "https://youtube.com/watch?v=example", description = "Link video mẫu / tham khảo phong cách nhảy")
    private String referenceLink;

    @Schema(example = "1", description = "Thứ tự diễn trong chương trình (1 = mở màn, 2 = tiếp theo, ...)")
    private Integer orderIndex;
}
