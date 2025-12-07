package capstone.dhop.site.service.implement;

import capstone.dhop.site.model.Area;
import capstone.dhop.site.model.Choreography;
import capstone.dhop.site.model.DanceType;
import capstone.dhop.site.model.Dancer;
import capstone.dhop.site.repository.ChoreographyRepository;
import capstone.dhop.site.repository.DancerRepository;
import capstone.dhop.site.service.interfaces.MetaDataService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.document.Document;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j(topic = "Meta Data Service")
class MetaDataServiceImpl implements MetaDataService {

    private final VectorStore vectorStore;
    private final ChoreographyRepository choreographyRepository;
    private final DancerRepository dancerRepository;

    private static final String CHOREOGRAPHY = "CHOREOGRAPHY";
    private static final String DANCER = "DANCER";
    private static final String ENTITY_TYPE = "entityType";
    private static final String ENTITY_ID = "entityId";

    @Override
    public void syncDancerToMetaData(Dancer dancer) {
        log.info("Syncing Dancer ID: {} to VectorStore", dancer.getId());
        syncMetaData(generateMetaDataOfDancer(dancer), dancer.getId(), DANCER);
        dancer.setVectorSynced(true);
        dancerRepository.save(dancer);
    }

    @Override
    @Transactional
    public void syncChoreographerToMetaData(Choreography choreo) {
        log.info("Syncing Choreography ID: {} to VectorStore", choreo.getId());
        syncMetaData(generateMetaDataOfChoreographer(choreo), choreo.getId(), CHOREOGRAPHY);
        choreo.setVectorSynced(true);
        choreographyRepository.save(choreo);
    }

    @Override
    public void syncAllDancerToMetaData() {
        List<Dancer> dancers = dancerRepository.findAllDancerNotSynced();
        for (Dancer dancer : dancers) {
            syncMetaData(generateMetaDataOfDancer(dancer), dancer.getId(), DANCER);
            dancer.setVectorSynced(true);
            dancerRepository.save(dancer);
        }
    }

    @Override
    public void syncAllChoreographerToMetaData() {
        List<Choreography> choreos = choreographyRepository.findAllChoreographerNotSynced();
        for (Choreography choreo : choreos) {
            syncMetaData(generateMetaDataOfChoreographer(choreo), choreo.getId(), CHOREOGRAPHY);
            choreo.setVectorSynced(true);
            choreographyRepository.save(choreo);
        }
    }

    private void syncMetaData(String content, Long entityId, String entityType) {
        Map<String, Object> metadata = Map.of(
                ENTITY_ID, entityId,
                ENTITY_TYPE, entityType
        );

        Document document = new Document(content, metadata);

        vectorStore.add(List.of(document));
    }

    private String generateMetaDataOfDancer(Dancer dancer) {
        String danceTypes =
                dancer.getDanceTypes().stream().map(DanceType::getType).collect(Collectors.joining(", "));

        String areas = dancer.getAreas().stream().map(Area::getWard).collect(Collectors.joining(", "));

        return String.format(
                "Nhóm nhảy: %s.Kinh nghiệm: %d năm.Quy mô nhóm: %d người.Các thể loại nhảy: %s.Khu vực hoạt động: %s.",
                dancer.getDanceCrewName(), dancer.getYearExperience(), dancer.getTeamSize(), danceTypes, areas);
    }

    private String generateMetaDataOfChoreographer(Choreography choreo) {
        String danceTypes =
                choreo.getDanceTypes().stream().map(DanceType::getType).collect(Collectors.joining(", "));

        String areas = choreo.getAreas().stream().map(Area::getWard).collect(Collectors.joining(", "));

        return String.format(
                "Biên đạo: %s.Kinh nghiệm: %d năm.Sở trường thể loại: %s.Khu vực nhận việc: %s.",
                choreo.getNickName(), choreo.getYearExperience(), danceTypes, areas);
    }
}
