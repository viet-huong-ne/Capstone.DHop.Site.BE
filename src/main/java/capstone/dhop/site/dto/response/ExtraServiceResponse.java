package capstone.dhop.site.dto.response;

import lombok.*;

import java.math.BigDecimal;
@Data
@NoArgsConstructor
public class ExtraServiceResponse {
    private Long id;
    private String name;
    private String description;
    private BigDecimal price;
}
