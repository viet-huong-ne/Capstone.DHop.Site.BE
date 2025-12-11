package capstone.dhop.site.service.implement;

import capstone.dhop.site.dto.response.chat_box.ChatBoxResponse;
import capstone.dhop.site.service.interfaces.ChatBotService;
import capstone.dhop.site.service.interfaces.SemanticSearchService;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.prompt.Prompt;
import org.springframework.ai.chat.prompt.PromptTemplate;
import org.springframework.stereotype.Service;

@Service
@Slf4j(topic = "Chat Bot Service")
class ChatBotServiceImpl implements ChatBotService {
    private final ChatClient chatClient;
    private final SemanticSearchService semanticSearchService;

    // Constants
    private static final String INTENT_CHOREOGRAPHER = "CHOREOGRAPHER";
    private static final String INTENT_DANCER = "DANCER";
    private static final String INTENT_GENERAL = "GENERAL";

    private static final String RESPONSE_TYPE_CHOREOGRAPHER = "choreographer";
    private static final String RESPONSE_TYPE_DANCER = "dancer";
    private static final String RESPONSE_TYPE_GENERAL = "general";

    ChatBotServiceImpl(ChatClient.Builder chatClient, SemanticSearchService semanticSearchService) {
        this.chatClient = chatClient.build();
        this.semanticSearchService = semanticSearchService;
    }

    /**
     * Unified prompt: xác định intent VÀ trả lời trong 1 lần gọi AI
     * Giảm latency và cost từ 2 API calls xuống còn 1
     */
    private static final String UNIFIED_PROMPT_TEMPLATE =
            """
            Bạn là AI Chatbot thân thiện và chuyên nghiệp của D-HOP,
            một nền tảng đặt lịch nhóm nhảy và biên đạo.
            
            **Phân tích truy vấn của người dùng và xác định ý định:**
            - Nếu người dùng hỏi về BIÊN ĐẠO/CHOREOGRAPHER (ví dụ: "tìm biên đạo hip hop", "choreographer giỏi ở quận 1"), 
              trả về JSON: {{"intent": "CHOREOGRAPHER", "searchQuery": "<truy vấn tìm kiếm>"}}
            - Nếu người dùng hỏi về NHÓM NHẢY/DANCER (ví dụ: "tìm nhóm nhảy breakdance", "dancer có kinh nghiệm"),
              trả về JSON: {{"intent": "DANCER", "searchQuery": "<truy vấn tìm kiếm>"}}
            - Nếu là câu hỏi CHUNG về dịch vụ/thông tin (ví dụ: "D-HOP là gì?", "giá cả như thế nào?"),
              trả về JSON: {{"intent": "GENERAL", "response": "<câu trả lời ngắn gọn, thân thiện>"}}
            
            **Lưu ý:**
            - Phản hồi PHẢI là JSON hợp lệ, không có text thừa
            - searchQuery nên là cụm từ ngắn gọn, tập trung vào thể loại nhảy, khu vực, yêu cầu cụ thể
            - response cho GENERAL phải ngắn gọn (2-3 câu), tự nhiên, và hữu ích
            
            **Truy vấn người dùng:** {query}
            
            **JSON response:**
            """;

    @Override
    public ChatBoxResponse chatAndSearch(String userQuery) {
        if (userQuery == null || userQuery.trim().isEmpty()) {
            log.warn("Received empty query");
            return new ChatBoxResponse(RESPONSE_TYPE_GENERAL,
                    "Xin chào! Tôi có thể giúp gì cho bạn về biên đạo hoặc nhóm nhảy?", null);
        }

        try {
            // Gọi AI 1 lần duy nhất với unified prompt
            PromptTemplate template = new PromptTemplate(UNIFIED_PROMPT_TEMPLATE);
            Prompt prompt = template.create(Map.of("query", userQuery));

            String aiResponse = chatClient.prompt(prompt).call().content();
            log.debug("AI unified response: {}", aiResponse);

            // Parse JSON response
            IntentResult intentResult = parseIntentResult(aiResponse);
            log.info("Detected intent: {} for query: '{}'", intentResult.intent, userQuery);

            return processIntent(intentResult, userQuery);

        } catch (Exception e) {
            log.error("Error processing chatbot query: {}", userQuery, e);
            return new ChatBoxResponse(RESPONSE_TYPE_GENERAL,
                    "Xin lỗi, đã có lỗi xảy ra. Vui lòng thử lại sau.", null);
        }
    }

    /**
     * Parse JSON response từ AI
     * Format: {"intent": "CHOREOGRAPHER|DANCER|GENERAL", "searchQuery": "...", "response": "..."}
     */
    private IntentResult parseIntentResult(String aiResponse) {
        try {
            // Simple JSON parsing (có thể thay bằng Jackson/Gson cho robust hơn)
            String cleaned = aiResponse.trim()
                    .replaceAll("```json", "")
                    .replaceAll("```", "")
                    .trim();

            String intent = extractJsonValue(cleaned, "intent");
            String searchQuery = extractJsonValue(cleaned, "searchQuery");
            String response = extractJsonValue(cleaned, "response");

            return new IntentResult(
                    intent != null ? intent.toUpperCase() : INTENT_GENERAL,
                    searchQuery,
                    response
            );
        } catch (Exception e) {
            log.warn("Failed to parse AI response as JSON: {}", aiResponse, e);
            // Fallback: xử lý như general query
            return new IntentResult(INTENT_GENERAL, null, aiResponse);
        }
    }

    /**
     * Extract value from simple JSON string
     */
    private String extractJsonValue(String json, String key) {
        String pattern = "\"" + key + "\"\\s*:\\s*\"([^\"]+)\"";
        java.util.regex.Pattern p = java.util.regex.Pattern.compile(pattern);
        java.util.regex.Matcher m = p.matcher(json);
        return m.find() ? m.group(1) : null;
    }

    /**
     * Process based on detected intent
     */
    private ChatBoxResponse processIntent(IntentResult result, String originalQuery) {
        String searchQuery = result.searchQuery != null ? result.searchQuery : originalQuery;

        return switch (result.intent) {
            case INTENT_CHOREOGRAPHER -> {
                try {
                    List<?> results = semanticSearchService.retrieveChoreographer(searchQuery);
                    log.info("Found {} choreographers for query: {}", results.size(), searchQuery);
                    yield new ChatBoxResponse(RESPONSE_TYPE_CHOREOGRAPHER, null, results);
                } catch (Exception e) {
                    log.error("Error retrieving choreographers", e);
                    yield new ChatBoxResponse(RESPONSE_TYPE_GENERAL,
                            "Xin lỗi, không thể tìm kiếm biên đạo lúc này.", null);
                }
            }
            case INTENT_DANCER -> {
                try {
                    List<?> results = semanticSearchService.retrieveDancer(searchQuery);
                    log.info("Found {} dancers for query: {}", results.size(), searchQuery);
                    yield new ChatBoxResponse(RESPONSE_TYPE_DANCER, null, results);
                } catch (Exception e) {
                    log.error("Error retrieving dancers", e);
                    yield new ChatBoxResponse(RESPONSE_TYPE_GENERAL,
                            "Xin lỗi, không thể tìm kiếm nhóm nhảy lúc này.", null);
                }
            }
            default -> new ChatBoxResponse(RESPONSE_TYPE_GENERAL,
                    result.response != null ? result.response : "Xin lỗi, tôi chưa hiểu câu hỏi của bạn.",
                    null);
        };
    }

    /**
     * Internal class để hold intent parsing result
     */
    private record IntentResult(String intent, String searchQuery, String response) {}
}
