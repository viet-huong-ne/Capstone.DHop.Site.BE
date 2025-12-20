package capstone.dhop.site.service.implement;

import static capstone.dhop.site.model.enums.StatusEnum.DANCE_TYPE_ACTIVE;
import static capstone.dhop.site.model.enums.StatusEnum.DANCE_TYPE_INACTIVE;

import capstone.dhop.site.dto.request.danceType.DanceTypeRequest;
import capstone.dhop.site.dto.response.DanceTypeResponse;
import capstone.dhop.site.exception.ApplicationException;
import capstone.dhop.site.exception.ErrorConstant;
import capstone.dhop.site.mapper.DanceTypeMapper;
import capstone.dhop.site.model.DanceType;
import capstone.dhop.site.model.Status;
import capstone.dhop.site.repository.DanceTypeRepository;
import capstone.dhop.site.service.interfaces.DanceTypeService;
import capstone.dhop.site.service.interfaces.StatusHelperService;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
@RequiredArgsConstructor
@Slf4j(topic = "Dance Type")
class DanceTypeServiceImpl implements DanceTypeService {

    private final DanceTypeRepository danceTypeRepository;
    private final StatusHelperService statusHelperService;

    @Override
    public void importDanceType(List<DanceType> danceTypes) {
        Status activeStatus = statusHelperService.get(DANCE_TYPE_ACTIVE);
        for (DanceType danceType : danceTypes) {
            if (!danceTypeRepository.existsByTypeIgnoreCase(danceType.getType())) {
                danceType.setStatus(activeStatus);
                danceTypeRepository.save(danceType);
                log.info("Added dance type: {}", danceType.getType());
            } else {
                log.debug("Skipped existing dance type: {}", danceType.getType());
            }
        }
    }

    @Override
    public Set<DanceType> findBatchDanceType(List<Long> ids) {
        if (ids == null || ids.isEmpty()) {
            return Collections.emptySet();
        }

        Set<DanceType> danceTypes = new HashSet<>();
        for (Long id : ids) {
            danceTypeRepository.findById(id).ifPresent(danceTypes::add);
        }

        return danceTypes;
    }

    @Override
    public List<DanceTypeResponse> getAllDanceType() {
        return danceTypeRepository.findAll().stream()
                .map(DanceTypeMapper::build)
                .toList();
    }

    @Override
    public List<DanceTypeResponse> getActiveDanceTypes() {
        Status activeStatus = statusHelperService.get(DANCE_TYPE_ACTIVE);
        return danceTypeRepository.findAll().stream()
                .filter(danceType -> danceType.getStatus() != null
                        && danceType.getStatus().getId().equals(activeStatus.getId()))
                .map(DanceTypeMapper::build)
                .toList();
    }

    @Override
    public DanceTypeResponse getDanceTypeById(long id) {
        return danceTypeRepository
                .findById(id)
                .map(DanceTypeMapper::build)
                .orElseThrow(() -> new ApplicationException(ErrorConstant.DANCE_TYPE_NOT_FOUND));
    }

    @Override
    public DanceTypeResponse createDanceType(DanceTypeRequest request) {
        boolean typeExists = danceTypeRepository.existsByTypeIgnoreCase(request.getType());
        if (typeExists) {
            throw new ApplicationException(ErrorConstant.DANCE_TYPE_EXISTS);
        }
        DanceType danceType = DanceTypeMapper.to(request);
        danceType.setStatus(statusHelperService.get(DANCE_TYPE_ACTIVE));
        return DanceTypeMapper.build(danceTypeRepository.save(danceType));
    }

    @Override
    public DanceTypeResponse updateDanceType(long id, DanceTypeRequest request) {
        DanceType danceType = danceTypeRepository
                .findById(id)
                .map(type -> DanceTypeMapper.update(type, request))
                .orElseThrow(() -> new ApplicationException(ErrorConstant.DANCE_TYPE_NOT_FOUND));
        return DanceTypeMapper.build(danceType);
    }

    @Override
    public void deleteDanceType(long id) {
        DanceType danceType = danceTypeRepository
                .findById(id)
                .orElseThrow(() -> new ApplicationException(ErrorConstant.DANCE_TYPE_NOT_FOUND));
        boolean hasRelations = !(danceType.getChoreographers().isEmpty()
                && danceType.getDancers().isEmpty());

        if (hasRelations) {
            throw new ApplicationException(ErrorConstant.DANCE_TYPE_IN_USE);
        }
        danceType.setStatus(statusHelperService.get(DANCE_TYPE_INACTIVE));
        danceTypeRepository.save(danceType);
    }
}
