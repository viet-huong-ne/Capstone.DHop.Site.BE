package capstone.dhop.site.service.implement;

import capstone.dhop.site.constant.PermissionFactory;
import capstone.dhop.site.constant.PermissionRule;
import capstone.dhop.site.dto.request.area.AreaRequest;
import capstone.dhop.site.dto.response.area.AreaResponse;
import capstone.dhop.site.exception.ApplicationException;
import capstone.dhop.site.exception.ErrorConstant;
import capstone.dhop.site.model.Area;
import capstone.dhop.site.model.enums.StatusEnum;
import capstone.dhop.site.repository.AreaRepository;
import capstone.dhop.site.service.interfaces.AreaService;
import capstone.dhop.site.service.interfaces.StatusHelperService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

import static capstone.dhop.site.constant.PermissionFactory.BASE;
import static capstone.dhop.site.constant.PermissionFactory.TEAM_SIZE_LIMIT;

@Service
@RequiredArgsConstructor
@Slf4j(topic = "Area Service")
class AreaServiceImpl implements AreaService {

    private final AreaRepository areaRepository;
    private final StatusHelperService statusHelperService;

    @Override
    public List<AreaResponse> getAreas() {
        return areaRepository.findAllByStatus(statusHelperService.get(StatusEnum.AREA_ACTIVE)).stream()
                .map(AreaResponse::from)
                .toList();
    }

    @Override
    public AreaResponse createArea(AreaRequest request) {
        Area area = Area.builder()
                .city(request.getCity())
                .ward(request.getWard())
                .status(statusHelperService.get(StatusEnum.AREA_ACTIVE))
                .build();
        return AreaResponse.from(areaRepository.save(area));
    }

    @Override
    public List<AreaResponse> getAllAreaCity() {
        return areaRepository.findAll().stream()
                .map(area ->
                        AreaResponse.builder().city(area.getCity()).ward(null).build())
                .toList();
    }

    @Override
    public void updateArea(Long id, AreaRequest request) {
        Area area =
                areaRepository.findById(id).orElseThrow(() -> new ApplicationException(ErrorConstant.AREA_NOT_FOUND));
        area.setWard(request.getWard());
        area.setCity(request.getCity());
        areaRepository.save(area);
    }

    @Override
    public void disableArea(Long id) {
        Area area = areaRepository
                .findAllRelationWithId(id)
                .orElseThrow(() -> new ApplicationException(ErrorConstant.AREA_NOT_FOUND));

        boolean hasRelations = !(area.getChoreographers().isEmpty()
                && area.getDancers().isEmpty()
                && area.getBookings().isEmpty()
                && area.getUsers().isEmpty());

        if (hasRelations) {
            throw new ApplicationException(ErrorConstant.AREA_IN_USE);
        }

        area.setStatus(statusHelperService.get(StatusEnum.AREA_INACTIVE));
        areaRepository.save(area);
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
