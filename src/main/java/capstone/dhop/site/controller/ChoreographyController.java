package capstone.dhop.site.controller;

import static org.springframework.data.domain.PageRequest.of;

import capstone.dhop.site.dto.ResponseData;
import capstone.dhop.site.dto.request.choreographer.ChoreographerUpdateRequest;
import capstone.dhop.site.dto.request.user.UserUpdateProfile;
import capstone.dhop.site.dto.response.choreographer.ChoreographerDetailResponse;
import capstone.dhop.site.dto.response.choreographer.ChoreographerFeedbackPageResponse;
import capstone.dhop.site.dto.response.training.TrainingSessionResponse;
import capstone.dhop.site.service.interfaces.ChoreographyService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.constraints.NotNull;
import java.time.LocalDate;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
@RequestMapping("/choreography")
@Tag(name = "Choreography Controller")
class ChoreographyController {
    private final ChoreographyService choreographyService;

    @GetMapping("/schedule")
    @Operation(
            summary = "Lấy lịch tập của biên đạo viên trong khoảng thời gian",
            description =
                    """
            **Roles:** PUBLIC (Ai cũng có thể xem)

            Xem lịch tập (training sessions) của một biên đạo viên trong khoảng thời gian cụ thể.

            **Query Parameters:**
            - `id`: ID của biên đạo viên (bắt buộc)
            - `startTime`: Ngày bắt đầu (format: yyyy-MM-dd) (bắt buộc)
            - `endTime`: Ngày kết thúc (format: yyyy-MM-dd) (bắt buộc)

            **Response:**
            Trả về danh sách `TrainingSessionResponse` với:
            - Thông tin các buổi tập trong khoảng thời gian
            - `scheduledTime`: Thời gian bắt đầu buổi tập
            - `durationMinutes`: Thời lượng buổi tập (phút)
            - `endTime`: Thời gian kết thúc
            - `sessionNo`: Số thứ tự buổi tập
            - `statusCode`, `statusName`: Trạng thái buổi tập

            **Mục đích:**
            - Khách hàng xem lịch trình của biên đạo viên để tránh conflict khi đặt booking
            - Biên đạo viên xem lịch trình của mình
            - Hiển thị lịch trình trên profile/public page

            **Lưu ý:** Chỉ hiển thị các training sessions từ bookings đã được accept/activate.
            """)
    public ResponseEntity<List<TrainingSessionResponse>> getChoreographyBookingSchedule(
            @RequestParam @NotNull Long id,
            @RequestParam @NotNull @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate startTime,
            @RequestParam @NotNull @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate endTime) {
        List<TrainingSessionResponse> responses =
                choreographyService.getChoreographyBookingSchedule(id, startTime, endTime);
        return ResponseEntity.ok(responses);
    }

    @GetMapping("/{choreographerId}")
    @Operation(
            summary = "Lấy thông tin chi tiết biên đạo viên theo ID",
            description =
                    """
            **Roles:** PUBLIC (Ai cũng có thể xem)

            Xem thông tin chi tiết công khai của một biên đạo viên.

            **Path Parameters:**
            - `choreographerId`: ID của biên đạo viên cần xem (bắt buộc)

            **Response:**
            Trả về `ChoreographerDetailResponse` với:
            - **Thông tin cơ bản:** ID, tên, nickname, avatar, bio
            - **Dịch vụ:** Giá, số năm kinh nghiệm
            - **Thể loại:** Danh sách dance types
            - **Khu vực:** Danh sách areas phục vụ
            - **Đánh giá:** Rating trung bình, số lượng feedbacks
            - **Liên hệ:** Phone, bankAccount

            **Mục đích:**
            - Khách hàng xem thông tin biên đạo viên trước khi đặt booking
            - Hiển thị trên trang tìm kiếm/profile
            - Xem đánh giá và kinh nghiệm
            """)
    public ResponseEntity<ChoreographerDetailResponse> getChoreographerProfile(@PathVariable Long choreographerId) {
        return ResponseEntity.ok(choreographyService.getChoreography(choreographerId));
    }

