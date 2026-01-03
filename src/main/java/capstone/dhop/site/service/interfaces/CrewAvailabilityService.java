package capstone.dhop.site.service.interfaces;

import capstone.dhop.site.dto.response.crew.CrewAvailabilityResponse;
import java.time.Instant;
import java.time.LocalDate;

public interface CrewAvailabilityService {

    /**
     * Kiểm tra xem crew member có thể nhận thêm booking không
     * Mỗi crew member tối đa 3 booking đang hoạt động cùng lúc
     *
     * @param crewId ID của crew member
     * @return true nếu có thể nhận thêm booking, false nếu đã đủ 3 booking active
     */
    boolean canAcceptNewBooking(Long crewId);

    /**
     * Đếm số lượng booking đang active của crew member
     *
     * @param crewId ID của crew member
     * @return Số lượng booking đang active
     */
    long countActiveBookings(Long crewId);

    /**
     * Kiểm tra xem crew có conflict lịch với khoảng thời gian không
     *
     * @param crewId ID của crew member
     * @param startTime Thời gian bắt đầu
     * @param endTime Thời gian kết thúc
     * @return true nếu có conflict, false nếu không có
     */
    boolean hasScheduleConflict(Long crewId, Instant startTime, Instant endTime);

    /**
     * Kiểm tra xem crew có conflict lịch với khoảng thời gian không (exclude một booking cụ thể)
     * Dùng khi reassign hoặc replace crew để tránh conflict với booking hiện tại
     *
     * @param crewId ID của crew member
     * @param startTime Thời gian bắt đầu
     * @param endTime Thời gian kết thúc
     * @param excludeBookingId ID của booking cần exclude (có thể null)
     * @return true nếu có conflict, false nếu không có
     */
    boolean hasScheduleConflictExcludingBooking(Long crewId, Instant startTime, Instant endTime, Long excludeBookingId);

    /**
     * Kiểm tra số lượng crew members available của dancer trong khoảng thời gian
     * Available = crew đang ACTIVE + chưa full 3 booking + không trùng lịch
     *
     * @param dancerId ID của dancer
     * @param startTime Thời gian bắt đầu
     * @param endTime Thời gian kết thúc
     * @return Response chứa số lượng crew available và chi tiết
     */
    CrewAvailabilityResponse getCrewAvailability(Long dancerId, Instant startTime, Instant endTime);

    /**
     * Kiểm tra số lượng crew members available của dancer theo ngày
     *
     * @param dancerId ID của dancer
     * @param bookingDate Ngày booking
     * @return Response chứa số lượng crew available
     */
    CrewAvailabilityResponse getCrewAvailabilityByDate(Long dancerId, LocalDate bookingDate);

    /**
     * Đếm số lượng booking đang active cho nhiều crew members cùng lúc (batch)
     * Tránh N+1 query problem
     *
     * @param crewIds Danh sách crew IDs
     * @return Map<crewId, count> - Số booking active của mỗi crew
     */
    java.util.Map<Long, Long> countActiveBookingsBatch(java.util.List<Long> crewIds);
}
