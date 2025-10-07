package capstone.dhop.site.service.interfaces;

import capstone.dhop.site.dto.request.SearchUserRequest;
import capstone.dhop.site.dto.response.UserResponse;
import capstone.dhop.site.model.User;
import java.util.List;

public interface UserService {

    List<UserResponse> getAllUser();

    List<UserResponse> searchUser(SearchUserRequest request);

    User getCurrentUser(String userUUID);

    UserResponse getCurrentUserInfo();

    void defaultAdmin();
}
