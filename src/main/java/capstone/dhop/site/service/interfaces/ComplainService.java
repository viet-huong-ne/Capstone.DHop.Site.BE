package capstone.dhop.site.service.interfaces;

import capstone.dhop.site.dto.request.complain.ComplainRequest;
import capstone.dhop.site.dto.response.complain.ComplainResponse;
import capstone.dhop.site.dto.PageResponse;
import java.util.List;

public interface ComplainService {

    ComplainResponse createBookingComplains(ComplainRequest complainRequest);

    ComplainResponse cancelBookingComplains(Long bookingId);

    ComplainResponse denyBookingComplains(Long bookingId);

    ComplainResponse approveBookingComplains(Long bookingId);

    ComplainResponse completeBookingComplains(Long bookingId);

    PageResponse<List<ComplainResponse>> listComplaints(Integer pageNo, Integer pageSize, String statusName);
}
