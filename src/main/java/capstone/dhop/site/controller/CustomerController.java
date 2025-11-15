package capstone.dhop.site.controller;

import capstone.dhop.site.dto.ResponseData;
import capstone.dhop.site.dto.request.customer.CustomerConfirmBookingRequest;
import capstone.dhop.site.dto.response.customer.CustomerConfirmBookingResponse;
import capstone.dhop.site.dto.response.customer.CustomerQrCodeResponse;
import capstone.dhop.site.service.interfaces.BookingService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
@RequestMapping("/customers")
@Tag(name = "Customer Controller")
class CustomerController {

    private final BookingService bookingService;

    @GetMapping("/bookings/{bookingId}/qr-code")
    @Operation(summary = "Tạo QR code cho quy trình xác nhận hoàn thành công việc")
    ResponseEntity<ResponseData> generateQrCodeForWorkCompletion(@PathVariable Long bookingId) {
        CustomerQrCodeResponse response = bookingService.generateQrCodeForWorkCompletion(bookingId);
        return ResponseEntity.ok(
                ResponseData.builder()
                        .code(null)
                        .message("Thành công")
                        .result(response)
                        .build());
    }

    @PostMapping("/bookings/confirm-completion")
    @Operation(summary = "Khách hàng xác nhận hoàn thành booking (với rating và comment)")
    ResponseEntity<ResponseData> confirmBookingCompletion(@RequestBody CustomerConfirmBookingRequest request) {
        CustomerConfirmBookingResponse response = bookingService.confirmBookingCompletion(request);
        return ResponseEntity.ok(
                ResponseData.builder()
                        .code(null)
                        .message("Thành công")
                        .result(response)
                        .build());
    }
}

