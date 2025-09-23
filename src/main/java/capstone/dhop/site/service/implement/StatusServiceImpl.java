package capstone.dhop.site.service.implement;

import capstone.dhop.site.model.Status;
import capstone.dhop.site.repository.StatusRepository;
import capstone.dhop.site.service.interfaces.StatusService;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
@Slf4j(topic = "Status Service")
public class StatusServiceImpl implements StatusService {
    private final StatusRepository statusRepository;

    @Override
    @Transactional
    public Status findStatusOrCreate(String statusName, String description) {
        Status status = statusRepository.findByStatusName(statusName).orElse(null);

        if (status != null) {
            return status;
        }

        try {
            Status newStatus = Status.builder()
                    .statusName(statusName)
                    .description(description)
                    .build();
            return statusRepository.save(newStatus);
        } catch (DataIntegrityViolationException e) {
            return statusRepository
                    .findByStatusName(statusName)
                    .orElseThrow(() -> new IllegalStateException("Status vừa tạo nhưng không tìm thấy"));
        }
    }
}
