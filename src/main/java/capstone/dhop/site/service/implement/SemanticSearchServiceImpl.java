package capstone.dhop.site.service.implement;

import capstone.dhop.site.dto.response.chat_box.ChoreographerChatResponse;
import capstone.dhop.site.dto.response.chat_box.DanceChatResponse;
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

    private static final String ENTITY_TYPE = "entityType";
    private static final String ENTITY_ID = "entityId";
    private static final String CHOREOGRAPHY = "CHOREOGRAPHY";
    private static final String DANCER = "DANCER";
    private static final String choreographerFilter = String.format("%s == '%s'", ENTITY_TYPE, CHOREOGRAPHY);
    private static final String dancerFilter = String.format("%s == '%s'", ENTITY_TYPE, DANCER);


    @Override
    public List<ChoreographerChatResponse> retrieveChoreographer(String question) {
        SearchRequest request = SearchRequest.builder()
                .query(question)
                .topK(5)
                .similarityThreshold(0.3)
                .filterExpression(choreographerFilter)
                .build();

        List<Document> documents = vectorStore.similaritySearch(request);

        log.info("Found {} documents of choreographer from vector store", documents.size());

        List<Long> choreographerIds = getList(documents, CHOREOGRAPHY);

        List<Choreography> choreographers = choreographerIds.stream()
                .map(choreographyRepository::findDetailById)
                .filter(Optional::isPresent)
                .map(Optional::get)
                .toList();

        log.info("Found {} choreographers from database", choreographers.size());

        return choreographers.stream()
                .map(ChoreographerChatResponse::of)
                .toList();
    }

    @Override
    public List<DanceChatResponse> retrieveDancer(String query) {
        SearchRequest request = SearchRequest.builder()
                .query(query)
                .topK(5)
                .similarityThreshold(0.3)
                .filterExpression(dancerFilter)
                .build();

        List<Document> documents = vectorStore.similaritySearch(request);

        log.info("Found {} documents of dancer from vector store", documents.size());

        List<Long> dancerIds = getList(documents, DANCER);

        List<Dancer> dancers = dancerIds.stream()
                .map(dancerRepository::findByDancerId)
                .filter(Optional::isPresent)
                .map(Optional::get)
                .toList();

        log.info("Found {} dancers from database", dancers.size());

        return dancers.stream()
                .map(DanceChatResponse::of)
                .toList();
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

}
