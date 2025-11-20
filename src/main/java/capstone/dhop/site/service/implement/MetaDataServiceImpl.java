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

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j(topic = "Meta Data Service")
class MetaDataServiceImpl implements MetaDataService {

    private final VectorStore vectorStore;

    @Override
    public void syncDancerToMetaData(Dancer dancer) {
        String content = String.format("Nhóm nhảy: %s.  Mô tả: %s.Kinh nghiệm: %s năm.", dancer.getDanceCrewName(), dancer.getAbout(), dancer.getYearExperience());

        Map<String, Object> metadata = new HashMap<>();
        metadata.put("dancer_id", dancer.getId());
        metadata.put("price", dancer.getPrice());

        // Lưu danh sách tên khu vực (VD: ["Quận 1", "Thủ Đức"])
        List<String> areas = dancer.getAreas().stream().map(Area::getCity).toList();
        metadata.put("areas", areas);

        // Lưu danh sách thể loại (VD: ["HipHop", "Contemporary"])
        List<String> types = dancer.getDanceTypes().stream().map(DanceType::getType).toList();
        metadata.put("dance_types", types);

        String uniqueKey = "choreography_" + dancer.getId();

        String vectorId = UUID.nameUUIDFromBytes(uniqueKey.getBytes()).toString();

        Document document = new Document(vectorId, content, metadata);

        vectorStore.add(List.of(document));
    }

    @Override
    public void syncChoreographerToMetaData(Choreography choreography) {
        String content = String.format("Biên đạo: %s.  Mô tả: %s.Kinh nghiệm: %s năm.", choreography.getNickName(), choreography.getAbout(), choreography.getYearExperience());

        Map<String, Object> metadata = new HashMap<>();
        metadata.put("choreographer_id", choreography.getId());
        metadata.put("price", choreography.getPrice());

        List<String> areas = choreography.getAreas().stream().map(Area::getCity).toList();
        metadata.put("areas", areas);

        List<String> types = choreography.getDanceTypes().stream().map(DanceType::getType).toList();
        metadata.put("dance_types", types);

        String uniqueKey = "choreography_" + choreography.getId();
        String vectorId = UUID.nameUUIDFromBytes(uniqueKey.getBytes()).toString();

        Document document = new Document(vectorId, content, metadata);

        vectorStore.add(List.of(document));
    }
}
