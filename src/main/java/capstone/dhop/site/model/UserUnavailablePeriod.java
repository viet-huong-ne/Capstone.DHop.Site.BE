package capstone.dhop.site.model;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDate;

@Entity
@Table(
        name = "user_unavailable_period",
        indexes = {
                @Index(name = "idx_user_unavailable_user_id", columnList = "user_id"),
                @Index(name = "idx_user_unavailable_dates", columnList = "start_date, end_date"),
                @Index(name = "idx_user_unavailable_status", columnList = "status")
        })
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UserUnavailablePeriod extends AbstractBaseModel {

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @Enumerated(EnumType.STRING)
    @Column(name = "type", nullable = false, length = 20)
    private UnavailableType type; // LONG_TERM hoặc SHORT_TERM

    @Column(name = "start_date", nullable = false)
    private LocalDate startDate;

    @Column(name = "end_date")
    private LocalDate endDate; // NULL cho LONG_TERM (vô hiệu hóa vô thời hạn)

    @Column(name = "reason", columnDefinition = "TEXT")
    private String reason;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 20)
    private UnavailableStatus status; // ACTIVE, CANCELLED, COMPLETED

    @Column(name = "reactivation_available_date")
    private LocalDate reactivationAvailableDate; // Ngày có thể kích hoạt lại (14 ngày sau startDate cho LONG_TERM)

    public enum UnavailableType {
        LONG_TERM,  // Vô hiệu hóa dài hạn
        SHORT_TERM  // Vô hiệu hóa ngắn hạn (ngày cụ thể)
    }

    public enum UnavailableStatus {
        ACTIVE,     // Đang active
        CANCELLED,  // Đã hủy
        COMPLETED   // Đã hoàn thành
    }
}

