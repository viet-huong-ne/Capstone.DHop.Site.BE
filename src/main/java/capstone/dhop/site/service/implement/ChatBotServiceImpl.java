package capstone.dhop.site.service.implement;

import capstone.dhop.site.dto.response.chat_box.ChatBoxResponse;
import capstone.dhop.site.dto.response.choreographer.ChoreographerResponse;
import capstone.dhop.site.dto.response.dancer.DancerResponse;
import capstone.dhop.site.service.interfaces.ChatBotService;
import capstone.dhop.site.service.interfaces.SemanticSearchService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.prompt.Prompt;
import org.springframework.ai.chat.prompt.PromptTemplate;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;

@Service
@Slf4j(topic = "Chat Bot Service")
class ChatBotServiceImpl implements ChatBotService {
    private final ChatClient chatClient;
    private final SemanticSearchService semanticSearchService;

    ChatBotServiceImpl(ChatClient.Builder chatClient, SemanticSearchService semanticSearchService) {
        this.chatClient = chatClient.build();
        this.semanticSearchService = semanticSearchService;
    }

    private static final String INTENT_PROMPT_TEMPLATE = """
            Phân tích truy vấn của người dùng và xác định ý định.
            Nếu truy vấn liên quan đến 'biên đạo' hoặc 'choreographer', trả về 'CHOREOGRAPHER'.
            Nếu liên quan đến 'nhóm nhảy' hoặc 'dancer', trả về 'DANCER'.
            Nếu không rõ, trả về 'UNKNOWN'.
            
            Truy vấn: {query}
            Ý định:
            """;

    @Override
    public ChatBoxResponse chatAndSearch(String userQuery) {
        // Bước 1: Sử dụng OpenAI để xác định ý định
        String intent = determineIntent(userQuery);
        log.info("Detected intent for query '{}': {}", userQuery, intent);

        // Bước 2: Gọi semantic search dựa trên ý định
        if ("CHOREOGRAPHER".equals(intent)) {
            List<ChoreographerResponse> results = semanticSearchService.retrieveChoreographer(userQuery);
            return new ChatBoxResponse("choreographer", null, results);
        } else if ("DANCER".equals(intent)) {
            List<DancerResponse> results = semanticSearchService.retrieveDancer(userQuery);
            return new ChatBoxResponse("dancer", null, results);
        } else {
            // Nếu không rõ ý định, trả lời chung qua OpenAI
            PromptTemplate promptTemplate = new PromptTemplate("Trả lời truy vấn này một cách hữu ích: {query}");
            Prompt prompt = promptTemplate.create(Map.of("query", userQuery));
            String message = chatClient.prompt(prompt).call().content();
            return new ChatBoxResponse("general", message, null);
        }
    }

    private String determineIntent(String query) {
        Prompt prompt = new Prompt(INTENT_PROMPT_TEMPLATE.replace("{query}", query));
        return chatClient.prompt(prompt).call().content().trim().toUpperCase();
    }
}
