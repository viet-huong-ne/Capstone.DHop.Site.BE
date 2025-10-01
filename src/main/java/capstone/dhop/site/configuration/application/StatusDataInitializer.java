package capstone.dhop.site.configuration.application;

import capstone.dhop.site.model.enums.StatusEnum;
import capstone.dhop.site.service.interfaces.StatusService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
@Slf4j(topic = "Status Data Initializer")
public class StatusDataInitializer implements ApplicationRunner {

    private final StatusService statusService;

    @Override
    public void run(ApplicationArguments args) throws Exception {
        log.info("Loading status cache from database...");

        for (StatusEnum status : StatusEnum.values()) {
            createStatus(status);
        }

        log.info("Loading status cache from database successful.");
    }

    private void createStatus(StatusEnum statusEnum) {
        try {
            statusService.findStatusOrCreate(statusEnum.getType(), statusEnum.getName(), statusEnum.getDescription());
            log.debug("✓ [{}] {}", statusEnum.getType(), statusEnum.getName());
        } catch (Exception e) {
            log.error(
                    "✗ Failed to create status [{}] {}: {}",
                    statusEnum.getType(),
                    statusEnum.getName(),
                    e.getMessage());
        }
    }
}
