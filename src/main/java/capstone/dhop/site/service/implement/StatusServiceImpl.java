package capstone.dhop.site.service.implement;

import capstone.dhop.site.model.Status;
import capstone.dhop.site.repository.StatusRepository;
import capstone.dhop.site.service.interfaces.StatusService;
import jakarta.annotation.PostConstruct;
import jakarta.transaction.Transactional;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
@Slf4j(topic = "Status Service")
public class StatusServiceImpl implements StatusService {

    private final StatusRepository statusRepository;

    // Cache: Map<StatusType, Map<StatusName, Status>>
    private final Map<String, Map<String, Status>> statusCache = new ConcurrentHashMap<>();

    @PostConstruct
    public void initializeCache() {
        log.info("Loading status cache from database...");
        List<Status> allStatuses = statusRepository.findAllByActive(true);

        for (Status status : allStatuses) {
            cacheStatus(status);
        }

        log.info("Loaded {} active statuses into cache grouped by {} types", allStatuses.size(), statusCache.size());
    }

    @Override
    @Transactional
    public Status findStatusOrCreate(String statusType, String statusName, String description) {
        // Try cache first
        Status cached = getFromCache(statusType, statusName);
        if (cached != null) {
            return cached;
        }

        return loadOrCreateStatus(statusType, statusName, description);
    }

    private Status getFromCache(String statusType, String statusName) {
        Map<String, Status> typeMap = statusCache.get(statusType);
        return typeMap != null ? typeMap.get(statusName) : null;
    }

    @Transactional
    protected Status loadOrCreateStatus(String statusType, String statusName, String description) {
        Optional<Status> existing = statusRepository.findByStatusTypeAndStatusName(statusType, statusName);

        if (existing.isPresent()) {
            Status status = existing.get();
            cacheStatus(status);
            return status;
        }

        return createNewStatus(statusType, statusName, description);
    }

    private Status createNewStatus(String statusType, String statusName, String description) {
        try {
            Status newStatus = Status.builder()
                    .statusType(statusType)
                    .statusName(statusName)
                    .description(description)
                    .active(true)
                    .build();

            Status saved = statusRepository.saveAndFlush(newStatus);
            cacheStatus(saved);

            log.debug("Created new status: [{}] {}", statusType, statusName);
            return saved;

        } catch (DataIntegrityViolationException e) {
            // Race condition - another thread created it
            log.debug("Status already exists (race condition): [{}] {}", statusType, statusName);

            return statusRepository
                    .findByStatusTypeAndStatusName(statusType, statusName)
                    .map(status -> {
                        cacheStatus(status);
                        return status;
                    })
                    .orElseThrow(() -> new IllegalStateException(String.format(
                            "Cannot find status after concurrent creation: [%s] %s", statusType, statusName)));
        }
    }

    private void cacheStatus(Status status) {
        statusCache
                .computeIfAbsent(status.getStatusType(), k -> new ConcurrentHashMap<>())
                .put(status.getStatusName(), status);
    }

    @Override
    public List<Status> findByType(String statusType) {
        Map<String, Status> typeMap = statusCache.get(statusType);
        return typeMap != null ? new ArrayList<>(typeMap.values()) : Collections.emptyList();
    }

    @Override
    @Transactional
    public void deactivateStatus(String statusType, String statusName) {
        statusRepository.findByStatusTypeAndStatusName(statusType, statusName).ifPresent(status -> {
            status.setActive(false);
            statusRepository.save(status);

            // Remove from cache
            Map<String, Status> typeMap = statusCache.get(statusType);
            if (typeMap != null) {
                typeMap.remove(statusName);
            }

            log.info("Deactivated status: [{}] {}", statusType, statusName);
        });
    }

    @Override
    public void reloadCache() {
        statusCache.clear();
        initializeCache();
        log.info("Status cache reloaded");
    }
}
