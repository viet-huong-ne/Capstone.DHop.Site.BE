package capstone.dhop.site.model;

import jakarta.persistence.*;
import lombok.*;

@Getter
@Setter
@Entity
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Table(name = "subscription_permission")
public class SubscriptionPermission extends AbstractBaseModel {
    @Column(name = "permission_name", nullable = false)
    private String permission;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "subscription_id", nullable = false)
    private Subscription subscription;
}
