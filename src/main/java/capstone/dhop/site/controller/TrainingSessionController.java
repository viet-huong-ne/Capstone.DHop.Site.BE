package capstone.dhop.site.controller;

import capstone.dhop.site.dto.response.training.TrainingSessionResponse;
import capstone.dhop.site.service.interfaces.QrCodeService;
import capstone.dhop.site.service.interfaces.TrainingSessionService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import java.time.LocalDateTime;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
@RequestMapping("/training_session")
@Tag(
        name = "Training Session Controller",
        description =
                """
        API quản lý buổi tập (training session) trong booking CHOREOGRAPHER.

        **Các chức năng chính:**
        - Tạo QR để check-in buổi tập (cho biên đạo và học viên quét)
        - Check-in buổi tập khi biên đạo quét QR
        - Cập nhật lịch (ngày giờ) của buổi tập khi booking chưa được xác nhận
        """)
class TrainingSessionController {
    private final TrainingSessionService trainingSessionService;
    private final QrCodeService qrCodeService;

    @GetMapping("/generating-QR")
    @Operation(
            summary = "Tạo QR code để check-in buổi tập",
            description =
                    """
            **Roles:** USER (Customer / Biên đạo thuộc booking)

            Tạo QR code cho một buổi tập cụ thể. QR sẽ được biên đạo/học viên quét để xác nhận check-in.

            **Query Parameters:**
            - `trainingSessionId`: ID của buổi tập

            **Response:**
            - String đại diện QR (thường là base64 hoặc một URL) tùy theo implement trong `QrCodeService`.

            **Luồng sử dụng gợi ý:**
            1. FE gọi API này để lấy QR code cho một buổi tập.
            2. Hiển thị QR trên màn hình cho bên kia quét.
            3. Khi quét, app/mobile sẽ gọi API `POST /training_session` (check-in).
            """)
    @PreAuthorize("hasRole('USER')")
    ResponseEntity<String> generateQrCode(@RequestParam Long trainingSessionId) {
        String qrCode = qrCodeService.generateSessionQr(trainingSessionId);
        return ResponseEntity.ok(qrCode);
    }

    @PostMapping()
    @Operation(
            summary = "Check-in buổi tập khi biên đạo quét QR",
            description =
                    """
            **Roles:** USER (thường là Biên đạo hoặc Học viên tùy luồng)

            API được gọi sau khi quét QR code của buổi tập để đánh dấu check-in.

            **Query Parameters:**
            - `trainingSessionId`: ID buổi tập
            - `userId`: ID user đang check-in (biên đạo hoặc học viên)

            **Response:**
            - String message (ví dụ: \"Check-in thành công\" hoặc thông báo lỗi).

            **Lưu ý FE:**
            - BE có thể kiểm tra quyền: user có thuộc booking/buổi tập này hay không, thời gian check-in có hợp lệ hay không,...
            """)
    ResponseEntity<String> checkIn(@RequestParam Long trainingSessionId, @RequestParam Long userId) {
        return ResponseEntity.ok(trainingSessionService.checkIn(trainingSessionId, userId));
    }

    @PutMapping("/schudule")
    @Operation(
            summary = "Cập nhật ngày giờ buổi tập (khi booking chưa được xác nhận)",
            description =
                    """
            **Roles:** CHOREOGRAPHER, USER (tùy rule nghiệp vụ)

            Cập nhật lại thời gian của một buổi tập thuộc booking, thường chỉ được phép khi booking
            vẫn còn ở trạng thái PENDING/ACCEPTED (chưa ACTIVATE).

            **Query Parameters:**
            - `trainingSessionId`: ID buổi tập
            - `date`: Thời gian mới dạng `LocalDateTime` (ISO-8601, ví dụ: `2025-12-31T19:30:00`)

            **Response (`TrainingSessionResponse`):**
            - Thông tin buổi tập sau khi cập nhật (thời gian mới, trạng thái, ghi chú nếu có).
            """)
    ResponseEntity<TrainingSessionResponse> updateDateTime(
            @RequestParam Long trainingSessionId, @RequestParam LocalDateTime date) {
        return ResponseEntity.ok(trainingSessionService.updateDateTime(trainingSessionId, date));
    }
}
