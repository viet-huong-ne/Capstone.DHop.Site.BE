package capstone.dhop.site.controller;

import static org.springframework.http.ResponseEntity.ok;

import capstone.dhop.site.dto.ResponseData;
import capstone.dhop.site.dto.request.user.LongTermDeactivationRequest;
import capstone.dhop.site.dto.request.user.ReactivateAccountRequest;
import capstone.dhop.site.dto.request.user.ShortTermDeactivationRequest;
import capstone.dhop.site.service.interfaces.UserUnavailableService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/user/unavailable")
@RequiredArgsConstructor
@Tag(name = "User Unavailable Controller")
public class UserUnavailableController {

    private final UserUnavailableService unavailableService;

    @PostMapping("/long-term")
    @Operation(
            summary = "Vô hiệu hóa tài khoản dài hạn",
            description = "Vô hiệu hóa tài khoản trong thời gian dài. Không thể kích hoạt lại trong 14 ngày.")
    @PreAuthorize("hasAnyRole('ROLE_DANCER', 'ROLE_CHOREOGRAPHER')")
    public ResponseEntity<ResponseData> deactivateLongTerm(@RequestBody @Valid LongTermDeactivationRequest request) {
        return ok(ResponseData.builder()
                .code(200)
                .message("Vô hiệu hóa tài khoản dài hạn thành công")
                .result(unavailableService.deactivateLongTerm(request))
                .build());
    }

    @PostMapping("/short-term")
    @Operation(
            summary = "Vô hiệu hóa tài khoản ngắn hạn (chọn ngày cụ thể)",
            description =
                    "Vô hiệu hóa tài khoản trong các ngày cụ thể trong tương lai. Phải đảm bảo không có booking/session trùng với các ngày này.")
    @PreAuthorize("hasAnyRole('ROLE_DANCER', 'ROLE_CHOREOGRAPHER')")
    public ResponseEntity<ResponseData> deactivateShortTerm(@RequestBody @Valid ShortTermDeactivationRequest request) {
        return ok(ResponseData.builder()
                .code(200)
                .message("Vô hiệu hóa tài khoản ngắn hạn thành công")
                .result(unavailableService.deactivateShortTerm(request))
                .build());
    }

    @PostMapping("/reactivate")
    @Operation(
            summary = "Kích hoạt lại tài khoản (sau 14 ngày cho LONG_TERM)",
            description =
                    "Kích hoạt lại tài khoản sau khi đã vô hiệu hóa. Với LONG_TERM, phải đợi 14 ngày kể từ ngày vô hiệu hóa.")
    @PreAuthorize("hasAnyRole('ROLE_DANCER', 'ROLE_CHOREOGRAPHER')")
    public ResponseEntity<ResponseData> reactivateAccount(@RequestBody @Valid ReactivateAccountRequest request) {
        return ok(ResponseData.builder()
                .code(200)
                .message("Kích hoạt lại tài khoản thành công")
                .result(unavailableService.reactivateAccount(request))
                .build());
    }

    @DeleteMapping("/{periodId}")
    @Operation(
            summary = "Hủy vô hiệu hóa tài khoản",
            description = "Hủy bỏ kỳ vô hiệu hóa đã đặt. Chỉ có thể hủy các kỳ đang ACTIVE.")
    @PreAuthorize("hasAnyRole('ROLE_DANCER', 'ROLE_CHOREOGRAPHER')")
    public ResponseEntity<ResponseData> cancelUnavailable(@PathVariable Long periodId) {
        return ok(ResponseData.builder()
                .code(200)
                .message("Hủy vô hiệu hóa thành công")
                .result(unavailableService.cancelUnavailablePeriod(periodId))
                .build());
    }

    @GetMapping("/my-periods")
    @Operation(
            summary = "Lấy danh sách các kỳ vô hiệu hóa của tôi",
            description = "Trả về tất cả các kỳ vô hiệu hóa (cả ACTIVE, CANCELLED, COMPLETED) của user hiện tại.")
    @PreAuthorize("hasAnyRole('ROLE_DANCER', 'ROLE_CHOREOGRAPHER')")
    public ResponseEntity<ResponseData> getMyPeriods() {
        return ok(ResponseData.builder()
                .code(200)
                .message("Lấy danh sách kỳ vô hiệu hóa thành công")
                .result(unavailableService.getMyUnavailablePeriods())
                .build());
    }
}
