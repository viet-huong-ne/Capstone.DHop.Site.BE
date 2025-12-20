package capstone.dhop.site.service.interfaces;

import capstone.dhop.site.dto.request.chat.SearchUserRequest;
import capstone.dhop.site.dto.request.user.UserFilterRequest;
import capstone.dhop.site.dto.request.user.UserUpdateRequest;
import capstone.dhop.site.dto.response.staff.StaffDetailResponse;
import capstone.dhop.site.dto.response.user.CurrentUserInfoResponse;
import capstone.dhop.site.dto.response.user.UserDetailResponse;
import capstone.dhop.site.dto.response.user.UserResponse;
import capstone.dhop.site.model.User;
import capstone.dhop.site.model.enums.RoleEnum;
import java.text.ParseException;
import java.util.List;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface UserService {

    Page<UserDetailResponse> getAllUser();

    List<UserDetailResponse> searchUser(SearchUserRequest request);

    CurrentUserInfoResponse getCurrentUserInfo() throws ParseException;

    Page<UserResponse> getAllChoreographerOrDancer(RoleEnum role, UserFilterRequest filter, Pageable pageable);

    void userUpdateProfile(UserUpdateRequest request);

    User getUserById(Long id);

    Page<StaffDetailResponse> getAllStaff();

    User getUserByUUID(String uuid);
}
