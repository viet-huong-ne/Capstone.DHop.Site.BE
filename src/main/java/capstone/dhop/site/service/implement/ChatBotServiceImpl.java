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

    ChatBotServiceImpl(ChatClient.Builder chatClient, SemanticSearchService semanticSearchService) {
        this.chatClient = chatClient.build();
        this.semanticSearchService = semanticSearchService;
    }

    private static final String INTENT_PROMPT_TEMPLATE =
            """
            Phân tích truy vấn của người dùng và xác định ý định.
            Nếu truy vấn liên quan đến 'biên đạo' hoặc 'choreographer', trả về 'CHOREOGRAPHER'.
            Nếu liên quan đến 'nhóm nhảy' hoặc 'dancer', trả về 'DANCER'.
            Nếu không rõ, trả về 'UNKNOWN'.

            Truy vấn: {query}
            Ý định:
            """;

    private static final String SYSTEM_INSTRUCTION =
            """
            Bạn là AI Chatbot thân thiện và chuyên nghiệp của D-HOP,
            một nền tảng đặt lịch nhóm nhảy và biên đạo.
            Hãy trả lời ngắn gọn, tự nhiên, dễ hiểu và tập trung vào tư vấn.
            {query}
            """;

    @Override
    public ChatBoxResponse chatAndSearch(String userQuery) {
        // Bước 1: Sử dụng OpenAI để xác định ý định
        String intent = determineIntent(userQuery);
        log.info("Detected intent for query '{}': {}", userQuery, intent);

        if ("CHOREOGRAPHER".equals(intent)) {
            List<?> results = semanticSearchService.retrieveChoreographer(userQuery);
            return new ChatBoxResponse("choreographer", null, results);
        } else if ("DANCER".equals(intent)) {
            List<?> results = semanticSearchService.retrieveDancer(userQuery);
            return new ChatBoxResponse("dancer", null, results);
        } else {
            PromptTemplate promptTemplate = new PromptTemplate(SYSTEM_INSTRUCTION);
            Prompt prompt = promptTemplate.create(Map.of("query", userQuery));
            String message = chatClient.prompt(prompt).call().content();
            return new ChatBoxResponse("general", message, null);
        }
    }

    private String determineIntent(String query) {
        Prompt prompt = new Prompt(INTENT_PROMPT_TEMPLATE.replace("{query}", query));
        return Objects.requireNonNull(chatClient.prompt(prompt).call().content())
                .trim()
                .toUpperCase();
    }
}
