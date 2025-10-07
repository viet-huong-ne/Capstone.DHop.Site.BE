package capstone.dhop.site.service.implement;

import capstone.dhop.site.model.DanceType;
import capstone.dhop.site.repository.DanceTypeRepository;
import capstone.dhop.site.service.interfaces.DanceTypeService;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.List;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
@Slf4j(topic = "Dance Type")
public class DanceTypeServiceImpl implements DanceTypeService {

    private final DanceTypeRepository danceTypeRepository;

    @Override
    public void importDanceType(List<DanceType> danceTypes) {
        for (DanceType danceType : danceTypes) {
            if (!danceTypeRepository.existsByTypeIgnoreCase(danceType.getType())) {
                danceTypeRepository.save(danceType);
                log.info("Added dance type: {}", danceType.getType());
            } else {
                log.debug("Skipped existing dance type: {}", danceType.getType());
            }
        }
    }

    @Override
    public List<DanceType> findBatchDanceType(List<Long> ids) {
        if (ids == null || ids.isEmpty()) {
            return Collections.emptyList();
        }

        List<Long> uniqueIds = new ArrayList<>(new LinkedHashSet<>(ids));

        return danceTypeRepository.findAllById(uniqueIds);
    }
}
