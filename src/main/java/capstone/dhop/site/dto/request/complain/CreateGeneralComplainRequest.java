package capstone.dhop.site.dto.request.complain;

import capstone.dhop.site.model.enums.ComplainType;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import java.util.List;
import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
public class CreateGeneralComplainRequest {

    @Schema(
            example = "1",
            description = "ID of the user subscription to complain about (optional, for subscription complains)")
    private Long userSubscriptionId;

    @NotNull(message = "Content is required")
    @Schema(example = "Hệ thống gặp lỗi khi thanh toán", description = "Content of the complaint")
    private String content;

    @NotNull(message = "Complain type is required")
    @Schema(example = "SYSTEM_ERROR", description = "Type of complaint")
    private ComplainType complainType;

    @Schema(
            example = "[\"https://example.com/evidence1.jpg\", \"https://example.com/evidence2.jpg\"]",
            description = "List of evidence URLs (JSON array)")
    private List<String> evidenceUrls;
}

