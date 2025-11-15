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

    @Schema(example = "Cần dancerId")
    private Long dancerId;

    @Schema(example = "Cần lấy thông tin số lượng thành viên")
    private int teamsize;

    @Schema(example = "Cần lấy id của khu vực, cho id phường")
    private Long areaId;

    @Schema(example = "Cần lấy địa chỉ cụ thể ")
    private String location;

    @Schema(example = "Cần lấy thông tin chi tiết ")
    private String detail;

    private List<BookingExtraServiceRequest> bookingExtraServiceRequests;


}
