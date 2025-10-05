package capstone.dhop.site.dto.request.extra.service;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
@Getter
@NoArgsConstructor
@AllArgsConstructor
public class ExtraServiceRequest {

    private String name;

    private String description;

    private BigDecimal price;
}
