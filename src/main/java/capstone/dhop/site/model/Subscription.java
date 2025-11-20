package capstone.dhop.site.model;

import capstone.dhop.site.dto.request.subscription.SubscriptionPermissionRequest;
import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.util.HashSet;
import java.util.Set;

@Getter
@Setter
@Entity
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Table(name = "subscription")
public class Subscription extends AbstractBaseModel {
    @Column(name = "content")
    private String content;

    @Column(name = "duration")
    private Integer duration;

    @Column(name = "name", length = 100)
    private String name;

    @Column(name = "price", precision = 10, scale = 2)
    private BigDecimal price;

    @ManyToOne(fetch = FetchType.EAGER, optional = false)
    @JoinColumn(name = "status_id", nullable = false)
    private Status status;

    @Builder.Default
    @OneToMany(mappedBy = "subscription", cascade = CascadeType.ALL, orphanRemoval = true)
    private Set<SubscriptionPermission> permissions = new HashSet<>();
    
    public void addPermission(String permissionKey, Integer value) {
        boolean exists = this.permissions.stream()
                .anyMatch(p -> p.getPermission().equalsIgnoreCase(permissionKey));

        if (!exists) {
            SubscriptionPermission subscriptionPermission = new SubscriptionPermission();
            subscriptionPermission.setPermission(permissionKey);
            subscriptionPermission.setValue(value);
            subscriptionPermission.setSubscription(this);
            this.permissions.add(subscriptionPermission);
        } else {
            this.permissions.stream()
                    .filter(p -> p.getPermission().equalsIgnoreCase(permissionKey))
                    .findFirst()
                    .ifPresent(p -> p.setValue(value));
        }
    }

    public void addPermissions(Set<SubscriptionPermissionRequest> permissionRequests) {
        if (permissionRequests == null) return;
        permissionRequests.forEach(p -> this.addPermission(p.getPermission(), p.getValue()));
    }

    public void removePermission(String permission) {
        this.permissions.removeIf(p -> p.getPermission().equalsIgnoreCase(permission));
    }

    public void clearPermissions() {
        this.permissions.clear();
    }
}
