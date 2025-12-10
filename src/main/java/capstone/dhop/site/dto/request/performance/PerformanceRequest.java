package capstone.dhop.site.dto.request.performance;

import capstone.dhop.site.exception.ErrorConstant;
import capstone.dhop.site.exception.ErrorKey;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Builder;
import lombok.Getter;

import java.util.List;

@Getter
@Builder
public class PerformanceRequest {

    @NotBlank
    @ErrorKey(@ErrorKey.Mapping(constraint = NotBlank.class, error = ErrorConstant.PERFORMANCE_NOT_BLANK))
    private String description;

    @Size(min = 1)
    @ErrorKey(@ErrorKey.Mapping(constraint = Size.class, error = ErrorConstant.PERFORMANCE_IMAGE_SIZE))
    private List<String> images;

    @Size(min = 1)
    @ErrorKey(@ErrorKey.Mapping(constraint = Size.class, error = ErrorConstant.PERFORMANCE_VIDEOS_SIZE))
    private List<String> videos;
}
