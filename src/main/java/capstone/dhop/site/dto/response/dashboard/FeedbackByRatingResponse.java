package capstone.dhop.site.dto.response.dashboard;

import java.util.Map;
import lombok.*;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class FeedbackByRatingResponse {
    private Map<Integer, Long> ratingCount; // {1: 5, 2: 3, 3: 10, 4: 20, 5: 50}

    // Summary metrics
    private Summary summary;

    // Percentages
    private Map<Integer, Double> percentages; // {1: 5.68%, 2: 3.41%, ...}

    // Formatted
    private String formattedAverageRating; // "4.5 ⭐"
    private String ratingDistribution; // "5⭐: 56.8%, 4⭐: 22.7%, ..."

    // Trend comparison
    private TrendComparison trend;

    @Data
    @Builder
    @AllArgsConstructor
    @NoArgsConstructor
    public static class Summary {
        private Long totalFeedbacks;
        private Double averageRating;
        private Integer highestRating; // Rating có nhiều feedback nhất
        private Integer lowestRating; // Rating có ít feedback nhất
    }

    @Data
    @Builder
    @AllArgsConstructor
    @NoArgsConstructor
    public static class TrendComparison {
        private PreviousPeriod previousPeriod;
        private Change change;

        @Data
        @Builder
        @AllArgsConstructor
        @NoArgsConstructor
        public static class PreviousPeriod {
            private Double averageRating;
            private Long totalFeedbacks;
        }

        @Data
        @Builder
        @AllArgsConstructor
        @NoArgsConstructor
        public static class Change {
            private Double ratingChange;
            private Long feedbackChange;
            private String trend; // "up", "down", "stable"
        }
    }
}