    @GetMapping("/{choreographerId}/feedbacks")
    @Operation(
            summary = "Lấy danh sách đánh giá của biên đạo viên",
            description =
                    """
            **Roles:** PUBLIC (Ai cũng có thể xem)

            Xem danh sách đánh giá (feedbacks) của một biên đạo viên với pagination.

            **Path Parameters:**
            - `choreographerId`: ID của biên đạo viên (bắt buộc)

            **Query Parameters:**
            - `pageNo`: Số trang (mặc định: 1)
            - `pageSize`: Số items mỗi trang (mặc định: 10)
            - `sortBy`: Sort field và direction (optional, ví dụ: "createdAt,DESC")

            **Response:**
            Trả về `ChoreographerFeedbackPageResponse` với:
            - Danh sách feedbacks (rating, comment, customer info, createdAt)
            - Thông tin pagination (pageNo, pageSize, totalPage, totalElements)

            **Mục đích:**
            - Khách hàng xem đánh giá của biên đạo viên trước khi đặt booking
            - Hiển thị trên profile/public page
            - Xem feedbacks để đánh giá chất lượng dịch vụ
            """)
    public ResponseEntity<ChoreographerFeedbackPageResponse> getChoreographerById(
            @PathVariable Long choreographerId,
            @RequestParam(defaultValue = "1") int pageNo,
            @RequestParam(defaultValue = "10") int pageSize,
            @RequestParam(required = false) String sortBy) {
        Pageable pageable = createPageable(pageNo, pageSize, sortBy);
        ChoreographerFeedbackPageResponse response =
                choreographyService.getChoreographerById(choreographerId, pageable);
        return ResponseEntity.ok(response);
    }

    private Pageable createPageable(int pageNo, int pageSize, String sortBy) {
        int pageIndex = Math.max(0, pageNo - 1);
        Sort sort = Sort.unsorted();

        if (sortBy != null && !sortBy.isEmpty()) {
            Pattern pattern = Pattern.compile("^([a-zA-Z0-9_.]+)(,)?(ASC|DESC)?$");
            Matcher matcher = pattern.matcher(sortBy);

            if (matcher.find()) {
                String direction = matcher.group(3);
                if ("ASC".equalsIgnoreCase(direction)) {
                    sort = Sort.by(Sort.Direction.ASC, matcher.group(1));
                } else if ("DESC".equalsIgnoreCase(direction)) {
                    sort = Sort.by(Sort.Direction.DESC, matcher.group(1));
                }
            }
        }

        return of(pageIndex, pageSize, sort);
    }

    @PatchMapping("/profile")
    @Operation(
            summary = "Cập nhật profile biên đạo viên (CHOREOGRAPHER)",
            description =
                    """
            **Roles:** CHOREOGRAPHER (Biên đạo viên)

            Biên đạo viên cập nhật thông tin profile công khai (bio, performances, achievements, experiences).

            **Request Body:**
            Gửi `UserUpdateProfile` với:
            - `bio`: Tiểu sử/giới thiệu về biên đạo viên (optional)
            - `performances`: Thông tin các buổi biểu diễn (optional)
            - `achievements`: Danh sách thành tích (optional)
            - `experiences`: Danh sách kinh nghiệm (optional)

            **Response:**
            Trả về `ResponseData` với message "Thành công".

            **Mục đích:** Cập nhật thông tin profile để hiển thị cho khách hàng xem khi tìm kiếm.
            """)
    ResponseEntity<ResponseData> updateChoreographyProfile(@RequestBody UserUpdateProfile request) {
        choreographyService.choreographerUpdateProfile(request);
        return ResponseEntity.ok(
                ResponseData.builder().code(null).message("Thành công").build());
    }

