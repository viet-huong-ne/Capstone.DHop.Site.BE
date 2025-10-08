package capstone.dhop.site.dto.request.extra.service;

import lombok.Data;

import java.math.BigDecimal;
@Data
public class UpdateExtraServiceRequest {
    private Long id;
    private String name;
    private String description;
    private BigDecimal price;
}
