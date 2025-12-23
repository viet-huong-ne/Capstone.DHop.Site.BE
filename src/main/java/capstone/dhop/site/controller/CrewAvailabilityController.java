package capstone.dhop.site.controller;

import capstone.dhop.site.dto.response.crew.CrewAvailabilityResponse;
import capstone.dhop.site.service.interfaces.CrewAvailabilityService;
import capstone.dhop.site.util.DateTimeUtils;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalDateTime;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
@RequestMapping("/crew/availability")
@Tag(name = "Crew Availability Controller", description = "API kiểm tra availability của crew members")
class CrewAvailabilityController {

    private final CrewAvailabilityService crewAvailabilityService;

    @GetMapping("/check")
    @PreAuthorize("hasRole('USER') or hasRole('DANCER')")
    @Operation(
            summary = "Kiểm tra số lượng crew members available trong khoảng thời gian",
            description =
                    """
            **Roles:** USER (Customer), DANCER
            
            Kiểm tra số lượng crew members available của dancer trong khoảng thời gian cụ thể.
            
            **Query Parameters:**
            - `dancerId`: ID của dancer (bắt buộc)
            - `startTime`: Thời gian bắt đầu (format: yyyy-MM-dd'T'HH:mm:ss, bắt buộc)
            - `endTime`: Thời gian kết thúc (format: yyyy-MM-dd'T'HH:mm:ss, bắt buộc)
            
            **Điều kiện availability:**
            - Crew member phải ở trạng thái ACTIVE
            - Chưa đạt giới hạn 3 booking đang hoạt động
            - Không trùng lịch với booking khác
            
            **Response:**
            - `totalCrewMembers`: Tổng số crew members
            - `availableCrewMembers`: Số crew members available
            - `canAcceptBooking`: Có thể nhận booking không
            - `message`: Message cho user
            - `crewDetails`: Chi tiết từng crew member (ID, tên, trạng thái, lý do unavailable)
            
            **Use case:**
            - Customer check trước khi tạo booking
            - Dancer xem crew availability trước khi accept booking
            """)
    public ResponseEntity<CrewAvailabilityResponse> checkCrewAvailability(
            @RequestParam Long dancerId,
            @RequestParam @DateTimeFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss") LocalDateTime startTime,
            @RequestParam @DateTimeFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss") LocalDateTime endTime) {

        // Convert LocalDateTime sang Instant
        Instant startInstant = startTime.atZone(DateTimeUtils.VN_ZONE).toInstant();
        Instant endInstant = endTime.atZone(DateTimeUtils.VN_ZONE).toInstant();

        CrewAvailabilityResponse response =
                crewAvailabilityService.getCrewAvailability(dancerId, startInstant, endInstant);

        return ResponseEntity.ok(response);
    }

    @GetMapping("/check-by-date")
    @PreAuthorize("hasRole('USER') or hasRole('DANCER')")
    @Operation(
            summary = "Kiểm tra số lượng crew members available theo ngày",
            description =
                    """
            **Roles:** USER (Customer), DANCER
            
            Kiểm tra số lượng crew members available của dancer theo ngày (từ 00:00 đến 23:59:59).
            
            **Query Parameters:**
            - `dancerId`: ID của dancer (bắt buộc)
            - `bookingDate`: Ngày booking (format: yyyy-MM-dd, bắt buộc)
            
            **Response:** Tương tự API `/check`
            
            **Use case:**
            - Customer check nhanh availability theo ngày
            - Đơn giản hơn khi chưa biết giờ cụ thể
            """)
    public ResponseEntity<CrewAvailabilityResponse> checkCrewAvailabilityByDate(
            @RequestParam Long dancerId,
            @RequestParam @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate bookingDate) {

        CrewAvailabilityResponse response = crewAvailabilityService.getCrewAvailabilityByDate(dancerId, bookingDate);

        return ResponseEntity.ok(response);
    }
}

