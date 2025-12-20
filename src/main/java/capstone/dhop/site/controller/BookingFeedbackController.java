package capstone.dhop.site.controller;

import capstone.dhop.site.dto.request.booking.BookingFeedbackRequest;
import capstone.dhop.site.dto.request.booking.UpdateBookingFeedbackRequest;
import capstone.dhop.site.dto.response.booking.BookingFeedbackResponse;
import capstone.dhop.site.service.interfaces.BookingFeedbackService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
@RequestMapping("/bookingfeedback")
@Tag(name = "Booking Feedback Controller", description = "API quản lý đánh giá (feedback) cho booking")
class BookingFeedbackController {
    private final BookingFeedbackService bookingFeedbackService;

    @GetMapping()
    @Operation(
            summary = "Lấy danh sách đánh giá (Feedback)",
            description =
                    """
            **Roles:** PUBLIC (Ai cũng có thể xem)

            Lấy danh sách tất cả các đánh giá (feedbacks) trong hệ thống, có thể filter theo booking.

            **Query Parameters:**
            - `bookingId`: ID của booking để filter (optional)
              - Nếu có: Chỉ trả về feedbacks của booking đó
              - Nếu không: Trả về tất cả feedbacks trong hệ thống

            **Response:**
            Trả về danh sách `BookingFeedbackResponse` với:
            - `id`: ID của feedback
            - `comment`: Nhận xét/đánh giá
            - `rating`: Điểm đánh giá (1-5 sao)
            - `fromUser`: Tên người đánh giá (customer)
            - `toUser`: Tên người được đánh giá (provider)
            - `status`: Trạng thái feedback (VISIBLE, HIDDEN, REPORTED)
            - `createdAt`: Thời gian tạo

            **Lưu ý:**
            - Chỉ hiển thị feedbacks không chứa nội dung không phù hợp (đã được AI filter)
            - Feedbacks bị ẩn (HIDDEN) hoặc bị báo cáo (REPORTED) vẫn có thể hiển thị tùy vào logic

            **Mục đích:**
            - Xem đánh giá của provider (nhóm nhảy/biên đạo viên)
            - Hiển thị trên profile/public page
            - Xem feedbacks của một booking cụ thể
            """)
    public ResponseEntity<List<BookingFeedbackResponse>> getBookingFeedback(
            @RequestParam(required = false) Long bookingId) {
        List<BookingFeedbackResponse> response = bookingFeedbackService.getAllBookingFeedback(bookingId);
        return ResponseEntity.ok(response);
    }

