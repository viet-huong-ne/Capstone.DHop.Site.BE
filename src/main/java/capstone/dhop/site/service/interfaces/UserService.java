package capstone.dhop.site.service.interfaces;

import capstone.dhop.site.dto.PageResponse;
import capstone.dhop.site.dto.ResponseData;
import capstone.dhop.site.dto.request.chat.SearchUserRequest;
import capstone.dhop.site.dto.request.user.CreateStaffRequest;
import capstone.dhop.site.dto.request.user.UserFilterRequest;
import capstone.dhop.site.dto.response.user.UserResponse;
import capstone.dhop.site.model.enums.RoleEnum;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;

public interface UserService {

    List<UserResponse> getAllUser();

    List<UserResponse> searchUser(SearchUserRequest request);

    UserResponse getCurrentUserInfo();

    void defaultAdmin();

    void defaultStaff();

    Page<UserResponse> getAllChoreographerOrDancer(RoleEnum role, UserFilterRequest filter, Pageable pageable);

    ResponseData createStaff(CreateStaffRequest request);
}
