package capstone.dhop.site.dto.request.area;

import capstone.dhop.site.exception.ErrorConstant;
import capstone.dhop.site.exception.ErrorKey;
import jakarta.validation.constraints.NotBlank;
import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
public class AreaRequest {
    @NotBlank
    @ErrorKey(@ErrorKey.Mapping(
            error = ErrorConstant.AREA_CITY_NOT_BLANK, constraint = NotBlank.class))
    private String city;

    @NotBlank
    @ErrorKey(@ErrorKey.Mapping(
            error = ErrorConstant.AREA_WARD_NOT_BLANK, constraint = NotBlank.class))
    private String ward;
}
