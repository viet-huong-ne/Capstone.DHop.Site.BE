package capstone.dhop.site.controller;

import capstone.dhop.site.dto.request.SearchUserRequest;
import capstone.dhop.site.dto.response.UserResponse;
import capstone.dhop.site.service.interfaces.UserService;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequiredArgsConstructor
@Tag(name = "user")
@RequestMapping("/users")
public class UserController {

    private final UserService userService;

    @GetMapping
    ResponseEntity<List<UserResponse>> getAllUser() {
        return ResponseEntity.ok(userService.getAllUser());
    }

    @GetMapping("/search")
    ResponseEntity<List<UserResponse>> searchUser(@RequestBody SearchUserRequest request) {
        return ResponseEntity.ok(userService.searchUser(request));
    }
}
