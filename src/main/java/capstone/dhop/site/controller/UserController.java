package capstone.dhop.site.controller;

import capstone.dhop.site.dto.request.chat.SearchUserRequest;
import capstone.dhop.site.dto.response.statistics.UserStatisticResponse;
import capstone.dhop.site.dto.response.user.UserResponse;
import capstone.dhop.site.model.enums.RoleEnum;
import capstone.dhop.site.service.interfaces.UserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
@Tag(name = "User Controller")
@RequestMapping("/users")
public class UserController {

    private final UserService userService;

    @GetMapping
    @Operation(summary = "Get all users")
    ResponseEntity<List<UserResponse>> getAllUser() {
        return ResponseEntity.ok(userService.getAllUser());
    }

    @PostMapping("/search")
    @Operation(summary = "Search user by name")
    ResponseEntity<List<UserResponse>> searchUser(@RequestBody SearchUserRequest request) {
        return ResponseEntity.ok(userService.searchUser(request));
    }

    @GetMapping("/info")
    @Operation(summary = "Get current user info")
    ResponseEntity<UserResponse> getCurrentUserInfo() {
        return ResponseEntity.ok(userService.getCurrentUserInfo());
    }

    @GetMapping("/{roleEnum}")
    @Operation(summary = "Get all choreographer or dancer, only work for DANCER AND CHOREOGRAPHER")
    ResponseEntity<List<UserResponse>> getAllChoreographerOrDancer(@PathVariable RoleEnum roleEnum) {
        return ResponseEntity.ok(userService.getAllChoreographerOrDancer(roleEnum));
    }

    @GetMapping("/statistics")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "get thống kê cho hệ thống")
    ResponseEntity<UserStatisticResponse> getStatistics() {
       return ResponseEntity.ok(userService.getStatistics());
    }
}
