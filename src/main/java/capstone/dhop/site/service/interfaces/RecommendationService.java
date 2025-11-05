package capstone.dhop.site.service.interfaces;

import capstone.dhop.site.dto.response.chat_box.RecommendationRequest;
import java.util.List;

public interface RecommendationService {
    List<?> findRecommendations(RecommendationRequest intent);

    String buildRecommendationContext(List<?> list);
}
