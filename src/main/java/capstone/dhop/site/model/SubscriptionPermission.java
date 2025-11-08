package capstone.dhop.site.model;

import capstone.dhop.site.model.enums.SubscriptionPermissionEnum;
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
    @Enumerated(EnumType.STRING)
    @Column(name = "permission_name", nullable = false)
    private SubscriptionPermissionEnum permission;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "subscription_id", nullable = false)
    private Subscription subscription;
}
