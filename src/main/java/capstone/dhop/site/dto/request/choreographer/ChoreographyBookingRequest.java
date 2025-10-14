package capstone.dhop.site.dto.request.choreographer;

import capstone.dhop.site.dto.request.booking.BookingExtraServiceRequest;
import capstone.dhop.site.dto.request.training.TrainingSessionRequest;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Builder;
import lombok.Getter;

import java.util.List;

@Getter
@Builder
public class ChoreographyBookingRequest {
    @Schema(example = "truyền cho t id người đặt")
    private Integer userId;

    private String fullname;

    @Schema(example = "điền nều muốn tập địa điểm riêng")
    private String location;

    private String note;

    private List<TrainingSessionRequest> trainingSessionRequests;

    private List<BookingExtraServiceRequest> bookingExtraServiceRequests;
}
