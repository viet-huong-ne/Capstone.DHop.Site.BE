package capstone.dhop.site.dto.request.extra_service;

import java.math.BigDecimal;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter
@NoArgsConstructor
@AllArgsConstructor
public class ExtraServiceRequest {

    private String name;

    private String description;

    private BigDecimal price;
}
