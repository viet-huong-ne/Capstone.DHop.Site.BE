package capstone.dhop.site.service.implement;

import capstone.dhop.site.dto.response.chat_box.ChatBoxResponse;
import capstone.dhop.site.service.interfaces.ChatBoxService;
import capstone.dhop.site.service.interfaces.GeminiService;
import capstone.dhop.site.service.interfaces.RecommendationService;
import java.util.List;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
@Slf4j(topic = "Chat box Service")
public class ChatBoxServiceImpl implements ChatBoxService {
    private final GeminiService geminiService;
    private final RecommendationService recommendationService;

    @Override
    public ChatBoxResponse chat(String message) {
        // Step 1: extract intent from user message
        var intent = geminiService.extractIntent(message);

        // Step 2: if intent asks for recommendation, fetch items and build context
        if (intent.isRecommendation()) {
            List<?> items = recommendationService.findRecommendations(intent);
            String context = recommendationService.buildRecommendationContext(items);

            // Compose prompt with user message and recommendation context
            String prompt =
                    """
					Người dùng hỏi: %s
					
					Ngữ cảnh gợi ý (dựa trên cơ sở dữ liệu hiện có):
					%s
					
					Hãy trả lời ngắn gọn, thân thiện, nêu bật 3-5 lựa chọn phù hợp nhất và hướng dẫn người dùng cách đặt lịch.
					"""
                            .formatted(message, context);

            String reply = geminiService.generateChatResponse(prompt);
            return ChatBoxResponse.builder()
                    .reply(reply)
                    .recommendation(true)
                    .items(items)
                    .build();
        }

        // Step 3: normal chat response
        String reply = geminiService.generateChatResponse(message);
        return ChatBoxResponse.builder()
                .reply(reply)
                .recommendation(false)
                .items(List.of())
                .build();
    }
}