    @PatchMapping("/information")
    @Operation(
            summary = "Cập nhật thông tin cá nhân biên đạo viên (CHOREOGRAPHER)",
            description =
                    """
            **Roles:** CHOREOGRAPHER (Biên đạo viên)

            Biên đạo viên cập nhật thông tin cá nhân và dịch vụ (tên, giá, kinh nghiệm, ngân hàng, etc.).

            **Request Body:**
            Gửi `ChoreographerUpdateRequest` với:
            - `name`: Tên biên đạo viên (optional)
            - `nickname`: Biệt danh (optional)
            - `avatar`: Link ảnh đại diện (optional)
            - `phone`: Số điện thoại (optional)
            - `price`: Giá dịch vụ (VND) (optional)
            - `yearExperience`: Số năm kinh nghiệm (optional)
            - `bankAccount`: Số tài khoản ngân hàng (optional)
            - `danceType`: Danh sách ID thể loại nhảy (optional)
            - `area`: Danh sách ID khu vực phục vụ (optional)

            **Response:**
            Trả về `ResponseData` với message "Thành công".

            **Mục đích:** Cập nhật thông tin dịch vụ và liên hệ để khách hàng có thể tìm và đặt booking.
            """)
    ResponseEntity<ResponseData> updateChoreographyInformation(@RequestBody ChoreographerUpdateRequest request) {
        choreographyService.choreographerUpdateInformation(request);
        return ResponseEntity.ok(
                ResponseData.builder().code(null).message("Thành công").build());
    }

    @PostMapping("/resubmit")
    @Operation(
            summary = "Gửi lại đơn đăng ký biên đạo viên (CHOREOGRAPHER)",
            description =
                    """
            **Roles:** CHOREOGRAPHER (Biên đạo viên có đơn bị từ chối hoặc không hoạt động)

            Biên đạo viên gửi lại đơn đăng ký sau khi bị từ chối để xét duyệt lại.

            **Request Body:**
            Không cần request body.

            **Validation (Mới):**
            - ✅ **CHOREOGRAPHER_DENY_APPROVAL**: Đơn đã bị từ chối → Có thể resubmit
            - ✅ **CHOREOGRAPHER_INACTIVE**: Tài khoản không hoạt động → Có thể resubmit
            - ❌ **CHOREOGRAPHER_ACTIVE**: Đang hoạt động bình thường → KHÔNG cho phép resubmit
            - ❌ **CHOREOGRAPHER_PENDING_APPROVAL**: Đang chờ duyệt → KHÔNG cho phép resubmit

            **Response:**
            Trả về `ResponseData` với:
            - `code`: 200 (OK)
            - `message`: "Nộp lại đơn thành công"
            - `result`: null

            **Luồng sau khi resubmit:**
            1. ✅ Status chuyển sang PENDING_APPROVAL
            2. ✅ Staff/Admin sẽ được thông báo để duyệt đơn
            3. ✅ Sau khi được duyệt → Status = ACTIVE
            4. ✅ Sau khi bị từ chối → Status = DENY_APPROVAL

            **Mục đích:** 
            - Cho phép biên đạo viên gửi lại đơn sau khi bị từ chối
            - Tránh việc gửi lại đơn nhầm khi đang ACTIVE

            **Error Responses:**
            - `400 CANNOT_RESUBMIT`: Chỉ có thể gửi lại đơn khi bị từ chối hoặc không hoạt động
            - `404 CHOREOGRAPHER_NOT_FOUND`: Không tìm thấy thông tin choreographer

            **⚠️ Lưu ý quan trọng:**
            - **KHÔNG** gọi API này khi đang ACTIVE (sẽ bị lỗi)
            - Chỉ dùng khi muốn xét duyệt lại sau khi bị từ chối
            """)
    ResponseEntity<ResponseData> resubmitApplication() {
        return ResponseEntity.ok(choreographyService.resubmitChoreographerApplication());
    }
}
