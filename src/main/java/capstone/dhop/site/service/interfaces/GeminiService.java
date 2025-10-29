package capstone.dhop.site.service.interfaces;

import capstone.dhop.site.dto.response.chat_box.RecommendationRequest;

public interface GeminiService {
     RecommendationRequest extractIntent(String message);
     String generateChatResponse(String prompt);
}
