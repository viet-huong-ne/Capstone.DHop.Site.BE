package capstone.dhop.site.dto.request.complain;

import capstone.dhop.site.model.enums.ComplainType;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import java.util.List;
import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
public class CreateComplainRequest {

    @Schema(example = "1", description = "ID of the booking to complain about (required for booking complains)")
    private Long bookingId;

    @Schema(
            example = "1",
            description = "ID of the user subscription to complain about (required for subscription complains)")
    private Long userSubscriptionId;

    @NotNull(message = "Content is required")
    @Schema(example = "Nhóm nhảy không xuất hiện tại địa điểm đã hẹn", description = "Content of the complaint")
    private String content;

    @NotNull(message = "Complain type is required")
    @Schema(example = "QUALITY_NO_SHOW", description = "Type of complaint")
    private ComplainType complainType;

    @Schema(
            example = "[\"https://example.com/evidence1.jpg\", \"https://example.com/evidence2.jpg\"]",
            description = "List of evidence URLs (JSON array)")
    private List<String> evidenceUrls;
}
