package capstone.dhop.site.model;

import jakarta.persistence.*;
import java.time.Instant;
import lombok.*;

@Builder
@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
@Entity
@Table(name = "user_subscription")
public class UserSubscription extends AbstractBaseModel {
    @Column(name = "from_date")
    private Instant fromDate;

    @Column(name = "to_date")
    private Instant toDate;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "status_id", nullable = false)
    private Status status;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "subscription_id", nullable = false)
    private Subscription subscription;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @Column(name = "is_active")
    private Boolean isActive;

    public boolean getIsActive() {
        Instant now = Instant.now();
        // Nếu fromDate hoặc toDate null → không active
        if (fromDate == null || toDate == null) {
            return false;
        }
        return !now.isBefore(fromDate) && !now.isAfter(toDate);
    }

    @PrePersist
    @PreUpdate
    public void updateActiveStatus() {
        this.isActive = getIsActive();
    }
}
