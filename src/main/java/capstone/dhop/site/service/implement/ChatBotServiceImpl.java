package capstone.dhop.site.service.implement;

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
     * Unified prompt - Spring AI StringTemplate format
     * Use <query> instead of {query}
     */
    private static final String UNIFIED_PROMPT = """
            Bạn là AI Chatbot thân thiện của D-HOP - nền tảng đặt lịch nhóm nhảy và biên đạo.
            
            Phân tích truy vấn và trả về JSON:
            
            1. Nếu hỏi về BIÊN ĐẠO (từ khóa: "biên đạo", "choreographer", "huấn luyện viên"):
               <json>
               \\{
                 "intent": "CHOREOGRAPHER",
                 "searchQuery": "<truy vấn ngắn gọn để search>"
               \\}
               </json>
            
            2. Nếu hỏi về NHÓM NHẢY (từ khóa: "nhóm nhảy", "dancer", "dance crew", "vũ đoàn"):
               <json>
               \\{
                 "intent": "DANCER",
                 "searchQuery": "<truy vấn ngắn gọn để search>"
               \\}
               </json>
            
            3. Nếu là câu hỏi CHUNG (hỏi về D-HOP, giá cả, cách dùng):
               <json>
               \\{
                 "intent": "GENERAL",
                 "response": "<câu trả lời ngắn gọn 2-3 câu>"
               \\}
               </json>
            
            QUAN TRỌNG:
            - Response PHẢI là JSON hợp lệ
            - KHÔNG thêm markdown ```json
            - searchQuery phải ngắn gọn, tập trung keyword chính
            
            Truy vấn người dùng: {userQuery}
            
            JSON:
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

            // Parse intent result
            IntentResult intentResult = parseIntentResult(aiResponse);
            log.info("Detected intent: {} for query: '{}'", intentResult.intent, userQuery);

            // Process based on intent
            return processIntent(intentResult, userQuery);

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
     * Parse JSON response from ChatClient
     */
    private IntentResult parseIntentResult(String aiResponse) {
        try {
            // Clean response (remove markdown if present)
            String cleaned = aiResponse
                    .trim()
                    .replaceAll("```json", "")
                    .replaceAll("```", "")
                    .replaceAll("<json>", "")
                    .replaceAll("</json>", "")
                    .trim();

            // Parse with Jackson
            JsonNode jsonNode = objectMapper.readTree(cleaned);

            String intent = jsonNode.has("intent")
                    ? jsonNode.get("intent").asText()
                    : "GENERAL";

            String searchQuery = jsonNode.has("searchQuery")
                    ? jsonNode.get("searchQuery").asText()
                    : null;

            String response = jsonNode.has("response")
                    ? jsonNode.get("response").asText()
                    : null;

            return new IntentResult(intent, searchQuery, response);

        } catch (JsonProcessingException e) {
            log.warn("Failed to parse AI response as JSON: {}", aiResponse, e);
            // Fallback: treat as general query
            return new IntentResult("GENERAL", null, aiResponse);
        }
    }

    /**
     * Process based on detected intent
     */
    private ChatBoxResponse processIntent(IntentResult result, String originalQuery) {
        String searchQuery = result.searchQuery != null ? result.searchQuery : originalQuery;

        return switch (result.intent.toUpperCase()) {
            case "CHOREOGRAPHER" -> searchChoreographer(searchQuery);
            case "DANCER" -> searchDancer(searchQuery);
            default -> new ChatBoxResponse(
                    RESPONSE_TYPE_GENERAL,
                    result.response != null
                            ? result.response
                            : "Xin lỗi, tôi chưa hiểu câu hỏi của bạn. Bạn có thể nói rõ hơn không?",
                    null
            );
        };
    }

    /**
     * Search for choreographers
     */
    private ChatBoxResponse searchChoreographer(String searchQuery) {
        try {
            List<?> results = semanticSearchService.retrieveChoreographer(searchQuery);
            log.info("Found {} choreographers for: {}", results.size(), searchQuery);

            if (results.isEmpty()) {
                return new ChatBoxResponse(
                        RESPONSE_TYPE_GENERAL,
                        "Không tìm thấy biên đạo phù hợp. Bạn có thể thử với tiêu chí khác không?",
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
     * Search for dancers
     */
    private ChatBoxResponse searchDancer(String searchQuery) {
        try {
            List<?> results = semanticSearchService.retrieveDancer(searchQuery);
            log.info("Found {} dancers for: {}", results.size(), searchQuery);

            if (results.isEmpty()) {
                return new ChatBoxResponse(
                        RESPONSE_TYPE_GENERAL,
                        "Không tìm thấy nhóm nhảy phù hợp. Bạn có thể thử với tiêu chí khác không?",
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
     * Internal record for intent result
     */
    private record IntentResult(String intent, String searchQuery, String response) {
    }
}
