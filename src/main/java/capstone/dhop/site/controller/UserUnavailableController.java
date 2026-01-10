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
            - `400 CONFLICTING_BOOKINGS`: Có booking/session/application trùng lịch
            - `400 INVALID_DATE`: startDate không hợp lệ (trong quá khứ)
            - `400 ALREADY_DEACTIVATED`: Đã có LONG_TERM period ACTIVE
            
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
            - `400 BAD_REQUEST`: Có booking/session trùng lịch hoặc ngày không hợp lệ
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
            - `400 BAD_REQUEST`: Chưa đủ 14 ngày (với long-term) hoặc period không ở trạng thái ACTIVE
            - `404 NOT_FOUND`: Không tìm thấy period với ID được cung cấp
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
            - Long-term: Không thể hủy trong 14 ngày đầu (phải dùng reactivate sau 14 ngày)
            - Short-term: Có thể hủy bất cứ lúc nào trước khi đến ngày

            **Response:**
            Trả về `ResponseData` với:
            - `code`: 200 (OK)
            - `message`: "Hủy vô hiệu hóa thành công"
            - `result`: Thông tin period đã được hủy

            **Hành động:**
            - Period được chuyển sang status CANCELLED
            - Tài khoản có thể nhận booking mới ngay lập tức
            - Các ngày đã đặt vô hiệu hóa không còn hiệu lực

            **Mục đích:**
            - Hủy kế hoạch vô hiệu hóa khi thay đổi ý định
            - Linh hoạt quản lý lịch trình
            - Tránh mất cơ hội nhận booking

            **Lưu ý:**
            - Long-term: Không thể hủy trong 14 ngày đầu, phải đợi reactivate
            - Short-term: Có thể hủy tự do trước khi đến ngày
            - Sau khi hủy, có thể tạo period mới nếu cần

            **Error Responses:**
            - `404 NOT_FOUND`: Không tìm thấy period
            - `400 BAD_REQUEST`: Không thể hủy (long-term trong 14 ngày đầu hoặc period không ở trạng thái ACTIVE)
            - `403 FORBIDDEN`: Không phải owner của period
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
}
