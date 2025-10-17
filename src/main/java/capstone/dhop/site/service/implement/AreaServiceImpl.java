package capstone.dhop.site.service.implement;

import capstone.dhop.site.dto.response.area.AreaResponse;
import capstone.dhop.site.exception.ApplicationException;
import capstone.dhop.site.exception.ErrorConstant;
import capstone.dhop.site.model.Area;
import capstone.dhop.site.model.enums.StatusEnum;
import capstone.dhop.site.repository.AreaRepository;
import capstone.dhop.site.service.interfaces.AreaService;
import capstone.dhop.site.service.interfaces.StatusHelperService;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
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
                .map(AreaResponse::from)
                .toList();
    }

    @Override
    public List<AreaResponse> getAreasByCity(String cityName) {
        return areaRepository.findAllByCityAndStatus(cityName, statusHelperService.get(StatusEnum.AREA_ACTIVE)).stream()
                .map(AreaResponse::from)
                .toList();
    }

    @Override
    public Set<Area> findBatchArea(List<Long> ids) {
        if (ids == null || ids.isEmpty()) {
            return Set.of();
        }

        Set<Long> uniqueIds = new HashSet<>(ids);

        List<Area> areasList = areaRepository.findAllById(uniqueIds);

        return new HashSet<>(areasList);
    }

    @Override
    public AreaResponse getAreaById(Long id) {
        return areaRepository
                .findById(id)
                .map(AreaResponse::from)
                .orElseThrow(() -> new ApplicationException(ErrorConstant.AREA_NOT_FOUND));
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
