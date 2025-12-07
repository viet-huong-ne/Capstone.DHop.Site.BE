package capstone.dhop.site.mapper;

import capstone.dhop.site.dto.request.danceType.DanceTypeRequest;
import capstone.dhop.site.dto.response.DanceTypeResponse;
import capstone.dhop.site.model.DanceType;
import org.springframework.stereotype.Component;

@Component
public class DanceTypeMapper {
    public static DanceTypeResponse build(DanceType danceType) {
        return DanceTypeResponse.builder()
                .id(danceType.getId())
                .type(danceType.getType())
                .description(danceType.getDescription())
                .status(danceType.getStatus().getStatusName())
                .statusDescription(danceType.getStatus().getDescription())
                .build();
    }

    public static DanceType to(DanceTypeRequest request) {
        return DanceType.builder()
                .type(request.getType())
                .description(request.getDescription())
                .build();
    }

    public static DanceType update(DanceType danceType, DanceTypeRequest request) {
        danceType.setType(request.getType());
        danceType.setDescription(request.getDescription());
        return danceType;
    }
}
