package capstone.dhop.site.dto.payload;

public record SemanticSearch(
        String semanticQuery,
        String area,
        String danceType,
        Double maxPrice,
        Boolean sortRating) {
}
