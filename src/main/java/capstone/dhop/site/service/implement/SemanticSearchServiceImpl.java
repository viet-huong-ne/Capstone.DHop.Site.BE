package capstone.dhop.site.service.implement;

import capstone.dhop.site.dto.response.choreographer.ChoreographerResponse;
import capstone.dhop.site.dto.response.dancer.DancerResponse;
import capstone.dhop.site.mapper.ChoreographerMapper;
import capstone.dhop.site.model.Choreography;
import capstone.dhop.site.model.Dancer;
import capstone.dhop.site.repository.ChoreographyRepository;
import capstone.dhop.site.repository.DancerRepository;
import capstone.dhop.site.service.interfaces.SemanticSearchService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.document.Document;
import org.springframework.ai.vectorstore.SearchRequest;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Objects;
import java.util.Optional;

@Service
@RequiredArgsConstructor
@Slf4j(topic = "Semantic Search Service")
class SemanticSearchServiceImpl implements SemanticSearchService {

    private final VectorStore vectorStore;
    private final ChoreographyRepository choreographyRepository;
    private final DancerRepository dancerRepository;

    private static final String CHOREOGRAPHY_PREFIX_SEARCH = "Biên đạo";
    private static final String DANCER_PREFIX_SEARCH = "Nhóm nhảy";
    private static final String ENTITY_TYPE = "entityType";
    private static final String ENTITY_ID = "entityId";
    private static final String CHOREOGRAPHY = "CHOREOGRAPHY";
    private static final String DANCER = "DANCER";

    @Override
    public List<?> retrieveDancerOrChoreographer(String query) {
        if (query.toLowerCase().contains(CHOREOGRAPHY_PREFIX_SEARCH.toLowerCase())) {
            return retrieveChoreographer(query);
        } else if (query.toLowerCase().contains(DANCER_PREFIX_SEARCH.toLowerCase())) {
            return retrieveDancer(query);
        }
        return List.of();
    }

    private static List<Long> getList(List<Document> documents, String type) {
        return documents.stream()
                .filter(document -> {
                    Object entityType = document.getMetadata().get(ENTITY_TYPE);
                    return entityType == null || type.equals(entityType);
                })
                .map(document -> {
                    Object entityID = document.getMetadata().get(ENTITY_ID);
                    if (entityID instanceof Number) {
                        return ((Number) entityID).longValue();
                    }
                    return null;
                })
                .filter(Objects::nonNull)
                .toList();
    }

    private List<Document> getDocuments(String question) {
        SearchRequest.Builder request =
                SearchRequest.builder().query(question).topK(5).similarityThreshold(0.3);
        return vectorStore.similaritySearch(request.build());
    }

    public List<ChoreographerResponse> retrieveChoreographer(String question) {
        List<Document> documents = getDocuments(question);

        log.info("Found {} documents of choreographer from vector store", documents.size());

        List<Long> choreographerIds = getList(documents, CHOREOGRAPHY);

        List<Choreography> choreographers = choreographerIds.stream()
                .map(choreographyRepository::findDetailById)
                .filter(Optional::isPresent)
                .map(Optional::get)
                .toList();

        log.info("Found {} choreographers from database", choreographers.size());

        return choreographers.stream()
                .map(ChoreographerMapper::choreographerResponse)
                .toList();
    }

    public List<DancerResponse> retrieveDancer(String query) {
        List<Document> documents = getDocuments(query);

        log.info("Found {} documents of dancer from vector store", documents.size());

        List<Long> dancerIds = getList(documents, DANCER);

        List<Dancer> dancers = dancerIds.stream()
                .map(dancerRepository::findByDancerId)
                .filter(Optional::isPresent)
                .map(Optional::get)
                .toList();

        log.info("Found {} dancers from database", dancers.size());

        return dancers.stream().map(DancerResponse::buildDancerResponse).toList();
    }
}
