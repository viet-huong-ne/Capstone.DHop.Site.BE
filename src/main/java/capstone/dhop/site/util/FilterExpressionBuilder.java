package capstone.dhop.site.util;

import capstone.dhop.site.dto.request.chat_box.SearchCriteria;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import lombok.extern.slf4j.Slf4j;

@Slf4j
public class FilterExpressionBuilder {
    // Metadata field names
    private static final String ENTITY_TYPE = "entityType";
    private static final String DANCE_TYPE = "danceType"; // List field for 'in' operator
    private static final String AREA = "area"; // List field for 'in' operator
    private static final String PRICE = "price";
    private static final String EXPERIENCE = "experience";
    private static final String TEAM_SIZE = "teamSize";

    public static String buildFilterExpression(SearchCriteria criteria) {
        if (criteria == null) {
            return null;
        }

        List<String> filters = new ArrayList<>();

        // Filter theo entityType (DANCER hoặc CHOREOGRAPHY)
        if (criteria.entityType() != null && !criteria.entityType().trim().isEmpty()) {
            filters.add(String.format(
                    "%s == '%s'", ENTITY_TYPE, criteria.entityType().trim()));
        }

        // NOTE: danceType and area filtering is handled by semantic search through content text
        // Spring AI filter expressions don't support 'contains' or pattern matching for List/String fields
        // The vector store content includes dance types and areas in natural language for semantic matching

        // Filter theo price range
        if (criteria.minPrice() != null && criteria.maxPrice() != null) {
            filters.add(String.format("%s >= %s && %s <= %s", PRICE, criteria.minPrice(), PRICE, criteria.maxPrice()));
        } else if (criteria.minPrice() != null) {
            filters.add(String.format("%s >= %s", PRICE, criteria.minPrice()));
        } else if (criteria.maxPrice() != null) {
            filters.add(String.format("%s <= %s", PRICE, criteria.maxPrice()));
        }

        // Filter theo experience (số năm kinh nghiệm tối thiểu) - strict: phải có experience và >= minExperience
        if (criteria.minExperience() != null && criteria.minExperience() > 0) {
            filters.add(String.format("%s >= %d", EXPERIENCE, criteria.minExperience()));
        }

        // Filter theo teamSize (chỉ dùng cho DANCER) - strict: phải có teamSize và >= minTeamSize
        if (criteria.minTeamSize() != null && criteria.minTeamSize() > 0) {
            filters.add(String.format("%s >= %d", TEAM_SIZE, criteria.minTeamSize()));
        }

        // Kết hợp các filters với AND operator
        if (filters.isEmpty()) {
            return null;
        }

        String expression = String.join(" && ", filters);
        log.debug("Built filter expression: {}", expression);
        return expression;
    }
    /**
     * Xây dựng filter expression đơn giản chỉ theo entityType
     *
     * @param entityType DANCER hoặc CHOREOGRAPHY
     * @return Filter expression string
     */
    public static String buildEntityTypeFilter(String entityType) {
        if (entityType == null || entityType.trim().isEmpty()) {
            return null;
        }
        return String.format("%s == '%s'", ENTITY_TYPE, entityType.trim());
    }

    /**
     * Validate SearchCriteria trước khi build filter
     *
     * @param criteria SearchCriteria cần validate
     * @return true nếu valid, false nếu không
     */
    public static boolean validateCriteria(SearchCriteria criteria) {
        if (criteria == null) {
            return false;
        }

        // Validate price range
        if (criteria.minPrice() != null && criteria.maxPrice() != null) {
            if (criteria.minPrice().compareTo(criteria.maxPrice()) > 0) {
                log.warn(
                        "Invalid price range: minPrice ({}) > maxPrice ({})", criteria.minPrice(), criteria.maxPrice());
                return false;
            }
        }

        // Validate negative values
        if (criteria.minPrice() != null && criteria.minPrice().compareTo(BigDecimal.ZERO) < 0) {
            log.warn("Invalid minPrice: {}", criteria.minPrice());
            return false;
        }

        if (criteria.maxPrice() != null && criteria.maxPrice().compareTo(BigDecimal.ZERO) < 0) {
            log.warn("Invalid maxPrice: {}", criteria.maxPrice());
            return false;
        }

        if (criteria.minExperience() != null && criteria.minExperience() < 0) {
            log.warn("Invalid minExperience: {}", criteria.minExperience());
            return false;
        }

        if (criteria.minTeamSize() != null && criteria.minTeamSize() < 0) {
            log.warn("Invalid minTeamSize: {}", criteria.minTeamSize());
            return false;
        }

        return true;
    }
}
