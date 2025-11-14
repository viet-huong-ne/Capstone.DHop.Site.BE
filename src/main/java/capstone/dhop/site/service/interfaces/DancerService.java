package capstone.dhop.site.service.interfaces;

import capstone.dhop.site.dto.request.dancer.DancerUpdateRequest;
import capstone.dhop.site.dto.request.user.UserUpdateProfile;

public interface DancerService {
    void dancerUpdateProfile(UserUpdateProfile request);

    void dancerUpdateInformation(DancerUpdateRequest request);

    //    void assignBookingForCrew ();
}
