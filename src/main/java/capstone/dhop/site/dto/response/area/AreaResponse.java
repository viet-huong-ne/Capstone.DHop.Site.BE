package capstone.dhop.site.dto.response.area;

import capstone.dhop.site.model.Area;
import lombok.*;

@Getter
@Builder
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class AreaResponse {

    private Long id;

    private String city;

    private String ward;

    public static AreaResponse from(Area area) {
        return AreaResponse.builder()
                .id(area.getId())
                .city(area.getCity())
                .ward(area.getWard())
                .build();
    }
}
