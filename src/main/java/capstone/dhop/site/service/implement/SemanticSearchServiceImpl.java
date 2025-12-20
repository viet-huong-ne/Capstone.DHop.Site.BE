package capstone.dhop.site.service.implement;

import capstone.dhop.site.dto.request.chat_box.SearchCriteria;
import capstone.dhop.site.dto.response.chat_box.ChoreographerChatResponse;
import capstone.dhop.site.dto.response.chat_box.DanceChatResponse;
import capstone.dhop.site.model.Choreography;
import capstone.dhop.site.model.Dancer;
import capstone.dhop.site.repository.ChoreographyRepository;
import capstone.dhop.site.repository.DancerRepository;
import capstone.dhop.site.service.interfaces.SemanticSearchService;
import capstone.dhop.site.util.FilterExpressionBuilder;
import java.util.Collections;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.document.Document;
import org.springframework.ai.vectorstore.SearchRequest;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
@Slf4j(topic = "Semantic Search Service")
class SemanticSearchServiceImpl implements SemanticSearchService {

    private final VectorStore vectorStore;
    private final ChoreographyRepository choreographyRepository;
    private final DancerRepository dancerRepository;

    // Constants
    private static final String ENTITY_TYPE = "entityType";
    private static final String ENTITY_ID = "entityId";
    private static final String CHOREOGRAPHY = "CHOREOGRAPHY";
    private static final String DANCER = "DANCER";
    private static final int TOP_K = 10;
    private static final double SIMILARITY_THRESHOLD = 0.45;

    private static final String choreographerFilter = String.format("%s == '%s'", ENTITY_TYPE, CHOREOGRAPHY);
    private static final String dancerFilter = String.format("%s == '%s'", ENTITY_TYPE, DANCER);

    @Override
    public List<ChoreographerChatResponse> retrieveChoreographer(String question) {
        if (question == null || question.trim().isEmpty()) {
            log.warn("Empty query for choreographer search");
            return Collections.emptyList();
        }

        try {
            SearchRequest request = SearchRequest.builder()
                    .query(question.trim())
                    .topK(TOP_K)
                    .similarityThreshold(SIMILARITY_THRESHOLD)
                    .filterExpression(choreographerFilter)
                    .build();

            List<Document> documents = vectorStore.similaritySearch(request);
            log.info("Found {} choreographer documents from vector store for query: '{}'", documents.size(), question);

            if (documents.isEmpty()) {
                return Collections.emptyList();
            }

            // Extract IDs
            Set<Long> choreographerIds = extractEntityIds(documents, CHOREOGRAPHY);

            if (choreographerIds.isEmpty()) {
                log.warn("No valid choreographer IDs extracted from documents");
                return Collections.emptyList();
            }

            List<Choreography> choreographers =
                    choreographyRepository.findAllChoreographerByIds(choreographerIds).stream()
                            .filter(Objects::nonNull)
                            .toList();

            log.info("Found {} choreographers from database", choreographers.size());

            return choreographers.stream().map(ChoreographerChatResponse::of).toList();

        } catch (Exception e) {
            log.error("Error retrieving choreographers for query: '{}'", question, e);
            return Collections.emptyList();
        }
    }

    @Override
    public List<DanceChatResponse> retrieveDancer(String query) {
        if (query == null || query.trim().isEmpty()) {
            log.warn("Empty query for dancer search");
            return Collections.emptyList();
        }

        try {
            SearchRequest request = SearchRequest.builder()
                    .query(query.trim())
                    .topK(TOP_K)
                    .similarityThreshold(SIMILARITY_THRESHOLD)
                    .filterExpression(dancerFilter)
                    .build();

            List<Document> documents = vectorStore.similaritySearch(request);
            log.info("Found {} dancer documents from vector store for query: '{}'", documents.size(), query);

            if (documents.isEmpty()) {
                return Collections.emptyList();
            }

            // Extract IDs
            Set<Long> dancerIds = extractEntityIds(documents, DANCER);

            if (dancerIds.isEmpty()) {
                log.warn("No valid dancer IDs extracted from documents");
                return Collections.emptyList();
            }

            List<Dancer> dancers = dancerRepository.findAllDancerById(dancerIds).stream()
                    .filter(Objects::nonNull)
                    .toList();

            log.info("Found {} dancers from database", dancers.size());

            return dancers.stream().map(DanceChatResponse::of).toList();

        } catch (Exception e) {
            log.error("Error retrieving dancers for query: '{}'", query, e);
            return Collections.emptyList();
        }
    }

    /**
     * Extract entity IDs from documents with proper type checking and validation
     * Returns Set to avoid duplicates
     */
    private Set<Long> extractEntityIds(List<Document> documents, String expectedType) {
        return documents.stream()
                .filter(document -> isValidEntityType(document, expectedType))
                .map(this::extractEntityId)
                .filter(Objects::nonNull)
                .collect(Collectors.toSet());
    }

    /**
     * Validate entity type from document metadata
     */
    private boolean isValidEntityType(Document document, String expectedType) {
        Object entityType = document.getMetadata().get(ENTITY_TYPE);

        if (entityType == null) {
            log.debug("Document missing entityType metadata");
            return false;
        }

        boolean isValid = expectedType.equals(entityType.toString());
        if (!isValid) {
            log.debug("Document entityType mismatch: expected '{}', got '{}'", expectedType, entityType);
        }

        return isValid;
    }

