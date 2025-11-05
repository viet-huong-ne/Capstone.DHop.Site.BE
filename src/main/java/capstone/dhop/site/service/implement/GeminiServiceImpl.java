package capstone.dhop.site.service.implement;

import capstone.dhop.site.dto.response.chat_box.RecommendationRequest;
import capstone.dhop.site.service.interfaces.GeminiService;
import com.google.genai.Client;
import com.google.genai.types.GenerateContentResponse;
import com.google.gson.Gson;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
@Slf4j(topic = "Gemini Service")
class GeminiServiceImpl implements GeminiService {
    @Value("${google.gemini.api-key}")
    private String apiKey;

    private final Client client;
    private final Gson gson = new Gson();
    private static final String MODEL_NAME = "gemini-1.5-flash";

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
                Chỉ trả JSON, không giải thích thêm.
                """
                        .formatted(message);

        try {
            //            GenerateContentResponse response = client.models
            //                    .generateContent(
            //                            GenerateContentRequest.builder()
            //                                    .model(MODEL_NAME)
            //                                    .contents(
            //                                            List.of(
            //                                                    Content.builder()
            //                                                            .role("user")
            //                                                            .parts(List.of(Part.fromText(prompt)))
            //                                                            .build()
            //                                            )
            //                                    )
            //                                    .build()
            //                    );
            //
            //            String result = response.text();
            //            log.info("Gemini raw output: {}", result);

            return gson.fromJson("result", RecommendationRequest.class);

        } catch (Exception e) {
            log.error("Gemini intent extraction failed", e);
            RecommendationRequest fallback = new RecommendationRequest();
            fallback.setRecommendation(false);
            return fallback;
        }
    }

    @Override
    public String generateChatResponse(String prompt) {
        GenerateContentResponse response =
                client.models.generateContent("gemini-2.5-flash", "Explain how AI works in a few words", null);
        return response.text();
    }
}
