package capstone.dhop.site.controller;

import capstone.dhop.site.dto.ResponseData;
import capstone.dhop.site.dto.request.fcm.FcmTokenRequest;
import capstone.dhop.site.service.interfaces.FcmTokenService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
@Tag(name = "FCM Token Controller")
@RequestMapping("/fcm/tokens")
class FcmTokenController {

    private final FcmTokenService fcmTokenService;

    @PostMapping("/register")
    @Operation(
            summary = "Register or update FCM token for current user",
            description = "Register a new FCM device token or update existing token for the authenticated user")
    ResponseEntity<ResponseData> registerToken(@Valid @RequestBody FcmTokenRequest request) {
        fcmTokenService.registerToken(request);
        return ResponseEntity.ok(ResponseData.builder()
                .code(null)
                .message("FCM token registered successfully")
                .build());
    }

    @DeleteMapping("/{token}")
    @Operation(
            summary = "Remove FCM token for current user",
            description = "Remove a specific FCM device token for the authenticated user")
    ResponseEntity<ResponseData> removeToken(@PathVariable String token) {
        fcmTokenService.removeToken(token);
        return ResponseEntity.ok(ResponseData.builder()
                .code(null)
                .message("FCM token removed successfully")
                .build());
    }
}
