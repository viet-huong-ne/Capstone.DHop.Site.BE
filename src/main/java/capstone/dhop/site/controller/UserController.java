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
@Tag(name = "User Controller")
@RequestMapping("/users")
class UserController {

    private final UserService userService;
    private final PaginationService paginationService;

    @PostMapping("/search")
    @Operation(summary = "Search user by name")
    ResponseEntity<List<UserDetailResponse>> searchUser(@RequestBody SearchUserRequest request) {
        return ok(userService.searchUser(request));
    }

    @GetMapping("/info")
    @Operation(summary = "Get current user info")
    ResponseEntity<CurrentUserInfoResponse> getCurrentUserInfo() throws ParseException {
        return ok(userService.getCurrentUserInfo());
    }

    @GetMapping("/{roleEnum}")
    @Operation(summary = "Get all choreographer or dancer with optional filters and pagination")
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
    @Operation(summary = "API update profile for USER")
    ResponseEntity<Void> updateProfile(@RequestBody UserUpdateRequest request) {
        userService.userUpdateProfile(request);
        return ok().build();
    }
}
