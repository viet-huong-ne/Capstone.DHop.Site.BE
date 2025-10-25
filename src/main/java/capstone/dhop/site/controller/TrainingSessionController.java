package capstone.dhop.site.controller;

import capstone.dhop.site.service.interfaces.QrCodeService;
import capstone.dhop.site.service.interfaces.TrainingSessionService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
@RequestMapping("/training_session")
@Tag(name = "Training Session Controller")
public class TrainingSessionController {
    private final TrainingSessionService trainingSessionService;
    private final QrCodeService qrCodeService;

    @GetMapping("/generating-QR")
    @Operation(summary = "tạo QR để check in buổi tập")
    @PreAuthorize("hasRole('USER')")
    private ResponseEntity<String> generateQrCode(@RequestParam Long trainingSessionId) {
        String qrCode = qrCodeService.generateSessionQr(trainingSessionId);
        return ResponseEntity.ok(qrCode);
    }

    @PostMapping()
    @Operation(summary = "api gọi khi biên đạo quét ")
    private ResponseEntity<Void> checkIn(@RequestParam Long trainingSessionId, @RequestParam Long userId) {
        trainingSessionService.checkIn(trainingSessionId, userId);
        return ResponseEntity.noContent().build();
    }
}
