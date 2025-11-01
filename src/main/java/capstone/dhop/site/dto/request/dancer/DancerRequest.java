package capstone.dhop.site.dto.request.dancer;

import capstone.dhop.site.dto.request.booking.BookingExtraServiceRequest;
import capstone.dhop.site.model.Booking;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Builder;
import lombok.Getter;

import java.util.List;

@Getter
@Builder
public class DancerRequest {

    @Schema(example = "")
    private Long dancerId;

    @Schema(example = "")
    private int teamsize;

    @Schema(example = "")
    private Long areaId;

    @Schema(example = "")
    private String location;

    private String detail;

    private List<BookingExtraServiceRequest> bookingExtraServiceRequests;


}
