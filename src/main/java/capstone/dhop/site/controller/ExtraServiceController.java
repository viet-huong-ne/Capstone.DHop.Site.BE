package capstone.dhop.site.controller;

import capstone.dhop.site.dto.request.extra.service.CreateExtraServiceRequest;
import capstone.dhop.site.dto.request.extra.service.DeleteExtraServiceRequest;
import capstone.dhop.site.dto.request.extra.service.UpdateExtraServiceListRequest;
import capstone.dhop.site.dto.response.ExtraServiceResponse;
import capstone.dhop.site.model.ExtraService;
import capstone.dhop.site.service.interfaces.ExtraServiceService;
import com.nimbusds.jose.crypto.MACVerifier;
import com.nimbusds.jwt.JWTClaimsSet;
import com.nimbusds.jwt.SignedJWT;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

import java.nio.charset.StandardCharsets;
import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/extraservice")
@Tag(name = "Extra Service Controller")
public class ExtraServiceController {
    private final ExtraServiceService extraServiceService;

    @GetMapping()
    public ResponseEntity<List<ExtraServiceResponse>> getExtraService(@RequestParam(required = false) Long userId) {
        return ResponseEntity.ok(extraServiceService.getExtraServiceOfDancerOrChoreographer(userId));
    }

    @PostMapping("/create-multiple")
    @Operation(summary = "tạo một lúc nhiều extra service")
    public ResponseEntity<List<ExtraServiceResponse>> createExtraServices(
            @RequestBody CreateExtraServiceRequest request) {
        List<ExtraServiceResponse> responses = extraServiceService.createExtraServices(request);
        return ResponseEntity.ok(responses);
    }

    @PutMapping("/update-multiple")
    public ResponseEntity<List<ExtraServiceResponse>> updateExtraServices(
            @RequestBody UpdateExtraServiceListRequest request) {
        List<ExtraServiceResponse> responses = extraServiceService.updateExtraServices(request);
        return ResponseEntity.ok(responses);
    }

    // 👇 Method riêng để dùng cho nhiều API trong controller này
    private Long getCurrentUserId() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();

        if (authentication != null && authentication.getPrincipal() instanceof Jwt jwt) {
            // nếu token có chứa claim "userId"
            Object userIdClaim = jwt.getClaim("userId");
            if (userIdClaim != null) {
                return Long.valueOf(userIdClaim.toString());
            }

            // fallback nếu chỉ có "sub"
            String sub = jwt.getSubject();
            if (sub != null) {
                return Long.valueOf(sub);
            }
        }
        return null;
    }

    @DeleteMapping("/delete-multiple")
    public ResponseEntity<Void> deleteExtraServices(@RequestBody DeleteExtraServiceRequest request) {
        extraServiceService.deleteExtraServices(request);
        return ResponseEntity.noContent().build();
    }

}