    /**
     * Safely extract entity ID from document metadata
     */
    private Long extractEntityId(Document document) {
        try {
            Object entityIdObj = document.getMetadata().get(ENTITY_ID);

            if (entityIdObj == null) {
                log.warn("Document missing entityId metadata");
                return null;
            }

            if (entityIdObj instanceof Number) {
                return ((Number) entityIdObj).longValue();
            }

            if (entityIdObj instanceof String) {
                try {
                    return Long.parseLong((String) entityIdObj);
                } catch (NumberFormatException e) {
                    log.warn("Invalid entityId format: '{}'", entityIdObj);
                    return null;
                }
            }

            log.warn("Unexpected entityId type: {}", entityIdObj.getClass());
            return null;

        } catch (Exception e) {
            log.error("Error extracting entity ID from document", e);
            return null;
        }
    }

    @Override
    public List<ChoreographerChatResponse> retrieveChoreographerWithCriteria(SearchCriteria criteria) {
        if (criteria == null
                || criteria.query() == null
                || criteria.query().trim().isEmpty()) {
            log.warn("Empty query for choreographer search with criteria");
            return Collections.emptyList();
        }

        if (!FilterExpressionBuilder.validateCriteria(criteria)) {
            log.warn("Invalid search criteria");
            return Collections.emptyList();
        }

        try {
            // Ensure entityType is CHOREOGRAPHY
            SearchCriteria adjustedCriteria = criteria.entityType() == null
                    ? new SearchCriteria(
                            criteria.query(),
                            CHOREOGRAPHY,
                            criteria.danceType(),
                            criteria.area(),
                            criteria.maxPrice(),
                            criteria.minPrice(),
                            criteria.minExperience(),
                            criteria.minTeamSize())
                    : criteria;

            String filterExpression = FilterExpressionBuilder.buildFilterExpression(adjustedCriteria);

            SearchRequest.Builder requestBuilder = SearchRequest.builder()
                    .query(criteria.query().trim())
                    .topK(TOP_K)
                    .similarityThreshold(SIMILARITY_THRESHOLD);

            if (filterExpression != null && !filterExpression.isEmpty()) {
                requestBuilder.filterExpression(filterExpression);
            }

            SearchRequest request = requestBuilder.build();

            List<Document> documents = vectorStore.similaritySearch(request);
            log.info(
                    "Found {} choreographer documents for query: '{}' with filters: {}",
                    documents.size(),
                    criteria.query(),
                    filterExpression);

            if (documents.isEmpty()) {
                return Collections.emptyList();
            }

            Set<Long> choreographerIds = extractEntityIds(documents, CHOREOGRAPHY);

            if (choreographerIds.isEmpty()) {
                log.warn("No valid choreographer IDs extracted from documents");
                return Collections.emptyList();
            }

            List<Choreography> choreographers =
                    choreographyRepository.findAllChoreographerByIds(choreographerIds).stream()
                            .filter(Objects::nonNull)
                            .toList();

            log.info("Found {} choreographers from database", choreographers.size());

            return choreographers.stream().map(ChoreographerChatResponse::of).toList();

        } catch (Exception e) {
            log.error("Error retrieving choreographers for criteria: {}", criteria, e);
            return Collections.emptyList();
        }
    }

    @Override
    public List<DanceChatResponse> retrieveDancerWithCriteria(SearchCriteria criteria) {
        if (criteria == null
                || criteria.query() == null
                || criteria.query().trim().isEmpty()) {
            log.warn("Empty query for dancer search with criteria");
            return Collections.emptyList();
        }

        if (!FilterExpressionBuilder.validateCriteria(criteria)) {
            log.warn("Invalid search criteria");
            return Collections.emptyList();
        }

        try {
            // Ensure entityType is DANCER
            SearchCriteria adjustedCriteria = criteria.entityType() == null
                    ? new SearchCriteria(
                            criteria.query(),
                            DANCER,
                            criteria.danceType(),
                            criteria.area(),
                            criteria.maxPrice(),
                            criteria.minPrice(),
                            criteria.minExperience(),
                            criteria.minTeamSize())
                    : criteria;

            String filterExpression = FilterExpressionBuilder.buildFilterExpression(adjustedCriteria);

            SearchRequest.Builder requestBuilder = SearchRequest.builder()
                    .query(criteria.query().trim())
                    .topK(TOP_K)
                    .similarityThreshold(SIMILARITY_THRESHOLD);

            if (filterExpression != null && !filterExpression.isEmpty()) {
                requestBuilder.filterExpression(filterExpression);
            }

            SearchRequest request = requestBuilder.build();

            List<Document> documents = vectorStore.similaritySearch(request);
            log.info(
                    "Found {} dancer documents for query: '{}' with filters: {}",
                    documents.size(),
                    criteria.query(),
                    filterExpression);

            if (documents.isEmpty()) {
                return Collections.emptyList();
            }

            Set<Long> dancerIds = extractEntityIds(documents, DANCER);

            if (dancerIds.isEmpty()) {
                log.warn("No valid dancer IDs extracted from documents");
                return Collections.emptyList();
            }

            List<Dancer> dancers = dancerRepository.findAllDancerById(dancerIds).stream()
                    .filter(Objects::nonNull)
                    .toList();

            log.info("Found {} dancers from database", dancers.size());

            return dancers.stream().map(DanceChatResponse::of).toList();

        } catch (Exception e) {
            log.error("Error retrieving dancers for criteria: {}", criteria, e);
            return Collections.emptyList();
        }
    }
}
