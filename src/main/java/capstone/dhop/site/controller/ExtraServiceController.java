package capstone.dhop.site.controller;

import capstone.dhop.site.dto.request.extra_service.CreateExtraServiceRequest;
import capstone.dhop.site.dto.request.extra_service.DeleteExtraServiceRequest;
import capstone.dhop.site.dto.request.extra_service.UpdateExtraServiceListRequest;
import capstone.dhop.site.dto.response.extra_service.ExtraServiceResponse;
import capstone.dhop.site.service.interfaces.ExtraServiceService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
@RequestMapping("/extraservice")
@Tag(name = "Extra Service Controller")
class ExtraServiceController {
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

    @DeleteMapping("/delete-multiple")
    public ResponseEntity<Void> deleteExtraServices(@RequestBody DeleteExtraServiceRequest request) {
        extraServiceService.deleteExtraServices(request);
        return ResponseEntity.noContent().build();
    }
}
