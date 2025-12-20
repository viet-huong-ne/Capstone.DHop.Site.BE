package capstone.dhop.site.service.implement;

import capstone.dhop.site.model.Area;
import capstone.dhop.site.model.Choreography;
import capstone.dhop.site.model.DanceType;
import capstone.dhop.site.model.Dancer;
import capstone.dhop.site.repository.ChoreographyRepository;
import capstone.dhop.site.repository.DancerRepository;
import capstone.dhop.site.service.interfaces.MetaDataService;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.document.Document;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Slf4j(topic = "Meta Data Service")
class MetaDataServiceImpl implements MetaDataService {

    private final VectorStore vectorStore;
    private final ChoreographyRepository choreographyRepository;
    private final DancerRepository dancerRepository;

    // Entity types
    private static final String CHOREOGRAPHY = "CHOREOGRAPHY";
    private static final String DANCER = "DANCER";

    // Metadata keys
    private static final String ENTITY_TYPE = "entityType";
    private static final String ENTITY_ID = "entityId";
    private static final String PRICE = "price";
    private static final String PRICE_RANGE = "priceRange";
    private static final String EXPERIENCE = "experience";
    private static final String DANCE_TYPES = "danceTypes"; // Comma-separated for display
    private static final String DANCE_TYPE = "danceType"; // List for 'in' operator filtering
    private static final String AREAS = "areas"; // Comma-separated for display
    private static final String AREA = "area"; // List for 'in' operator filtering
    private static final String TEAM_SIZE = "teamSize";
    private static final String PERFORMANCE_COUNT = "performanceCount";

    // Batch size for bulk operations
    private static final int BATCH_SIZE = 50;

    @Override
    @Transactional
    public void syncDancerToMetaData(Dancer dancer) {
        log.info("Syncing Dancer ID: {} ({}) to VectorStore", dancer.getId(), dancer.getDanceCrewName());

        try {
            String content = generateEnhancedDancerMetadata(dancer);
            Map<String, Object> metadata = buildDancerMetadata(dancer);

            syncMetaData(content, metadata);

            dancer.setVectorSynced(true);
            dancerRepository.save(dancer);

            log.debug("Successfully synced Dancer ID: {}", dancer.getId());
        } catch (Exception e) {
            log.error("Failed to sync Dancer ID: {}", dancer.getId(), e);
            throw new RuntimeException("Failed to sync dancer to vector store", e);
        }
    }

    @Override
    @Transactional
    public void syncChoreographerToMetaData(Choreography choreo) {
        log.info("Syncing Choreography ID: {} ({}) to VectorStore", choreo.getId(), choreo.getNickName());

        try {
            String content = generateEnhancedChoreographerMetadata(choreo);
            Map<String, Object> metadata = buildChoreographerMetadata(choreo);

            syncMetaData(content, metadata);

            choreo.setVectorSynced(true);
            choreographyRepository.save(choreo);

            log.debug("Successfully synced Choreography ID: {}", choreo.getId());
        } catch (Exception e) {
            log.error("Failed to sync Choreography ID: {}", choreo.getId(), e);
            throw new RuntimeException("Failed to sync choreographer to vector store", e);
        }
    }

    @Override
    @Transactional
    public void syncAllDancerToMetaData() {
        log.info("Starting bulk sync of all unsynced dancers");

        List<Dancer> dancers = dancerRepository.findAllDancerNotSynced();
        log.info("Found {} unsynced dancers", dancers.size());

        if (dancers.isEmpty()) {
            log.info("No dancers to sync");
            return;
        }

        syncDancersInBatches(dancers);
    }

    @Override
    @Transactional
    public void syncAllChoreographerToMetaData() {
        log.info("Starting bulk sync of all unsynced choreographers");

        List<Choreography> choreos = choreographyRepository.findAllChoreographerNotSynced();
        log.info("Found {} unsynced choreographers", choreos.size());

        if (choreos.isEmpty()) {
            log.info("No choreographers to sync");
            return;
        }

        syncChoreographersInBatches(choreos);
    }

