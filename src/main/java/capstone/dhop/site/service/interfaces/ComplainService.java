package capstone.dhop.site.service.interfaces;

import capstone.dhop.site.dto.request.complain.ComplainRequest;
import capstone.dhop.site.dto.response.complain.ComplainResponse;

public interface ComplainService {

    ComplainResponse bookingComplains(ComplainRequest complainRequest);

    ComplainResponse cancelBookingComplains(Long bookingId);

    ComplainResponse approveBookingComplains(Long bookingId);

    ComplainResponse completeBookingComplains(Long bookingId);

}
