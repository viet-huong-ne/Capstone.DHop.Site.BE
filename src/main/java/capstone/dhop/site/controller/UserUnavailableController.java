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
import org.springframework.web.bind.annotation.*;

/**
 * Controller quản lý User Unavailable Period (Kỳ vô hiệu hóa tài khoản).
 *
 * <h3>Mục đích:</h3>
 * <p>
 * Cung cấp các API để Provider quản lý các kỳ vô hiệu hóa tài khoản:
 * </p>
 * <ul>
 *   <li><b>Long-term:</b> Vô hiệu hóa tài khoản trong thời gian dài (tối thiểu 14 ngày)</li>
 *   <li><b>Short-term:</b> Vô hiệu hóa tài khoản trong các ngày cụ thể (ví dụ: nghỉ lễ)</li>
 *   <li><b>Reactivate:</b> Kích hoạt lại tài khoản sau khi vô hiệu hóa</li>
 * </ul>
 *
 * <h3>Luồng vô hiệu hóa:</h3>
 * <ol>
 *   <li>Provider chọn loại vô hiệu hóa (long-term hoặc short-term)</li>
 *   <li>Chọn thời gian vô hiệu hóa</li>
 *   <li>Hệ thống kiểm tra không có booking/session trùng lịch</li>
 *   <li>Tài khoản được vô hiệu hóa → Không nhận booking mới trong thời gian này</li>
 * </ol>
 *
 * <h3>Lưu ý:</h3>
 * <ul>
 *   <li>Long-term: Phải đợi 14 ngày mới có thể kích hoạt lại</li>
 *   <li>Short-term: Có thể hủy bất cứ lúc nào trước khi đến ngày</li>
 *   <li>Không thể vô hiệu hóa nếu có booking/session đã được confirm trong thời gian đó</li>
 * </ul>
 */
@RestController
@RequestMapping("/user/unavailable")
@RequiredArgsConstructor
@Tag(name = "User Unavailable Controller", description = "API quản lý kỳ vô hiệu hóa tài khoản của Provider")
public class UserUnavailableController {

    private final UserUnavailableService unavailableService;

