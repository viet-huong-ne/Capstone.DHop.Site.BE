package capstone.dhop.site.service.implement;

import capstone.dhop.site.dto.payload.SemanticSearch;
import capstone.dhop.site.service.interfaces.SemanticSearchService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.document.Document;
import org.springframework.ai.vectorstore.SearchRequest;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.ai.vectorstore.filter.Filter;
import org.springframework.ai.vectorstore.filter.FilterExpressionBuilder;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@Slf4j(topic = "Semantic Search Service")
class SemanticSearchServiceImpl implements SemanticSearchService {

    private final VectorStore vectorStore;
    private final ChatClient chatClient;

    public SemanticSearchServiceImpl(VectorStore vectorStore, ChatClient.Builder chatClientBuilder) {
        this.vectorStore = vectorStore;
        this.chatClient = chatClientBuilder.build();
    }

    @Override
    public List<Document> searchChoreographer(String userQuery) {
        // 1. Phần gọi AI để trích xuất ý định (Intent)
        String systemPrompt = """
                Bạn là trợ lý tìm kiếm biên đạo múa chuyên nghiệp.
                Phân tích câu hỏi và trả về đúng JSON sau (không thêm chữ nào):
                {
                  "semanticQuery": "biên đạo sáng tạo năng động phong cách hiện đại",
                  "area": "Hồ Chí Minh",
                  "danceType": "Hip-hop",
                  "maxPrice": 2000000
                }
                Nếu không có thông tin → để null.
                """;

        SemanticSearch intent = chatClient.prompt()
                .system(systemPrompt)
                .user(userQuery)
                .call()
                .entity(SemanticSearch.class);

        log.info("Extracted intent: {}", intent);

        // 2. Xác định query text
        if (intent == null) {
            return null;
        }
        String queryText = intent.semanticQuery() != null && !intent.semanticQuery().isBlank()
                ? intent.semanticQuery().trim()
                : userQuery;

        // 3. Tạo Search Request (Gọi hàm private đã tách ở dưới)
        SearchRequest.Builder requestBuilder = SearchRequest.builder()
                .query(queryText)
                .topK(5)
                .similarityThreshold(0.75);

        // Lấy Filter Expression từ hàm tách biệt
        Filter.Expression filterExpr = buildFilterExpression(intent);

        if (filterExpr != null) {
            requestBuilder.filterExpression(filterExpr);
        }

        log.info("Final search request with filter: {}", filterExpr);

        return vectorStore.similaritySearch(requestBuilder.build());
    }

    private Filter.Expression buildFilterExpression(SemanticSearch intent) {
        FilterExpressionBuilder b = new FilterExpressionBuilder();
        FilterExpressionBuilder.Op filterOp = null;

        if (intent.area() != null && !intent.area().isBlank()) {
            filterOp = b.in("areas", intent.area().trim());
        }

        if (intent.danceType() != null && !intent.danceType().isBlank()) {
            var typeFilter = b.in("dance_types", intent.danceType().trim());
            filterOp = (filterOp == null) ? typeFilter : b.and(filterOp, typeFilter);
        }

        if (intent.maxPrice() != null && intent.maxPrice() > 0) {
            var priceFilter = b.lte("price", intent.maxPrice());
            filterOp = (filterOp == null) ? priceFilter : b.and(filterOp, priceFilter);
        }

        return (filterOp != null) ? filterOp.build() : null;
    }
}