package capstone.dhop.site.service.implement;

import capstone.dhop.site.dto.request.chat_box.SearchCriteria;
import capstone.dhop.site.dto.response.chat_box.ChatBoxResponse;
import capstone.dhop.site.service.interfaces.ChatBotService;
import capstone.dhop.site.service.interfaces.SemanticSearchService;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.prompt.Prompt;
import org.springframework.ai.chat.prompt.PromptTemplate;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
@Slf4j(topic = "Chat Bot Service")
class ChatBotServiceImpl implements ChatBotService {

    private final ChatClient chatClient;
    private final SemanticSearchService semanticSearchService;
    private final ObjectMapper objectMapper;

    // Response types
    private static final String RESPONSE_TYPE_CHOREOGRAPHER = "choreographer";
    private static final String RESPONSE_TYPE_DANCER = "dancer";
    private static final String RESPONSE_TYPE_GENERAL = "general";

    /**
     * Unified prompt - extracts full SearchCriteria from user query
     */
    private static final String UNIFIED_PROMPT = """
            Bạn là AI trích xuất thông tin tìm kiếm cho D-HOP - nền tảng đặt lịch nhóm nhảy và biên đạo.
            
            Phân tích truy vấn người dùng và trả về JSON với các trường sau:
            
            QUY TẮC XỬ LÝ:
            1. entityType: 
               - "DANCER" nếu tìm nhóm nhảy, dancer, dance crew, vũ đoàn
               - "CHOREOGRAPHY" nếu tìm biên đạo, choreographer, huấn luyện viên
               - null nếu câu hỏi chung
            
            2. danceType: Thể loại nhảy (Hip Hop, Ballet, Locking, Popping, Contemporary, K-pop, etc.)
            
            3. area: Khu vực/địa điểm (Sài Gòn, Tân Thới Hiệp, Thủ Dầu Một, etc.)
            
            4. Giá: Xử lý "k", "củ", "triệu" thành số
               - "dưới 5 triệu" -> maxPrice: 5000000
               - "trên 2 triệu" -> minPrice: 2000000
               - "từ 1-3 triệu" -> minPrice: 1000000, maxPrice: 3000000
            
            5. minExperience: Số năm kinh nghiệm TỐI THIỂU (số nguyên)
               - "5 năm kinh nghiệm" -> minExperience: 5
               - "kinh nghiệm 3 năm" -> minExperience: 3
            
            6. minTeamSize: Quy mô nhóm TỐI THIỂU (chỉ cho DANCER)
            
            7. query: Truy vấn đã được làm sạch để tìm kiếm semantic
            
            8. response: Chỉ dùng khi entityType là null (câu trả lời cho câu hỏi chung)
            
            Truy vấn người dùng: {userQuery}
            
            OUTPUT JSON (CHỈ TRẢ VỀ JSON, KHÔNG GIẢI THÍCH):
            """;

    @Override
    public ChatBoxResponse chatAndSearch(String userQuery) {
        if (userQuery == null || userQuery.trim().isEmpty()) {
            log.warn("Received empty query");
            return new ChatBoxResponse(
                    RESPONSE_TYPE_GENERAL,
                    "Xin chào! Tôi có thể giúp gì cho bạn về biên đạo hoặc nhóm nhảy?",
                    null
            );
        }

        try {
            // Use PromptTemplate with Spring AI format
            PromptTemplate template = new PromptTemplate(UNIFIED_PROMPT);
            Prompt prompt = template.create(Map.of("userQuery", userQuery));

            String aiResponse = chatClient.prompt(prompt).call().content();
            log.debug("AI response: {}", aiResponse);

            // Parse to SearchCriteria
            ParsedResult result = parseSearchCriteria(aiResponse);
            log.info("Extracted Criteria: {}", result.criteria);

            // Process based on entityType
            return processSearch(result, userQuery);

        } catch (Exception e) {
            log.error("Error processing chatbot query: {}", userQuery, e);
            return new ChatBoxResponse(
                    RESPONSE_TYPE_GENERAL,
                    "Xin lỗi, đã có lỗi xảy ra. Vui lòng thử lại sau.",
                    null
            );
        }
    }