    @PostMapping()
    @Operation(
            summary = "Tạo đánh giá (Feedback) cho booking",
            description =
                    """
            **Roles:** USER (Customer - Owner của booking)

            Customer tạo đánh giá (feedback) cho provider sau khi booking hoàn thành.

            **Request Body:**
            Gửi `BookingFeedbackRequest` với:
            - `bookingId`: ID của booking cần đánh giá (bắt buộc)
            - `rating`: Điểm đánh giá từ 1-5 sao (bắt buộc)
            - `comment`: Nhận xét/đánh giá (bắt buộc, tối đa 2000 ký tự)

            **Validation:**
            - ✅ Chỉ customer của booking mới được tạo feedback
            - ✅ Booking phải ở trạng thái `BOOKING_COMPLETE` (đã hoàn thành)
            - ✅ Rating phải từ 1 đến 5
            - ✅ Comment không được để trống và tối đa 2000 ký tự
            - ✅ Comment sẽ được kiểm tra bằng AI để phát hiện nội dung không phù hợp

            **Response:**
            Trả về `BookingFeedbackResponse` với:
            - Feedback vừa được tạo
            - `toUser` được xác định tự động từ booking (dancer hoặc choreographer)
            - `status` mặc định = `BOOKING_FEEDBACK_VISIBLE`

            **Error Responses:**
            - `400 BOOKING_CANT_NOT_FEEDBACK`: Booking chưa hoàn thành
            - `400 INAPPROPRIATE_CONTENT`: Comment chứa nội dung không phù hợp
            - `403 NO_RIGHT_COMMENT`: Không phải customer của booking
            - `404 BOOKING_NOT_FOUND`: Booking không tồn tại

            **Luồng sau khi tạo:**
            1. ✅ Feedback được tạo với status = VISIBLE
            2. ✅ Provider (toUser) có thể xem feedback trên profile
            3. ✅ Rating trung bình của provider được cập nhật
            4. ✅ Feedback hiển thị công khai trên profile của provider

            **Mục đích:** Cho phép customer đánh giá chất lượng dịch vụ của provider.
            """)
    public ResponseEntity<BookingFeedbackResponse> createBookingFeedback(
            @Valid @RequestBody BookingFeedbackRequest bookingFeedbackRequest) {
        BookingFeedbackResponse response = bookingFeedbackService.addFeedback(bookingFeedbackRequest);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @PatchMapping()
    @Operation(
            summary = "Cập nhật đánh giá (Feedback) đã tạo",
            description =
                    """
            **Roles:** USER (Customer - Owner của feedback)

            Customer cập nhật đánh giá đã tạo trước đó.

            **Request Body:**
            Gửi `UpdateBookingFeedbackRequest` với:
            - `id`: ID của feedback cần cập nhật (bắt buộc)
            - `comment`: Nhận xét mới (optional, tối đa 2000 ký tự)
            - `rating`: Điểm đánh giá mới (optional, từ 1-5)

            **Validation:**
            - ✅ Chỉ owner (người tạo feedback) mới được cập nhật
            - ✅ Comment và rating đều optional (chỉ cập nhật field được gửi)
            - ✅ Rating phải từ 1 đến 5 (nếu có)
            - ✅ Comment tối đa 2000 ký tự (nếu có)
            - ✅ Comment sẽ được kiểm tra bằng AI để phát hiện nội dung không phù hợp

            **Response:**
            Trả về `BookingFeedbackResponse` với feedback đã được cập nhật.

            **Error Responses:**
            - `400 INAPPROPRIATE_CONTENT`: Comment chứa nội dung không phù hợp
            - `403 NO_RIGHT_COMMENT`: Không phải owner của feedback
            - `404 BOOKING_NOT_FOUND`: Feedback không tồn tại

            **Mục đích:** Cho phép customer chỉnh sửa đánh giá đã tạo (ví dụ: sửa lỗi chính tả, cập nhật nhận xét).
            """)
    public ResponseEntity<BookingFeedbackResponse> updateBookingFeedback(
            @RequestBody UpdateBookingFeedbackRequest request) {
        BookingFeedbackResponse response = bookingFeedbackService.updateFeedback(request);
        return ResponseEntity.ok(response);
    }

    @DeleteMapping()
    @Operation(
            summary = "Xóa đánh giá (Feedback)",
            description =
                    """
            **Roles:** USER (Customer - Owner của feedback) hoặc ADMIN

            Xóa một đánh giá đã tạo.

            **Query Parameters:**
            - `id`: ID của feedback cần xóa (bắt buộc)

            **Quyền truy cập:**
            - ✅ Owner (người tạo feedback) có thể xóa feedback của mình
            - ✅ ADMIN có thể xóa bất kỳ feedback nào

            **Response:**
            Trả về status 204 (No Content) nếu xóa thành công.

            **Error Responses:**
            - `404 BOOKING_FEEDBACK_NOT_FOUND`: Feedback không tồn tại

            **Lưu ý:**
            - Sau khi xóa, feedback sẽ bị xóa vĩnh viễn
            - Rating trung bình của provider sẽ được cập nhật lại
            - Hành động này không thể hoàn tác

            **Mục đích:** Cho phép customer xóa đánh giá đã tạo hoặc admin quản lý feedbacks.
            """)
    public ResponseEntity<Void> deleteBookingFeedback(@RequestParam Long id) {
        bookingFeedbackService.deleteFeedback(id);
        return ResponseEntity.noContent().build();
    }
}
