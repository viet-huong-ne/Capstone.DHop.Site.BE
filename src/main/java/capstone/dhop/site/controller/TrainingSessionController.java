package capstone.dhop.site.controller;

import capstone.dhop.site.dto.request.training.TrainingSessionUpdateStatusRequest;
import capstone.dhop.site.dto.response.training.TrainingSessionUpdateStatusResponse;
import capstone.dhop.site.service.interfaces.QrCodeService;
import capstone.dhop.site.service.interfaces.TrainingSessionService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/training_session")
@Tag(name = "Training Session Controller")
class TrainingSessionController {
    private final TrainingSessionService trainingSessionService;
    private final QrCodeService qrCodeService;

    @GetMapping("/generating-QR")
    @Operation(summary = "tạo QR để check in buổi tập")
    @PreAuthorize("hasRole('USER')")
    ResponseEntity<String> generateQrCode(@RequestParam Long trainingSessionId) {
        String qrCode = qrCodeService.generateSessionQr(trainingSessionId);
        return ResponseEntity.ok(qrCode);
    }

    @PostMapping()
    @Operation(summary = "api gọi khi biên đạo quét ")
    ResponseEntity<String> checkIn(@RequestParam Long trainingSessionId, @RequestParam Long userId) {

        return ResponseEntity.ok(trainingSessionService.checkIn(trainingSessionId, userId));
    }

    @PostMapping("/training_status")
    @Operation(summary = "api cập nhập trạng thái cho training session")
    ResponseEntity<List<TrainingSessionUpdateStatusResponse>> updateStausforTrainingSession(
            @RequestBody List<TrainingSessionUpdateStatusRequest> request) {
        return ResponseEntity.ok(trainingSessionService.updateStatus(request));
    }
}
