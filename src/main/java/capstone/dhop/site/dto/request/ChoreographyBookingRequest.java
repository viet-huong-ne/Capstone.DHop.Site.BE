package capstone.dhop.site.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Builder;
import lombok.Getter;

import java.time.Instant;
import java.util.HashMap;
import java.util.List;

@Getter
@Builder
public class ChoreographyBookingRequest {
    private Integer id;
    private String fullname;
    @Schema(example = "điền nều muốn tập địa điểm riêng")
    private String location;
    private String note;
    private List<TrainingSessionRequest> trainingSessionRequests;
    private List<BookingExtraServiceRequest> bookingExtraServiceRequests;
//    private
}