    /**
     * Sync dancers in batches for better performance
     */
    private void syncDancersInBatches(List<Dancer> dancers) {
        int totalBatches = (int) Math.ceil((double) dancers.size() / BATCH_SIZE);

        for (int i = 0; i < totalBatches; i++) {
            int start = i * BATCH_SIZE;
            int end = Math.min(start + BATCH_SIZE, dancers.size());
            List<Dancer> batch = dancers.subList(start, end);

            log.info("Processing dancer batch {}/{} ({} items)", i + 1, totalBatches, batch.size());

            List<Document> documents = new ArrayList<>();

            for (Dancer dancer : batch) {
                try {
                    String content = generateEnhancedDancerMetadata(dancer);
                    Map<String, Object> metadata = buildDancerMetadata(dancer);
                    documents.add(new Document(content, metadata));

                    dancer.setVectorSynced(true);
                } catch (Exception e) {
                    log.error("Failed to prepare Dancer ID: {} for batch sync", dancer.getId(), e);
                }
            }

            if (!documents.isEmpty()) {
                vectorStore.add(documents);
                dancerRepository.saveAll(batch);
                log.info("Successfully synced batch {}/{}", i + 1, totalBatches);
            }
        }

        log.info("Completed bulk sync of {} dancers", dancers.size());
    }

    /**
     * Sync choreographers in batches for better performance
     */
    private void syncChoreographersInBatches(List<Choreography> choreos) {
        int totalBatches = (int) Math.ceil((double) choreos.size() / BATCH_SIZE);

        for (int i = 0; i < totalBatches; i++) {
            int start = i * BATCH_SIZE;
            int end = Math.min(start + BATCH_SIZE, choreos.size());
            List<Choreography> batch = choreos.subList(start, end);

            log.info("Processing choreographer batch {}/{} ({} items)", i + 1, totalBatches, batch.size());

            List<Document> documents = new ArrayList<>();

            for (Choreography choreo : batch) {
                try {
                    String content = generateEnhancedChoreographerMetadata(choreo);
                    Map<String, Object> metadata = buildChoreographerMetadata(choreo);
                    documents.add(new Document(content, metadata));

                    choreo.setVectorSynced(true);
                } catch (Exception e) {
                    log.error("Failed to prepare Choreography ID: {} for batch sync", choreo.getId(), e);
                }
            }

            if (!documents.isEmpty()) {
                vectorStore.add(documents);
                choreographyRepository.saveAll(batch);
                log.info("Successfully synced batch {}/{}", i + 1, totalBatches);
            }
        }

        log.info("Completed bulk sync of {} choreographers", choreos.size());
    }

    /**
     * Sync single metadata entry to vector store
     */
    private void syncMetaData(String content, Map<String, Object> metadata) {
        Document document = new Document(content, metadata);
        vectorStore.add(List.of(document));
    }

