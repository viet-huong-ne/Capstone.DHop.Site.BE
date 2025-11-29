package capstone.dhop.site.cronjob;

import capstone.dhop.site.service.interfaces.MetaDataService;
import lombok.RequiredArgsConstructor;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class MetaDataScheduler {

    private final MetaDataService metaDataService;

    @Transactional
    @Scheduled(cron = "0 0 0 * * *")
    public void syncMetaDataPeriodically() {
        metaDataService.syncAllDancerToMetaData();
        metaDataService.syncAllChoreographerToMetaData();
    }
}