    /**
     * Parse JSON response from ChatClient to SearchCriteria
     */
    private ParsedResult parseSearchCriteria(String aiResponse) {
        try {
            // Clean response
            String cleaned = aiResponse
                    .trim()
                    .replaceAll("```json", "")
                    .replaceAll("```", "")
                    .replaceAll("<json>", "")
                    .replaceAll("</json>", "")
                    .trim();

            JsonNode jsonNode = objectMapper.readTree(cleaned);

            String entityType = getTextOrNull(jsonNode, "entityType");
            String danceType = getTextOrNull(jsonNode, "danceType");
            String area = getTextOrNull(jsonNode, "area");
            String query = getTextOrNull(jsonNode, "query");
            String response = getTextOrNull(jsonNode, "response");
            
            BigDecimal minPrice = getBigDecimalOrNull(jsonNode, "minPrice");
            BigDecimal maxPrice = getBigDecimalOrNull(jsonNode, "maxPrice");
            Integer minExperience = getIntegerOrNull(jsonNode, "minExperience");
            Integer minTeamSize = getIntegerOrNull(jsonNode, "minTeamSize");

            SearchCriteria criteria = new SearchCriteria(
                    query,
                    entityType,
                    danceType,
                    area,
                    maxPrice,
                    minPrice,
                    minExperience,
                    minTeamSize
            );

            return new ParsedResult(criteria, response);

        } catch (JsonProcessingException e) {
            log.warn("Failed to parse AI response as JSON: {}", aiResponse, e);
            return new ParsedResult(
                    SearchCriteria.builder().query(aiResponse).build(),
                    null
            );
        }
    }

    private String getTextOrNull(JsonNode node, String field) {
        if (node.has(field) && !node.get(field).isNull()) {
            String value = node.get(field).asText();
            return value.isEmpty() ? null : value;
        }
        return null;
    }

    private BigDecimal getBigDecimalOrNull(JsonNode node, String field) {
        if (node.has(field) && !node.get(field).isNull() && node.get(field).isNumber()) {
            return BigDecimal.valueOf(node.get(field).asDouble());
        }
        return null;
    }

    private Integer getIntegerOrNull(JsonNode node, String field) {
        if (node.has(field) && !node.get(field).isNull() && node.get(field).isNumber()) {
            return node.get(field).asInt();
        }
        return null;
    }

    /**
     * Process search based on extracted criteria
     */
    private ChatBoxResponse processSearch(ParsedResult result, String originalQuery) {
        SearchCriteria criteria = result.criteria;

        // If no entityType detected, return general response
        if (criteria.entityType() == null) {
            return new ChatBoxResponse(
                    RESPONSE_TYPE_GENERAL,
                    result.response != null
                            ? result.response
                            : "Tôi là trợ lý tìm kiếm Dancer/Biên đạo. Bạn muốn tìm ai?",
                    null
            );
        }

        return switch (criteria.entityType().toUpperCase()) {
            case "CHOREOGRAPHY" -> searchChoreographer(criteria);
            case "DANCER" -> searchDancer(criteria);
            default -> new ChatBoxResponse(
                    RESPONSE_TYPE_GENERAL,
                    "Tôi chưa hiểu rõ bạn muốn tìm nhóm nhảy hay biên đạo.",
                    null
            );
        };
    }

    /**
     * Search for choreographers with criteria
     */
    private ChatBoxResponse searchChoreographer(SearchCriteria criteria) {
        try {
            List<?> results = semanticSearchService.retrieveChoreographerWithCriteria(criteria);
            log.info("Found {} choreographers for criteria: {}", results.size(), criteria);

            if (results.isEmpty()) {
                return new ChatBoxResponse(
                        RESPONSE_TYPE_GENERAL,
                        "Không tìm thấy biên đạo phù hợp với tiêu chí của bạn. Thử với tiêu chí khác?",
                        null
                );
            }

            return new ChatBoxResponse(RESPONSE_TYPE_CHOREOGRAPHER, null, results);
        } catch (Exception e) {
            log.error("Error searching choreographers", e);
            return new ChatBoxResponse(
                    RESPONSE_TYPE_GENERAL,
                    "Xin lỗi, không thể tìm kiếm biên đạo lúc này.",
                    null
            );
        }
    }

    /**
     * Search for dancers with criteria
     */
    private ChatBoxResponse searchDancer(SearchCriteria criteria) {
        try {
            List<?> results = semanticSearchService.retrieveDancerWithCriteria(criteria);
            log.info("Found {} dancers for criteria: {}", results.size(), criteria);

            if (results.isEmpty()) {
                return new ChatBoxResponse(
                        RESPONSE_TYPE_GENERAL,
                        "Không tìm thấy nhóm nhảy phù hợp với tiêu chí của bạn. Thử với tiêu chí khác?",
                        null
                );
            }

            return new ChatBoxResponse(RESPONSE_TYPE_DANCER, null, results);
        } catch (Exception e) {
            log.error("Error searching dancers", e);
            return new ChatBoxResponse(
                    RESPONSE_TYPE_GENERAL,
                    "Xin lỗi, không thể tìm kiếm nhóm nhảy lúc này.",
                    null
            );
        }
    }

    /**
     * Internal record for parsed result
     */
    private record ParsedResult(SearchCriteria criteria, String response) {
    }
}
