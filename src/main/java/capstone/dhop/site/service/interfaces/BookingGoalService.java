package capstone.dhop.site.service.interfaces;

import capstone.dhop.site.dto.request.booking.BookingGoalRequest;
import capstone.dhop.site.dto.response.booking.BookingGoalResponse;
import capstone.dhop.site.model.enums.JobProviderType;
import java.util.List;

/**
 * Service interface cho BookingGoal (lookup table do nền tảng quản lý).
 * Chỉ STAFF/ADMIN mới có quyền CRUD.
 */
public interface BookingGoalService {

    /**
     * Lấy tất cả goals đang active (public API - cho booking form).
     *
     * @param providerType filter theo provider type (optional)
     * @return List<BookingGoalResponse>
     */
    List<BookingGoalResponse> getActiveGoals(JobProviderType providerType);

    /**
     * Lấy tất cả goals (chỉ STAFF/ADMIN).
     *
     * @param providerType filter theo provider type (optional)
     * @return List<BookingGoalResponse>
     */
    List<BookingGoalResponse> getAllGoals(JobProviderType providerType);

    /**
     * Lấy goal theo ID.
     *
     * @param id ID của goal
     * @return BookingGoalResponse
     */
    BookingGoalResponse getGoalById(Long id);

    /**
     * Tạo goal mới (chỉ STAFF/ADMIN).
     *
     * @param request thông tin goal
     * @return BookingGoalResponse
     */
    BookingGoalResponse createGoal(BookingGoalRequest request);

    /**
     * Cập nhật goal (chỉ STAFF/ADMIN).
     *
     * @param id ID của goal
     * @param request thông tin cần cập nhật
     * @return BookingGoalResponse
     */
    BookingGoalResponse updateGoal(Long id, BookingGoalRequest request);

    /**
     * Xóa goal (chỉ STAFF/ADMIN) - soft delete bằng cách set isActive = false.
     *
     * @param id ID của goal
     */
    void deleteGoal(Long id);

    /**
     * Toggle active status (chỉ STAFF/ADMIN).
     *
     * @param id ID của goal
     * @return BookingGoalResponse
     */
    BookingGoalResponse toggleActive(Long id);
}