    @PostMapping("/long-term")
    @Operation(
            summary = "Vô hiệu hóa tài khoản dài hạn",
            description =
                    """
            **Roles:** DANCER, CHOREOGRAPHER (Provider đã đăng nhập)

            Provider vô hiệu hóa tài khoản trong thời gian dài (tối thiểu 14 ngày). Sau khi vô hiệu hóa, phải đợi 14 ngày mới có thể kích hoạt lại.

            **Request Body:**
            Gửi `LongTermDeactivationRequest` với:
            - `startDate`: Ngày bắt đầu vô hiệu hóa (yyyy-MM-dd, bắt buộc)
            - `reason`: Lý do vô hiệu hóa (optional)

            **Validation:**
            - startDate phải >= hôm nay (không được trong quá khứ)
            - ✅ **KHÔNG được có bookings/sessions đang active trong 6 tháng tới**
            - ✅ **KHÔNG được có job applications (APPLIED) chưa được xét duyệt**
            - Không được có LONG_TERM period ACTIVE khác
            - Thời gian vô hiệu hóa phải tối thiểu 14 ngày để kích hoạt lại

            **Response:**
            Trả về `ResponseData` với:
            - `code`: 200 (OK)
            - `message`: "Vô hiệu hóa tài khoản dài hạn thành công"
            - `result`: Thông tin unavailable period vừa tạo

            **Hành động:**
            - Tài khoản được vô hiệu hóa từ startDate
            - Không thể nhận booking mới trong thời gian này
            - Các booking đã có không bị ảnh hưởng
            - Phải đợi 14 ngày kể từ startDate mới có thể kích hoạt lại

            **Mục đích:**
            - Provider nghỉ dài hạn (du lịch, nghỉ phép, etc.)
            - Tạm thời ngừng nhận booking mới
            - Bảo vệ Provider khỏi booking không mong muốn

            **Lưu ý:**
            - Không thể hủy ngay sau khi tạo (phải đợi 14 ngày)
            - Nên cân nhắc kỹ trước khi vô hiệu hóa dài hạn
            - Có thể ảnh hưởng đến rating và uy tín của Provider

            **Error Responses:**
            - `400 UNAVAILABLE_HAS_CONFLICTS`: Có booking/session/application trùng lịch trong khoảng thời gian này
            - `400 UNAVAILABLE_START_DATE_IN_PAST`: Ngày bắt đầu không được trong quá khứ
            - `400 UNAVAILABLE_LONG_TERM_ALREADY_EXISTS`: Đã có kỳ vô hiệu hóa dài hạn đang hoạt động

            **⚠️ Lưu ý quan trọng:**
            - Hệ thống kiểm tra conflict trong **6 THÁNG TỚI** (không chỉ 14 ngày)
            - Bao gồm cả **job applications chưa được accept** (tránh conflict sau khi customer chọn)
            - Validation check **performanceDate** của booking (chính xác hơn bookingDate)
            """)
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
                    """
            **Roles:** DANCER, CHOREOGRAPHER (Provider đã đăng nhập)

            Provider vô hiệu hóa tài khoản trong các ngày cụ thể trong tương lai (ví dụ: nghỉ lễ, nghỉ cuối tuần).

            **Request Body:**
            Gửi `ShortTermDeactivationRequest` với:
            - `unavailableDates`: Danh sách các ngày muốn vô hiệu hóa (yyyy-MM-dd, bắt buộc)
            - `reason`: Lý do vô hiệu hóa (optional)

            **Validation:**
            - ✅ Tất cả các ngày phải >= hôm nay (CHO PHÉP today - provider có thể ốm đột ngột)
            - ✅ **KHÔNG được có bookings đang active** (performanceDate trùng với ngày chọn)
            - ✅ **KHÔNG được có training sessions đang active** (scheduledTime trùng với ngày chọn)
            - ✅ **KHÔNG được có job applications (APPLIED)** chưa được xét duyệt
            - Không được overlap với period ACTIVE khác
            - Có thể chọn nhiều ngày không liên tiếp

            **Response:**
            Trả về `ResponseData` với:
            - `code`: 200 (OK)
            - `message`: "Vô hiệu hóa tài khoản ngắn hạn thành công"
            - `result`: Thông tin unavailable period vừa tạo

            **Hành động:**
            - Tài khoản được vô hiệu hóa trong các ngày đã chọn
            - Không thể nhận booking mới trong các ngày này
            - Có thể hủy bất cứ lúc nào trước khi đến ngày

            **Mục đích:**
            - Provider nghỉ trong các ngày cụ thể (lễ, cuối tuần, etc.)
            - Tránh nhận booking trong thời gian không thể làm việc
            - Linh hoạt hơn long-term (có thể hủy)

            **Lưu ý:**
            - ✅ **CHO PHÉP chọn hôm nay** (provider ốm đột ngột, cần nghỉ gấp)
            - Có thể hủy bất cứ lúc nào trước khi đến ngày vô hiệu hóa
            - Có thể tạo nhiều short-term periods khác nhau
            - Không có thời gian chờ tối thiểu như long-term

            **⚠️ Validation mạnh hơn:**
            - Check cả **job applications (APPLIED)** chưa được accept
            - Check **performanceDate** của booking (không chỉ bookingDate)
            - Check **tất cả booking status active** (PENDING, ACTIVATE, etc.)

            **Ví dụ:**
            - Vô hiệu hóa các ngày lễ: ["2024-12-25", "2024-12-26"]
            - Vô hiệu hóa cuối tuần: ["2024-12-28", "2024-12-29"]

            **Error Responses:**
            - `400 UNAVAILABLE_HAS_CONFLICTS`: Có booking/session/application trùng lịch
            - `400 UNAVAILABLE_DATE_IN_PAST`: Các ngày vô hiệu hóa không được trong quá khứ
            - `400 OVERLAPPING_UNAVAILABLE_PERIOD`: Kỳ vô hiệu hóa bị trùng lặp với period khác
            """)
    public ResponseEntity<ResponseData> deactivateShortTerm(@RequestBody @Valid ShortTermDeactivationRequest request) {
        return ok(ResponseData.builder()
                .code(200)
                .message("Vô hiệu hóa tài khoản ngắn hạn thành công")
                .result(unavailableService.deactivateShortTerm(request))
                .build());
    }

    @PostMapping("/reactivate")
    @Operation(
            summary = "Kích hoạt lại tài khoản",
            description =
                    """
            **Roles:** DANCER, CHOREOGRAPHER (Provider đã đăng nhập)

            Provider kích hoạt lại tài khoản sau khi đã vô hiệu hóa.

            **Request Body:**
            Gửi `ReactivateAccountRequest` với:
            - `periodId`: ID của unavailable period muốn kích hoạt lại (bắt buộc)

            **Validation:**
            - **Long-term:** Phải đợi 14 ngày kể từ startDate mới có thể kích hoạt lại
            - **Short-term:** Có thể kích hoạt lại bất cứ lúc nào (hủy unavailable period)
            - Period phải đang ở trạng thái ACTIVE

            **Response:**
            Trả về `ResponseData` với:
            - `code`: 200 (OK)
            - `message`: "Kích hoạt lại tài khoản thành công"
            - `result`: Thông tin period đã được cập nhật

            **Hành động:**
            - Unavailable period được chuyển sang status COMPLETED hoặc CANCELLED
            - Tài khoản có thể nhận booking mới ngay lập tức
            - Provider có thể sử dụng hệ thống bình thường

            **Lưu ý:**
            - Long-term: Phải đợi đủ 14 ngày, không thể kích hoạt sớm
            - Short-term: Có thể hủy bất cứ lúc nào
            - Sau khi kích hoạt lại, Provider có thể nhận booking ngay

            **Error Responses:**
            - `400 UNAVAILABLE_REACTIVATION_TOO_EARLY`: Chưa đủ 14 ngày (với long-term)
            - `400 UNAVAILABLE_PERIOD_NOT_ACTIVE`: Period không ở trạng thái ACTIVE
            - `403 UNAVAILABLE_PERIOD_ACCESS_DENIED`: Không phải chủ sở hữu của period này
            - `404 UNAVAILABLE_PERIOD_NOT_FOUND`: Không tìm thấy period với ID được cung cấp
            """)
    public ResponseEntity<ResponseData> reactivateAccount(@RequestBody @Valid ReactivateAccountRequest request) {
        return ok(ResponseData.builder()
                .code(200)
                .message("Kích hoạt lại tài khoản thành công")
                .result(unavailableService.reactivateAccount(request))
                .build());
    }

    @DeleteMapping("/{periodId}")
    @Operation(
            summary = "Hủy kỳ vô hiệu hóa tài khoản",
            description =
                    """
            **Roles:** DANCER, CHOREOGRAPHER (Owner của unavailable period)

            Provider hủy bỏ một kỳ vô hiệu hóa đã đặt trước đó.

            **Path Parameters:**
            - `periodId`: ID của unavailable period muốn hủy (bắt buộc)

            **Validation:**
            - Chỉ có thể hủy các period đang ở trạng thái ACTIVE
            - Chỉ owner của period mới có quyền hủy
            - Áp dụng cho cả LONG_TERM và SHORT_TERM

            **Response:**
            Trả về `ResponseData` với:
            - `code`: 200 (OK)
            - `message`: "Hủy vô hiệu hóa thành công"
            - `result`: Thông tin period đã được hủy

            **Hành động:**
            - Period được chuyển sang status CANCELLED
            - ✅ **AUTO REACTIVATE:** Nếu không còn period ACTIVE nào khác → `user.active = true` (tự động kích hoạt lại)
            - ⏳ **KEEP INACTIVE:** Nếu vẫn còn period ACTIVE khác → `user.active = false` (giữ nguyên trạng thái)
            - Các ngày đã đặt vô hiệu hóa không còn hiệu lực

            **Mục đích:**
            - Hủy kế hoạch vô hiệu hóa khi thay đổi ý định
            - Linh hoạt quản lý lịch trình
            - Tránh mất cơ hội nhận booking

            **Lưu ý quan trọng:**
            - ✅ Có thể hủy bất cứ lúc nào (không giới hạn 14 ngày như trước)
            - ✅ Logic tự động kiểm tra và kích hoạt lại user nếu cần
            - ✅ An toàn khi có nhiều period đồng thời
            - Sau khi hủy, có thể tạo period mới nếu cần

            **Error Responses:**
            - `404 UNAVAILABLE_PERIOD_NOT_FOUND`: Không tìm thấy period với ID này
            - `400 UNAVAILABLE_PERIOD_NOT_ACTIVE`: Period không ở trạng thái ACTIVE (có thể đã CANCELLED hoặc COMPLETED)
            - `403 UNAVAILABLE_PERIOD_ACCESS_DENIED`: Không phải chủ sở hữu của period này
            """)
    public ResponseEntity<ResponseData> cancelUnavailable(@PathVariable Long periodId) {
        return ok(ResponseData.builder()
                .code(200)
                .message("Hủy vô hiệu hóa thành công")
                .result(unavailableService.cancelUnavailablePeriod(periodId))
                .build());
    }

    @GetMapping("/my-periods")
    @Operation(
            summary = "Lấy danh sách các kỳ vô hiệu hóa của Provider",
            description =
                    """
            **Roles:** DANCER, CHOREOGRAPHER (Provider đã đăng nhập)

            Provider xem danh sách tất cả các kỳ vô hiệu hóa của mình (bao gồm cả ACTIVE, CANCELLED, COMPLETED).

            **Response:**
            Trả về `ResponseData` với danh sách unavailable periods, mỗi item chứa:
            - `id`: ID của period
            - `type`: Loại period (LONG_TERM hoặc SHORT_TERM)
            - `startDate`: Ngày bắt đầu
            - `endDate`: Ngày kết thúc (nếu có)
            - `unavailableDates`: Danh sách ngày vô hiệu hóa (cho short-term)
            - `status`: Trạng thái (ACTIVE, CANCELLED, COMPLETED)
            - `reason`: Lý do vô hiệu hóa
            - `createdAt`, `updatedAt`: Thời gian tạo và cập nhật

            **Mục đích:**
            - Provider xem lịch sử và kế hoạch vô hiệu hóa
            - Quản lý các kỳ đang active
            - Theo dõi các kỳ đã hoàn thành hoặc đã hủy

            **Lưu ý:**
            - Danh sách được sắp xếp theo thời gian tạo (mới nhất trước)
            - Bao gồm tất cả các trạng thái để có cái nhìn toàn diện
            - Có thể filter theo status nếu cần (có thể thêm query parameter trong tương lai)
            """)
    public ResponseEntity<ResponseData> getMyPeriods() {
        return ok(ResponseData.builder()
                .code(200)
                .message("Lấy danh sách kỳ vô hiệu hóa thành công")
                .result(unavailableService.getMyUnavailablePeriods())
                .build());
    }

    @GetMapping("/{periodId}")
    @Operation(
            summary = "Lấy chi tiết một kỳ vô hiệu hóa cụ thể",
            description =
                    """
            **Roles:** PUBLIC (Tất cả users - không cần đăng nhập)

            Lấy thông tin chi tiết của một unavailable period cụ thể theo ID.

            **Path Parameters:**
            - `periodId`: ID của unavailable period cần xem (bắt buộc)

            **Response:**
            Trả về `ResponseData` với thông tin chi tiết period:
            - `id`: ID của period
            - `type`: Loại period (LONG_TERM hoặc SHORT_TERM)
            - `startDate`: Ngày bắt đầu vô hiệu hóa
            - `endDate`: Ngày kết thúc (null nếu là LONG_TERM)
            - `status`: Trạng thái hiện tại (ACTIVE, CANCELLED, COMPLETED)
            - `reason`: Lý do vô hiệu hóa
            - `reactivationAvailableDate`: Ngày có thể kích hoạt lại (cho LONG_TERM)
            - `canReactivate`: Có thể kích hoạt lại không (boolean)
            - `message`: Message hướng dẫn cho user
            - `createdAt`: Thời gian tạo
            - `updatedAt`: Thời gian cập nhật cuối

            **Use cases:**
            - Provider xem chi tiết period của mình
            - Customer xem lý do provider unavailable
            - Frontend hiển thị detail modal/page
            - Integration với calendar component

            **Example Response:**
            ```json
            {
              "code": 200,
              "message": "Lấy thông tin period thành công",
              "result": {
                "id": 123,
                "type": "LONG_TERM",
                "startDate": "2024-12-25",
                "endDate": null,
                "status": "ACTIVE",
                "reason": "Nghỉ lễ Giáng sinh",
                "reactivationAvailableDate": "2025-01-08",
                "canReactivate": false,
                "message": "Có thể kích hoạt lại sau ngày 2025-01-08",
                "createdAt": "2024-12-20T10:30:00",
                "updatedAt": "2024-12-20T10:30:00"
              }
            }
            ```

            **Error Responses:**
            - `404 UNAVAILABLE_PERIOD_NOT_FOUND`: Không tìm thấy period với ID này

            **Lưu ý:**
            - Endpoint này PUBLIC - không cần authentication
            - Phù hợp để customer xem chi tiết unavailability của provider
            - Nếu cần restrict chỉ owner xem được, có thể thêm authorization check
            """)
    public ResponseEntity<ResponseData> getPeriodDetail(@PathVariable Long periodId) {
        return ok(ResponseData.builder()
                .code(200)
                .message("Lấy thông tin period thành công")
                .result(unavailableService.getPeriodById(periodId))
                .build());
    }

    @GetMapping("/check-availability")
    @Operation(
            summary = "Kiểm tra Provider có available trong khoảng thời gian không",
            description =
                    """
            **Roles:** PUBLIC (Tất cả users - không cần đăng nhập)

            Kiểm tra xem một Provider có available (không bị vô hiệu hóa) trong ngày hoặc khoảng thời gian cụ thể.

            **Query Parameters:**
            - `userId`: ID của Provider cần kiểm tra (bắt buộc)
            - `startDate`: Ngày bắt đầu cần check (format: yyyy-MM-dd, bắt buộc)
            - `endDate`: Ngày kết thúc cần check (format: yyyy-MM-dd, optional)

            **Logic:**
            - Nếu **có** `endDate`: Kiểm tra cả khoảng thời gian [startDate, endDate]
            - Nếu **không có** `endDate`: Chỉ kiểm tra ngày `startDate`
            - Trả về `isAvailable = false` nếu có BẤT KỲ unavailable period ACTIVE nào overlap

            **Response:**
            Trả về `ResponseData` với thông tin availability:
            - `userId`: ID của Provider được kiểm tra
            - `startDate`: Ngày bắt đầu đã check
            - `endDate`: Ngày kết thúc đã check
            - `isAvailable`: Provider có available không (true/false)

            **Use cases:**
            1. **Customer check trước khi book:**
               - Kiểm tra provider có rảnh trong ngày performance không
               - Hiển thị warning nếu unavailable

            2. **Frontend Calendar Integration:**
               - Highlight các ngày unavailable trên calendar
               - Disable date picker cho các ngày không available

            3. **Pre-booking Validation:**
               - Validate phía client trước khi submit booking form
               - Cải thiện UX bằng cách báo lỗi sớm

            **Example Requests:**

            1. **Check một ngày:**
            ```
            GET /api/user/unavailable/check-availability?userId=123&startDate=2024-12-25
            ```

            Response:
            ```json
            {
              "code": 200,
              "message": "Provider không available",
              "result": {
                "userId": 123,
                "startDate": "2024-12-25",
                "endDate": "2024-12-25",
                "isAvailable": false
              }
            }
            ```

            2. **Check khoảng thời gian:**
            ```
            GET /api/user/unavailable/check-availability?userId=123&startDate=2024-12-25&endDate=2024-12-31
            ```

            Response:
            ```json
            {
              "code": 200,
              "message": "Provider available",
              "result": {
                "userId": 123,
                "startDate": "2024-12-25",
                "endDate": "2024-12-31",
                "isAvailable": true
              }
            }
            ```

            **Frontend Integration Example:**

            ```javascript
            // Check trước khi customer chọn ngày
            async function checkProviderAvailability(providerId, date) {
              const response = await fetch(
                `/api/user/unavailable/check-availability?userId=${providerId}&startDate=${date}`
              );
              const data = await response.json();

              if (!data.result.isAvailable) {
                showWarning('Provider không available trong ngày này');
                disableBookingButton();
              }
            }

            // Highlight calendar
            async function getUnavailableDates(providerId, month) {
              // Fetch cho từng ngày trong tháng
              const dates = getDatesInMonth(month);
              const checks = await Promise.all(
                dates.map(date =>
                  fetch(`/api/user/unavailable/check-availability?userId=${providerId}&startDate=${date}`)
                )
              );

              // Filter unavailable dates
              const unavailableDates = checks
                .filter(r => !r.result.isAvailable)
                .map(r => r.result.startDate);

              highlightCalendar(unavailableDates);
            }
            ```

            **Lưu ý quan trọng:**
            - ✅ Endpoint PUBLIC - không cần authentication
            - ✅ Performance: Query database efficient với index
            - ✅ Chỉ check ACTIVE periods (không check CANCELLED hoặc COMPLETED)
            - ⚠️ Kết quả có thể thay đổi nếu provider cancel/create period mới
            - 💡 Nên cache kết quả trong vài phút để giảm load

            **Best Practices:**
            - Luôn check availability trước khi cho phép booking
            - Hiển thị message rõ ràng cho user khi unavailable
            - Integrate với calendar để UX tốt hơn
            - Consider caching để improve performance
            """)
    public ResponseEntity<ResponseData> checkAvailability(
            @RequestParam Long userId,
            @RequestParam
                    @org.springframework.format.annotation.DateTimeFormat(
                            iso = org.springframework.format.annotation.DateTimeFormat.ISO.DATE)
                    java.time.LocalDate startDate,
            @RequestParam(required = false)
                    @org.springframework.format.annotation.DateTimeFormat(
                            iso = org.springframework.format.annotation.DateTimeFormat.ISO.DATE)
                    java.time.LocalDate endDate) {

        boolean isUnavailable = endDate != null
                ? unavailableService.isUserUnavailable(userId, startDate, endDate)
                : unavailableService.isUserUnavailable(userId, startDate);

        return ok(ResponseData.builder()
                .code(200)
                .message(isUnavailable ? "Provider không available" : "Provider available")
                .result(java.util.Map.of(
                        "userId",
                        userId,
                        "startDate",
                        startDate,
                        "endDate",
                        endDate != null ? endDate : startDate,
                        "isAvailable",
                        !isUnavailable))
                .build());
    }
}
