package capstone.dhop.site.repository;

import capstone.dhop.site.model.Payment;

import java.math.BigDecimal;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

public interface PaymentRepository extends JpaRepository<Payment, Long> {
    Optional<Payment> findByOrderCode(String orderCode);

    @Query("SELECT SUM(p.amount) FROM Payment p")
    BigDecimal getTotalRevenue();
}
