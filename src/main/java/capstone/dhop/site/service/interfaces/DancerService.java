package capstone.dhop.site.service.interfaces;

import capstone.dhop.site.dto.request.dancer.DancerSetStatusBookingRequest;
import capstone.dhop.site.dto.request.dancer.DancerUpdateRequest;
import capstone.dhop.site.dto.request.user.UserUpdateProfile;
import capstone.dhop.site.dto.response.dancer.DancerSetStatusBookingResponse;

public interface DancerService {
    void dancerUpdateProfile(UserUpdateProfile request);

    void dancerUpdateInformation(DancerUpdateRequest request);

    DancerSetStatusBookingResponse applyBookingForDancer (DancerSetStatusBookingRequest request);

    DancerSetStatusBookingResponse rejectBookingForDancer (DancerSetStatusBookingRequest request);

    DancerSetStatusBookingResponse startWorkForDancer(DancerSetStatusBookingRequest request);

}
