package capstone.dhop.site.mapper;

import capstone.dhop.site.dto.request.area.AreaRequest;
import capstone.dhop.site.dto.response.area.AreaResponse;
import capstone.dhop.site.model.Area;
import org.springframework.stereotype.Component;

@Component
public class AreaMapper {
    public static AreaResponse from(Area area) {
        return AreaResponse.builder()
                .id(area.getId())
                .city(area.getCity())
                .ward(area.getWard())
                .build();
    }

    public static Area to(AreaRequest request) {
        return Area.builder()
                .city(request.getCity())
                .ward(request.getWard())
                .build();
    }
}
