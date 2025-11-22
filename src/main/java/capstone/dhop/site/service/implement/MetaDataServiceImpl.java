package capstone.dhop.site.service.implement;

import capstone.dhop.site.model.Area;
import capstone.dhop.site.model.Choreography;
import capstone.dhop.site.model.DanceType;
import capstone.dhop.site.model.Dancer;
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

    @Override
    @Transactional
    public void syncDancerToMetaData(Dancer dancer) {
        log.info("Syncing Dancer ID: {} to VectorStore", dancer.getId());

        String content = generateMetaDataOfDancer(dancer);

        Map<String, Object> metadata = Map.of(
                "entityId", dancer.getId(),
                "entityType", "DANCER"
        );

        Document document = new Document(content, metadata);

        vectorStore.add(List.of(document));
    }

    @Override
    @Transactional
    public void syncChoreographerToMetaData(Choreography choreo) {
        log.info("Syncing Choreography ID: {} to VectorStore", choreo.getId());

        String content = generateMetaDataOfChoreographer(choreo);

        Map<String, Object> metadata = Map.of(
                "entityId", choreo.getId(),
                "entityType", "CHOREOGRAPHY"
        );

        Document document = new Document(content, metadata);

        vectorStore.add(List.of(document));
    }

    private String generateMetaDataOfDancer(Dancer dancer) {
        String danceTypes = dancer.getDanceTypes().stream()
                .map(DanceType::getType)
                .collect(Collectors.joining(", "));

        String areas = dancer.getAreas().stream()
                .map(Area::getWard)
                .collect(Collectors.joining(", "));

        return String.format(
                "Tên nhóm nhảy: %s. " +
                        "Kinh nghiệm: %d năm. " +
                        "Quy mô nhóm: %d người. " +
                        "Các thể loại nhảy: %s. " +
                        "Khu vực hoạt động: %s.",
                dancer.getDanceCrewName(),
                dancer.getYearExperience(),
                dancer.getTeamSize(),
                danceTypes,
                areas
        );
    }

    private String generateMetaDataOfChoreographer(Choreography choreo) {
        String danceTypes = choreo.getDanceTypes().stream()
                .map(DanceType::getType)
                .collect(Collectors.joining(", "));

        String areas = choreo.getAreas().stream()
                .map(Area::getWard)
                .collect(Collectors.joining(", "));

        return String.format(
                "Biên đạo múa (Choreographer): %s. " +
                        "Kinh nghiệm: %d năm. " +
                        "Sở trường thể loại: %s. " +
                        "Khu vực nhận việc: %s.",
                choreo.getNickName(),
                choreo.getYearExperience(),
                danceTypes,
                areas
        );
    }
}
