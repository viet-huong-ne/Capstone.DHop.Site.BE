package capstone.dhop.site.model;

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

    public void addPermission(String permission) {
        SubscriptionPermission subscriptionPermission = new SubscriptionPermission();
        subscriptionPermission.setPermission(permission);
        subscriptionPermission.setSubscription(this);
        this.permissions.add(subscriptionPermission);
    }

    public void addPermissions(Set<String> permissions) {
        permissions.forEach(this::addPermission);
    }

    public void removePermission(String permission) {
        this.permissions.removeIf(p -> p.getPermission().equalsIgnoreCase(permission));
    }

    public void clearPermissions() {
        this.permissions.clear();
    }


}
