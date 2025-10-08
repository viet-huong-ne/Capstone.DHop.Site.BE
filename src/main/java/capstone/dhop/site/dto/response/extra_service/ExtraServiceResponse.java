package capstone.dhop.site.dto.response.extra_service;

import java.math.BigDecimal;
import lombok.*;

@Data
@NoArgsConstructor
public class ExtraServiceResponse {
    private Long id;
    private String name;
    private String description;
    private BigDecimal price;
}
