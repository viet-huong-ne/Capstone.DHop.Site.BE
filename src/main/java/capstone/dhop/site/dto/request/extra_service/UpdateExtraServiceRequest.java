package capstone.dhop.site.dto.request.extra_service;

import java.math.BigDecimal;
import lombok.Data;

@Data
public class UpdateExtraServiceRequest {
    private Long id;
    private String name;
    private String description;
    private BigDecimal price;
}
