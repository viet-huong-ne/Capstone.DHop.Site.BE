package capstone.dhop.site.service.interfaces;

import capstone.dhop.site.dto.request.user.LongTermDeactivationRequest;
import capstone.dhop.site.dto.request.user.ReactivateAccountRequest;
import capstone.dhop.site.dto.request.user.ShortTermDeactivationRequest;
import capstone.dhop.site.dto.response.user.UnavailablePeriodResponse;
import java.time.LocalDate;
import java.util.List;

public interface UserUnavailableService {
    // Vô hiệu hóa dài hạn
    UnavailablePeriodResponse deactivateLongTerm(LongTermDeactivationRequest request);

    // Vô hiệu hóa ngắn hạn
    UnavailablePeriodResponse deactivateShortTerm(ShortTermDeactivationRequest request);

    // Kích hoạt lại tài khoản
    UnavailablePeriodResponse reactivateAccount(ReactivateAccountRequest request);

    // Hủy vô hiệu hóa
    UnavailablePeriodResponse cancelUnavailablePeriod(Long periodId);

    // Lấy danh sách periods của user hiện tại
    List<UnavailablePeriodResponse> getMyUnavailablePeriods();

    // Lấy chi tiết 1 period cụ thể
    UnavailablePeriodResponse getPeriodById(Long periodId);

    // Kiểm tra user có unavailable trong ngày cụ thể không
    boolean isUserUnavailable(Long userId, LocalDate date);

    // Kiểm tra user có unavailable trong khoảng thời gian không
    boolean isUserUnavailable(Long userId, LocalDate startDate, LocalDate endDate);

    // Validate không có booking/session trùng với ngày unavailable (cho SHORT_TERM)
    void validateNoConflictingBookings(Long userId, List<LocalDate> dates);
}
