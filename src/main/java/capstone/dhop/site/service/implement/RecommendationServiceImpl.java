package capstone.dhop.site.service.implement;

import capstone.dhop.site.dto.response.chat_box.RecommendationRequest;
import capstone.dhop.site.model.Choreography;
import capstone.dhop.site.model.Dancer;
import capstone.dhop.site.repository.ChoreographyRepository;
import capstone.dhop.site.repository.DancerRepository;
import capstone.dhop.site.service.interfaces.RecommendationService;
import java.util.Collections;
import java.util.List;

import capstone.dhop.site.service.interfaces.SemanticSearchService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
@Slf4j(topic = "Recommendation Service")
public class RecommendationServiceImpl implements RecommendationService {
    private final DancerRepository dancerRepository;
    private final ChoreographyRepository choreographyRepository;
    private final SemanticSearchService semanticSearchService;

    @Override
    public List<?> findRecommendations(RecommendationRequest intent) {

        String query = """
                Tôi cần tìm %s
                Style: %s
                Location: %s
                Max price: %s
                """.formatted(
                intent.getRole(),
                intent.getDanceType(),
                intent.getLocation(),
                intent.getMaxPrice()
        );

        if ("dancer".equalsIgnoreCase(intent.getRole())) {
            return semanticSearchService.retrieveDancer(query);
        } else {
            return semanticSearchService.retrieveChoreographer(query);
        }
    }

    @Override
    public String buildRecommendationContext(List<?> list) {
        StringBuilder context = new StringBuilder("Danh sách gợi ý:\n");
        for (Object obj : list) {
            if (obj instanceof Dancer d) {
                context.append("- ")
                        .append(d.getDanceCrewName())
                        .append(" | Style: ")
                        .append(d.getDanceTypes())
                        .append(" | Location: ")
                        .append(d.getAreas())
                        .append(" | Price: ")
                        .append(d.getPrice())
                        .append("₫/h\n");
            } else if (obj instanceof Choreography c) {
                context.append("- ")
                        .append(c.getNickName())
                        .append(" | Style: ")
                        .append(c.getDanceTypes())
                        .append(" | Location: ")
                        .append(c.getAreas())
                        .append(" | Price: ")
                        .append(c.getPrice())
                        .append("₫/h\n");
            }
        }
        return context.toString();
    }
}