    /**
     * Generate enhanced, natural language metadata for Dancer
     * Optimized for semantic search with weighted information
     */
    private String generateEnhancedDancerMetadata(Dancer dancer) {
        StringBuilder content = new StringBuilder();

        // Primary info (highest weight - repeated for emphasis)
        content.append(String.format("Nhóm nhảy %s. ", dancer.getDanceCrewName()));
        content.append(String.format("Dance crew %s. ", dancer.getDanceCrewName()));

        // Dance types (very important)
        if (dancer.getDanceTypes() != null && !dancer.getDanceTypes().isEmpty()) {
            String danceTypes = dancer.getDanceTypes().stream()
                    .map(DanceType::getType)
                    .collect(Collectors.joining(", "));
            content.append(String.format("Chuyên các thể loại: %s. ", danceTypes));
            content.append(String.format("Sở trường: %s. ", danceTypes));
        }

        // Experience
        if (dancer.getYearExperience() != null && dancer.getYearExperience() > 0) {
            content.append(String.format("Có %d năm kinh nghiệm biểu diễn. ", dancer.getYearExperience()));
            if (dancer.getYearExperience() >= 5) {
                content.append("Kinh nghiệm dày dặn. ");
            } else if (dancer.getYearExperience() >= 3) {
                content.append("Kinh nghiệm tốt. ");
            } else {
                content.append("Đầy nhiệt huyết. ");
            }
        }

        // Team size
        if (dancer.getTeamSize() != null && dancer.getTeamSize() > 0) {
            content.append(String.format("Quy mô nhóm %d người. ", dancer.getTeamSize()));
            if (dancer.getTeamSize() >= 10) {
                content.append("Đội hình đông đảo. ");
            } else if (dancer.getTeamSize() >= 5) {
                content.append("Nhóm vừa phải. ");
            } else {
                content.append("Nhóm nhỏ gọn. ");
            }
        }

        // Price (important for filtering)
        if (dancer.getPrice() != null) {
            BigDecimal price = dancer.getPrice();
            content.append(String.format("Giá %s VNĐ. ", formatPrice(price)));
            content.append(String.format("Chi phí khoảng %s. ", getPriceDescription(price)));
        }

        // Areas
        if (dancer.getAreas() != null && !dancer.getAreas().isEmpty()) {
            String areas = dancer.getAreas().stream()
                    .map(Area::getWard)
                    .collect(Collectors.joining(", "));
            content.append(String.format("Hoạt động tại %s. ", areas));
            content.append(String.format("Nhận việc ở khu vực %s. ", areas));
        }

        // Performance count (quality indicator)
        if (dancer.getPerformances() != null && !dancer.getPerformances().isEmpty()) {
            int perfCount = dancer.getPerformances().size();
            content.append(String.format("Đã tham gia %d buổi biểu diễn. ", perfCount));
            if (perfCount >= 20) {
                content.append("Rất nhiều kinh nghiệm sân khấu. ");
            } else if (perfCount >= 10) {
                content.append("Nhiều kinh nghiệm biểu diễn. ");
            }
        }

        return content.toString().trim();
    }

    /**
     * Generate enhanced, natural language metadata for Choreographer
     */
    private String generateEnhancedChoreographerMetadata(Choreography choreo) {
        StringBuilder content = new StringBuilder();

        // Primary info (highest weight)
        content.append(String.format("Biên đạo %s. ", choreo.getNickName()));
        content.append(String.format("Choreographer %s. ", choreo.getNickName()));

        // Dance types
        if (choreo.getDanceTypes() != null && !choreo.getDanceTypes().isEmpty()) {
            String danceTypes = choreo.getDanceTypes().stream()
                    .map(DanceType::getType)
                    .collect(Collectors.joining(", "));
            content.append(String.format("Sở trường thể loại: %s. ", danceTypes));
            content.append(String.format("Chuyên môn: %s. ", danceTypes));
        }

        // Experience
        if (choreo.getYearExperience() != null && choreo.getYearExperience() > 0) {
            content.append(String.format("Có %d năm kinh nghiệm biên đạo. ", choreo.getYearExperience()));
            if (choreo.getYearExperience() >= 10) {
                content.append("Chuyên gia dày dạn. ");
            } else if (choreo.getYearExperience() >= 5) {
                content.append("Kinh nghiệm vững vàng. ");
            } else if (choreo.getYearExperience() >= 3) {
                content.append("Kinh nghiệm tốt. ");
            } else {
                content.append("Tài năng trẻ. ");
            }
        }

        // Price
        if (choreo.getPrice() != null) {
            BigDecimal price = choreo.getPrice();
            content.append(String.format("Giá %s VNĐ. ", formatPrice(price)));
        }

        // Areas
        if (choreo.getAreas() != null && !choreo.getAreas().isEmpty()) {
            String areas = choreo.getAreas().stream()
                    .map(Area::getWard)
                    .collect(Collectors.joining(", "));
            content.append(String.format("Nhận việc tại %s. ", areas));
            content.append(String.format("Hoạt động ở khu vực %s. ", areas));
        }

        return content.toString().trim();
    }

