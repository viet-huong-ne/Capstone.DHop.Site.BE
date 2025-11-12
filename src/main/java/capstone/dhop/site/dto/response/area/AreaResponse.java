package capstone.dhop.site.dto.response.area;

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
}
