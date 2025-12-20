package capstone.dhop.site.repository;

import capstone.dhop.site.model.BookingGoal;
import capstone.dhop.site.model.enums.JobProviderType;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface BookingGoalRepository extends JpaRepository<BookingGoal, Long> {

    /**
     * Lấy tất cả goals đang active, filter theo provider type.
     */
    @Query(
            "SELECT bg FROM BookingGoal bg WHERE bg.isActive = true AND bg.providerType = :providerType ORDER BY bg.name ASC")
    List<BookingGoal> findActiveByProviderType(@Param("providerType") JobProviderType providerType);

    /**
     * Lấy tất cả goals đang active (không filter provider type).
     */
    @Query("SELECT bg FROM BookingGoal bg WHERE bg.isActive = true ORDER BY bg.providerType ASC, bg.name ASC")
    List<BookingGoal> findAllActive();

    /**
     * Lấy tất cả goals theo provider type (bao gồm cả inactive).
     */
    @Query("SELECT bg FROM BookingGoal bg WHERE bg.providerType = :providerType ORDER BY bg.isActive DESC, bg.name ASC")
    List<BookingGoal> findByProviderType(@Param("providerType") JobProviderType providerType);

    /**
     * Kiểm tra xem name đã tồn tại chưa (trừ id hiện tại).
     */
    @Query("SELECT COUNT(bg) > 0 FROM BookingGoal bg WHERE bg.name = :name AND bg.id != :excludeId")
    boolean existsByNameExcludingId(@Param("name") String name, @Param("excludeId") Long excludeId);

    /**
     * Kiểm tra xem name đã tồn tại chưa.
     */
    boolean existsByName(String name);
}
