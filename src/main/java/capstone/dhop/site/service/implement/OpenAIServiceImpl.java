package capstone.dhop.site.service.implement;

import capstone.dhop.site.dto.response.chat_box.OpenAIChatResponse;
import capstone.dhop.site.dto.response.chat_box.RecommendationRequest;
import capstone.dhop.site.service.interfaces.OpenAIService;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.moderation.Moderation;
import org.springframework.ai.moderation.ModerationPrompt;
import org.springframework.ai.moderation.ModerationResponse;
import org.springframework.ai.moderation.ModerationResult;
import org.springframework.ai.openai.OpenAiModerationModel;
import org.springframework.ai.openai.OpenAiModerationOptions;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.util.List;
import java.util.Map;

import static java.text.Normalizer.Form.NFC;

@Service
@RequiredArgsConstructor
@Slf4j(topic = "OpenAI Service")
public class OpenAIServiceImpl implements OpenAIService {

    private final ObjectMapper objectMapper;
    private final OpenAiModerationModel openAiModerationModel;

    @Value("${spring.ai.openai.api-key}")
    private String apiKey;

    private static final String OPENAI_URL = "https://api.openai.com/v1/chat/completions";
    private static final String MODEL = "gpt-4.1-mini";

    @Override
    public RecommendationRequest extractIntent(String message) {

        String prompt =
                """
                        Phân tích xem người dùng có đang hỏi thuê nhóm nhảy hoặc biên đạo không.
                        Nếu có, trả về JSON dạng:
                        {
                            "role": "dancer" hoặc "choreographer",
                            "danceType": "loại nhảy",
                            "location": "địa điểm",
                            "maxPrice": "giá tối đa mỗi giờ",
                            "isRecommendation": true
                        }
                        Nếu không, trả về {"isRecommendation": false}.
                        Tin nhắn: %s
                        Chỉ trả JSON.
                        """
                        .formatted(message);

        try {
            RestTemplate rest = new RestTemplate();

            // Body JSON đúng chuẩn
            String body = objectMapper.writeValueAsString(
                    Map.of("model", MODEL, "messages", List.of(Map.of("role", "user", "content", prompt))));

            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            headers.setBearerAuth(apiKey);

            HttpEntity<String> request = new HttpEntity<>(body, headers);

            String responseJson = rest.postForObject(OPENAI_URL, request, String.class);

            log.info("OpenAI raw output: {}", responseJson);

            // parse JSON bằng Jackson
            OpenAIChatResponse response = objectMapper.readValue(responseJson, OpenAIChatResponse.class);

            String content = response.getChoices().get(0).getMessage().getContent();

            // parse JSON AI trả về thành object
            return objectMapper.readValue(content, RecommendationRequest.class);

        } catch (Exception e) {
            log.error("OpenAI intent extraction failed", e);
            RecommendationRequest fallback = new RecommendationRequest();
            fallback.setRecommendation(false);
            return fallback;
        }
    }

    @Override
    public String generateChatResponse(String prompt) {

        String systemInstruction =
                """
                        Bạn là AI Chatbot thân thiện và chuyên nghiệp của D-HOP,
                        một nền tảng đặt lịch nhóm nhảy và biên đạo.
                        Hãy trả lời ngắn gọn, tự nhiên, dễ hiểu và tập trung vào tư vấn.
                        """;

        try {
            RestTemplate rest = new RestTemplate();

            String body = objectMapper.writeValueAsString(Map.of(
                    "model",
                    "gpt-4.1",
                    "messages",
                    List.of(
                            Map.of("role", "system", "content", systemInstruction),
                            Map.of("role", "user", "content", prompt))));

            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            headers.setBearerAuth(apiKey);

            HttpEntity<String> request = new HttpEntity<>(body, headers);

            String responseJson = rest.postForObject(OPENAI_URL, request, String.class);

            OpenAIChatResponse response = objectMapper.readValue(responseJson, OpenAIChatResponse.class);

            return response.getChoices().get(0).getMessage().getContent();

        } catch (Exception e) {
            log.error("OpenAI chat generation failed", e);
            return "Xin lỗi, hệ thống đang gặp lỗi khi xử lý yêu cầu 😢";
        }
    }

    @Override
    public boolean containsInappropriateContent(String text) {
        String normalizedText = normalizeVietnameseText(text);

        OpenAiModerationOptions moderationOptions = OpenAiModerationOptions.builder()
                .model("omni-moderation-latest")
                .build();

        ModerationPrompt moderationPrompt = new ModerationPrompt(normalizedText, moderationOptions);
        ModerationResponse response = openAiModerationModel.call(moderationPrompt);

        Moderation moderation = response.getResult().getOutput();
        log.info("Moderation ID: {}", moderation.getId());
        log.info("Model used: {}", moderation.getModel());

        for (ModerationResult result : moderation.getResults()) {
            log.info("=== Moderation for comment: {}", text);
            if (result.isFlagged()) {
                return true;
            }
        }
        return false;
    }

    private String normalizeVietnameseText(String text) {
        if (text == null || text.isEmpty()) {
            return text;
        }

        text = text.trim().replaceAll("\\s+", " ");

        text = java.text.Normalizer.normalize(text, NFC);

        return text;
    }

}
