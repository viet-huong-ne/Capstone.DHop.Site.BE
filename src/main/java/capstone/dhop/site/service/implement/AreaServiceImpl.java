package capstone.dhop.site.service.implement;

import capstone.dhop.site.dto.response.area.AreaResponse;
import capstone.dhop.site.model.Area;
import capstone.dhop.site.model.enums.StatusEnum;
import capstone.dhop.site.repository.AreaRepository;
import capstone.dhop.site.service.interfaces.AreaService;
import capstone.dhop.site.service.interfaces.StatusHelperService;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.List;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
@Slf4j(topic = "Area Service")
public class AreaServiceImpl implements AreaService {

    private final AreaRepository areaRepository;
    private final StatusHelperService statusHelperService;

    @Override
    public List<AreaResponse> getAreas() {
        return areaRepository.findAllByStatus(statusHelperService.get(StatusEnum.AREA_ACTIVE)).stream()
                .map(area -> AreaResponse.builder()
                        .ward(area.getWard())
                        .city(area.getCity())
                        .build())
                .toList();
    }

    @Override
    public List<AreaResponse> getAreasByCity(String cityName) {
        return areaRepository.findAllByCityAndStatus(cityName, statusHelperService.get(StatusEnum.AREA_ACTIVE)).stream()
                .map(area -> AreaResponse.builder().ward(area.getWard()).build())
                .toList();
    }

    @Override
    public List<Area> findBatchArea(List<Long> ids) {
        if (ids == null || ids.isEmpty()) {
            return Collections.emptyList();
        }

        // Loại bỏ duplicates trước khi query
        List<Long> uniqueIds = new ArrayList<>(new LinkedHashSet<>(ids));
        return areaRepository.findAllById(uniqueIds);
    }

    @Override
    public void importAreas(String cityName, List<String> wards) {
        if (areaRepository.existsByCity(cityName)) {
            log.info("Skipping import areas, city already exists");
            return;
        }

        List<Area> areas = wards.stream()
                .map(wardName -> Area.builder()
                        .city(cityName)
                        .ward(wardName)
                        .status(statusHelperService.get(StatusEnum.AREA_ACTIVE))
                        .build())
                .toList();

        areaRepository.saveAll(areas);
        log.info("Successfully imported {} areas", areas.size());
    }
}