    /**
     * Build comprehensive metadata map for Dancer
     * Used for filtering in semantic search
     */
    private Map<String, Object> buildDancerMetadata(Dancer dancer) {
        Map<String, Object> metadata = new HashMap<>();

        metadata.put(ENTITY_TYPE, DANCER);
        metadata.put(ENTITY_ID, dancer.getId());

        if (dancer.getPrice() != null) {
            metadata.put(PRICE, dancer.getPrice().doubleValue());
        }

        if (dancer.getYearExperience() != null) {
            metadata.put(EXPERIENCE, dancer.getYearExperience());
        }

        if (dancer.getTeamSize() != null) {
            metadata.put(TEAM_SIZE, dancer.getTeamSize());
        }

        if (dancer.getDanceTypes() != null && !dancer.getDanceTypes().isEmpty()) {
            List<String> danceTypeList = dancer.getDanceTypes().stream()
                    .map(DanceType::getType)
                    .toList();
            metadata.put(DANCE_TYPES, String.join(",", danceTypeList));
            metadata.put(DANCE_TYPE, danceTypeList); // List for 'in' operator filtering
        }

        if (dancer.getAreas() != null && !dancer.getAreas().isEmpty()) {
            List<String> areaList = dancer.getAreas().stream()
                    .map(Area::getWard)
                    .toList();
            metadata.put(AREAS, String.join(",", areaList));
            metadata.put(AREA, areaList); // List for 'in' operator filtering
        }

        if (dancer.getPerformances() != null) {
            metadata.put(PERFORMANCE_COUNT, dancer.getPerformances().size());
        }

        return metadata;
    }

    /**
     * Build comprehensive metadata map for Choreographer
     */
    private Map<String, Object> buildChoreographerMetadata(Choreography choreo) {
        Map<String, Object> metadata = new HashMap<>();

        metadata.put(ENTITY_TYPE, CHOREOGRAPHY);
        metadata.put(ENTITY_ID, choreo.getId());

        if (choreo.getPrice() != null) {
            metadata.put(PRICE, choreo.getPrice().doubleValue());
        }

        if (choreo.getYearExperience() != null) {
            metadata.put(EXPERIENCE, choreo.getYearExperience());
        }

        if (choreo.getDanceTypes() != null && !choreo.getDanceTypes().isEmpty()) {
            List<String> danceTypeList = choreo.getDanceTypes().stream()
                    .map(DanceType::getType)
                    .toList();
            metadata.put(DANCE_TYPES, String.join(",", danceTypeList));
            metadata.put(DANCE_TYPE, danceTypeList); // List for 'in' operator filtering
        }

        if (choreo.getAreas() != null && !choreo.getAreas().isEmpty()) {
            List<String> areaList = choreo.getAreas().stream()
                    .map(Area::getWard)
                    .toList();
            metadata.put(AREAS, String.join(",", areaList));
            metadata.put(AREA, areaList); // List for 'in' operator filtering
        }
        return metadata;
    }

    /**
     * Format price for display
     */
    private String formatPrice(BigDecimal price) {
        if (price == null) return "0";

        double priceValue = price.doubleValue();
        if (priceValue >= 1_000_000) {
            return String.format("%.1f triệu", priceValue / 1_000_000);
        } else if (priceValue >= 1_000) {
            return String.format("%.0f nghìn", priceValue / 1_000);
        }
        return String.format("%.0f", priceValue);
    }

    /**
     * Get price description for natural language
     */
    private String getPriceDescription(BigDecimal price) {
        if (price == null) return "chưa xác định";

        double priceValue = price.doubleValue();
        if (priceValue >= 5_000_000) {
            return "cao cấp";
        } else if (priceValue >= 2_000_000) {
            return "trung bình cao";
        } else if (priceValue >= 1_000_000) {
            return "trung bình";
        } else if (priceValue >= 500_000) {
            return "phải chăng";
        } else {
            return "tiết kiệm";
        }
    }


}
