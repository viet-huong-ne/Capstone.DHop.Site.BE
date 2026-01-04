package capstone.dhop.site.dto.request.booking;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

/**
 * DTO mô tả từng tiết mục (act) trong buổi diễn của booking DANCER.
 *
 * <p>Mỗi act tương ứng với một bài hát/kịch bản cụ thể cùng:
 * <ul>
 *     <li>Thể loại nhảy</li>
 *     <li>Thời lượng (phút)</li>
 *     <li>Mô tả yêu cầu</li>
 *     <li>Thứ tự biểu diễn</li>
 * </ul>
 */
@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@JsonIgnoreProperties(ignoreUnknown = true) // Ignore unknown fields như desiredSongLinks từ FE
public class ActItemRequest {

    @NotNull(message = "Tên bài hát không được để trống")
    @Size(max = 255, message = "Tên bài hát không được vượt quá 255 ký tự")
    @Schema(example = "Flower - Jisoo", description = "Tên bài hát / tiết mục")
    private String songName;

    @NotNull(message = "Dance Type ID không được để trống")
    @Positive(message = "Dance Type ID phải là số dương")
    @Schema(example = "1", description = "ID thể loại nhảy của act này")
    private Long danceTypeId;

    @NotNull(message = "Thời lượng act không được để trống")
    @Positive(message = "Thời lượng act phải là số dương (phút)")
    @Schema(example = "5", description = "Thời lượng tiết mục (phút)")
    private Integer durationMinutes;

    @Size(max = 2000, message = "Mô tả không được vượt quá 2000 ký tự")
    @Schema(example = "Nhảy cover đúng MV, đội hình 5 người", description = "Mô tả chi tiết yêu cầu cho act này")
    private String description;

    @Size(max = 1000, message = "Link tham khảo không được vượt quá 1000 ký tự")
    @Schema(example = "https://youtube.com/watch?v=example", description = "Link video mẫu / tham khảo phong cách nhảy")
    private String referenceLink;

    @NotNull(message = "Thứ tự diễn không được để trống")
    @Positive(message = "Thứ tự diễn phải là số dương")
    @Schema(example = "1", description = "Thứ tự diễn trong chương trình (1 = mở màn, 2 = tiếp theo, ...)")
    private Integer orderIndex;
}
