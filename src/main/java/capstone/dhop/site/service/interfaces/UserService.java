package capstone.dhop.site.service.interfaces;

import capstone.dhop.site.dto.request.chat.SearchUserRequest;
import capstone.dhop.site.dto.response.user.UserResponse;
import capstone.dhop.site.model.User;
import java.util.List;

public interface UserService {

    List<UserResponse> getAllUser();

    List<UserResponse> searchUser(SearchUserRequest request);

    User getCurrentUser(String userUUID);

    UserResponse getCurrentUserInfo();

    void defaultAdmin();
}
