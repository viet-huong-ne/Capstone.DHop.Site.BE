package capstone.dhop.site.controller;

import static org.springframework.http.ResponseEntity.ok;

import capstone.dhop.site.dto.PageResponse;
import capstone.dhop.site.dto.request.chat.SearchUserRequest;
import capstone.dhop.site.dto.request.user.UserFilterRequest;
import capstone.dhop.site.dto.request.user.UserUpdateRequest;
import capstone.dhop.site.dto.response.user.CurrentUserInfoResponse;
import capstone.dhop.site.dto.response.user.UserDetailResponse;
import capstone.dhop.site.dto.response.user.UserResponse;
import capstone.dhop.site.model.enums.RoleEnum;
import capstone.dhop.site.service.interfaces.PaginationService;
import capstone.dhop.site.service.interfaces.UserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import java.text.ParseException;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
@Tag(
        name = "User Controller",
        description =
                """
        API quản lý thông tin user phía client (profile, tìm kiếm provider, ...).

        **Các nhóm chính:**
        - Tìm kiếm user (cho chat, chọn provider, ...)
        - Lấy thông tin user hiện tại (current logged-in user)
        - Lấy danh sách dancer / choreographer với filter & phân trang (dùng cho màn listing)
        - Update profile cơ bản của user
        """)
@RequestMapping("/users")
class UserController {

    private final UserService userService;
    private final PaginationService paginationService;

    @PostMapping("/search")
    @Operation(
            summary = "Tìm kiếm user theo tên (dùng cho chat / chọn người)",
            description =
                    """
            **Roles:** USER, DANCER, CHOREOGRAPHER, STAFF, ADMIN

            Tìm kiếm user theo từ khóa tên (hoặc điều kiện khác tùy `SearchUserRequest`) phục vụ cho:
            - Tìm user để tạo cuộc trò chuyện (chat)
            - Tìm provider nhanh theo tên

            **Request Body (`SearchUserRequest`):**
            - `keyword`: Từ khóa tìm kiếm (thường là tên / username / email)
            - Các field filter bổ sung (nếu có implement)

            **Response (`List<UserDetailResponse>`):**
            - Danh sách user thỏa điều kiện, mỗi phần tử gồm: id, name, avatar, role, ...
            """)
    ResponseEntity<List<UserDetailResponse>> searchUser(@RequestBody SearchUserRequest request) {
        return ok(userService.searchUser(request));
    }

    @GetMapping("/info")
    @Operation(
            summary = "Lấy thông tin chi tiết user hiện tại",
            description =
                    """
            **Roles:** Bất kỳ user đã đăng nhập.

            Lấy thông tin đầy đủ của tài khoản hiện tại để hiển thị ở:
            - Màn hình Profile
            - Header (avatar, tên, vai trò, ...).

            **Response (`CurrentUserInfoResponse`):**
            - Thông tin cơ bản: id, name, email, phone, avatar, role, ...
            - Các metadata khác tùy implement (số booking, rating, v.v.)
            """)
    ResponseEntity<CurrentUserInfoResponse> getCurrentUserInfo() throws ParseException {
        return ok(userService.getCurrentUserInfo());
    }

    @GetMapping("/{roleEnum}")
    @Operation(
            summary = "Danh sách CHOREOGRAPHER / DANCER với filter & phân trang",
            description =
                    """
            **Roles:** Public / USER (tùy rule quyền truy cập)

            Lấy danh sách provider (CHOREOGRAPHER hoặc DANCER) để hiển thị màn hình listing, có hỗ trợ filter và phân trang.

            **Path Parameters:**
            - `roleEnum`: `CHOREOGRAPHER` hoặc `DANCER`

            **Query Parameters:**
            - `name`: Tìm kiếm theo tên (contains, optional)
            - `areas`: Danh sách ID khu vực (lọc theo khu vực hoạt động)
            - `danceTypes`: Danh sách ID thể loại nhảy mà provider hỗ trợ
            - `pageNo`: Số trang (default: 1)
            - `pageSize`: Số lượng phần tử mỗi trang (default: 10)

            **Response (`PageResponse<List<UserResponse>>`):**
            - `content`: Danh sách provider (id, name, avatar, rating, area, danceTypes, giá tham khảo, ...)
            - `pageNo`, `pageSize`, `totalPages`, `totalElements`
            """)
    public ResponseEntity<PageResponse<List<UserResponse>>> getAllChoreographerOrDancer(
            @PathVariable RoleEnum roleEnum,
            @RequestParam(required = false) String name,
            @RequestParam(required = false) List<Long> areas,
            @RequestParam(required = false) List<Long> danceTypes,
            @RequestParam(defaultValue = "1") int pageNo,
            @RequestParam(defaultValue = "10") int pageSize) {

        UserFilterRequest filter = UserFilterRequest.builder()
                .name(name)
                .danceTypes(danceTypes)
                .areas(areas)
                .build();

        PageResponse<List<UserResponse>> response = paginationService.getPaginatedResponse(
                pageNo,
                pageSize,
                null,
                pageable -> userService.getAllChoreographerOrDancer(roleEnum, filter, pageable));

        return ok(response);
    }

    @PatchMapping("/profile")
    @Operation(
            summary = "Cập nhật thông tin profile cơ bản cho USER",
            description =
                    """
            **Roles:** USER, DANCER, CHOREOGRAPHER

            Cho phép user cập nhật một số thông tin profile như:
            - Tên hiển thị, mô tả, avatar
            - Thông tin liên hệ cơ bản (email/phone) nếu cho phép
            - Một số field giới thiệu khác (tùy `UserUpdateRequest`)

            **Request Body (`UserUpdateRequest`):**
            - Các field cần update, gửi theo dạng JSON.

            **Response:**
            - 200 OK nếu cập nhật thành công (không trả body).
            """)
    ResponseEntity<Void> updateProfile(@RequestBody UserUpdateRequest request) {
        userService.userUpdateProfile(request);
        return ok().build();
    }
}
