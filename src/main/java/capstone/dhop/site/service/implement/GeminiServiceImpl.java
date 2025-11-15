package capstone.dhop.site.service.implement;

import capstone.dhop.site.dto.response.chat_box.RecommendationRequest;
import capstone.dhop.site.service.interfaces.GeminiService;

// Thêm các imports cần thiết cho SDK
import com.google.genai.Client;
import com.google.genai.types.Content;
import com.google.genai.types.Part;
import com.google.genai.types.GenerateContentResponse;
// PHẢI SỬ DỤNG GenerateContentRequest cho SDK 1.0.0
//import com.google.genai.types.GenerateContentRequest;
import com.google.gson.Gson;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j(topic = "Gemini Service")
public class GeminiServiceImpl implements GeminiService {
    //private final Client client;
    private final Gson gson = new Gson();
    private static final String MODEL_NAME = "gemini-1.5-flash";

    @Override
    public RecommendationRequest extractIntent(String message) {

        String prompt = """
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
                """.formatted(message);

        try {
//            GenerateContentRequest request = GenerateContentRequest.builder()
//                    .model(MODEL_NAME)
//                    .contents(
//                            List.of(
//                                    Content.builder()
//                                            .role("user")
//                                            .parts(List.of(Part.fromText(prompt)))
//                                            .build()
//                            )
//                    )
//                    .build();
//
//            GenerateContentResponse response = client.generateContent(request);

            String result = "response.text()";
            log.info("Gemini raw output: {}", result);

            return gson.fromJson(result, RecommendationRequest.class);

        } catch (Exception e) {
            log.error("Gemini intent extraction failed", e);
            RecommendationRequest fallback = new RecommendationRequest();
            fallback.setRecommendation(false);
            return fallback;
        }
    }

    @Override
    public String generateChatResponse(String prompt) {

        // System prompt để định hướng phản hồi của AI
        String systemInstruction = "Bạn là AI Chatbot thân thiện và chuyên nghiệp của D-HOP, một nền tảng đặt lịch nhóm nhảy và biên đạo. Hãy trả lời câu hỏi của người dùng một cách nhiệt tình và đưa ra lời khuyên liên quan đến việc thuê nhóm nhảy, biên đạo, hoặc các dịch vụ biểu diễn.";

        // Sử dụng một lượt hội thoại đơn giản (user) để tương thích SDK
//        GenerateContentRequest request = GenerateContentRequest.builder()
//                .model(MODEL_NAME)
//                .contents(
//                        List.of(
//                                Content.builder()
//                                        .role("user")
//                                        .parts(List.of(Part.fromText(systemInstruction + "\n\nCâu hỏi: " + prompt)))
//                                        .build()
//                        )
//                )
//                .build();
//
//        GenerateContentResponse response = client.generateContent(request);
        return "response.text()";
    }
}