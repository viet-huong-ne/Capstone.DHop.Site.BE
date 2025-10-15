package capstone.dhop.site.dto.request.choreographer;

import capstone.dhop.site.dto.request.booking.BookingExtraServiceRequest;
import capstone.dhop.site.dto.request.training.TrainingSessionRequest;
import io.swagger.v3.oas.annotations.media.Schema;
import java.util.List;
import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
public class ChoreographyBookingRequest {
    @Schema(example = "id biên đạo")
    private Long choreographerId;

    @Schema(example = "truyền id của phường vô cho t")
    private Long areaId;

    @Schema(example = "điền nều muốn tập địa điểm riêng")
    private String location;

    private String detail;

    private List<TrainingSessionRequest> trainingSessionRequests;

    private List<BookingExtraServiceRequest> bookingExtraServiceRequests;
}
