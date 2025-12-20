package capstone.dhop.site.dto.request.chat_box;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.Builder;

import java.math.BigDecimal;

@Builder
@JsonInclude(JsonInclude.Include.NON_NULL)
public record SearchCriteria(
    String query,           // Câu hỏi gốc hoặc từ khóa chính đã được làm sạch
    String entityType,      // "DANCER" hoặc "CHOREOGRAPHY" hoặc null (cả 2)
    String danceType,       // Ví dụ: "Hip Hop", "Ballet"
    String area,            // Ví dụ: "Sài Gòn", "Tân Thới Hiệp"
    BigDecimal maxPrice,    // Giá tối đa
    BigDecimal minPrice,    // Giá tối thiểu
    Integer minExperience,  // Số năm kinh nghiệm tối thiểu
    Integer minTeamSize     // Quy mô nhóm tối thiểu (chỉ dùng cho Dancer)
) {}
