package capstone.dhop.site.service.interfaces;

import capstone.dhop.site.dto.request.area.AreaRequest;
import capstone.dhop.site.dto.response.area.AreaResponse;
import capstone.dhop.site.model.Area;

import java.util.List;
import java.util.Set;

public interface AreaService {

    List<AreaResponse> getAreas();

    void importAreas(String cityName, List<String> ward);

    AreaResponse createArea(AreaRequest request);

    void updateArea(Long id, AreaRequest request);

    void disableArea(Long id);

    List<AreaResponse> getAllAreaCity();

    AreaResponse getAreaById(Long id);

    Set<Area> findBatchArea(List<Long> ids);
}
