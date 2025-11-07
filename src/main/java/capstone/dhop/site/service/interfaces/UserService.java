package capstone.dhop.site.service.interfaces;

import capstone.dhop.site.dto.ResponseData;
import capstone.dhop.site.dto.request.chat.SearchUserRequest;
import capstone.dhop.site.dto.request.user.CreateStaffRequest;
import capstone.dhop.site.dto.request.user.UserFilterRequest;
import capstone.dhop.site.dto.request.user.UserUpdateRequest;
import capstone.dhop.site.dto.response.statistics.UserStatisticResponse;
import capstone.dhop.site.dto.response.user.UserDetailResponse;
import capstone.dhop.site.dto.response.user.UserResponse;
import capstone.dhop.site.model.enums.RoleEnum;
import java.util.List;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface UserService {

    Page<UserDetailResponse> getAllUser();

    List<UserResponse> searchUser(SearchUserRequest request);

    UserResponse getCurrentUserInfo();

    void defaultAdmin();

    void defaultStaff();

    UserStatisticResponse getStatistics();

    Page<UserResponse> getAllChoreographerOrDancer(RoleEnum role, UserFilterRequest filter, Pageable pageable);

    ResponseData createStaff(CreateStaffRequest request);

    void userUpdateProfile(UserUpdateRequest request);

    void banUser(Long id);
}
