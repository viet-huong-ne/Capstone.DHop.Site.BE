package capstone.dhop.site.service.interfaces;

import capstone.dhop.site.dto.response.AreaResponse;
import java.util.List;

public interface AreaService {

    List<AreaResponse> getAreas();

    void importAreas(String cityName, List<String> ward);

    List<AreaResponse> getAreasByCity(String cityName);
}
