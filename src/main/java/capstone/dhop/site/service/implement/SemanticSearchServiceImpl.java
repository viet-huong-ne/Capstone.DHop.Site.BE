package capstone.dhop.site.service.implement;

import capstone.dhop.site.service.interfaces.SemanticSearchService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.document.Document;
import org.springframework.ai.vectorstore.SearchRequest;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j(topic = "Semantic Search Service")
class SemanticSearchServiceImpl implements SemanticSearchService {

    private final VectorStore vectorStore;

    @Override
    public List<Document> executeSemanticSearch(String question) {
        SearchRequest.Builder request = SearchRequest.builder()
                .query(question)
                .topK(5)                       // Return top 5 results
                .similarityThreshold(0.5);      // Only return results with similarity score >= 0.5

        List<Document> documents = vectorStore.similaritySearch(request.build());

        log.info("Found {} documents", documents.size());
        return documents;
    }
}