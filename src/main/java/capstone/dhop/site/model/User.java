package capstone.dhop.site.model;

import capstone.dhop.site.constant.StatusConstant;
import capstone.dhop.site.dto.request.user.UserUpdateRequest;
import capstone.dhop.site.model.enums.RoleEnum;
import capstone.dhop.site.model.enums.StatusEnum;
import jakarta.persistence.*;
import java.math.BigDecimal;
import java.util.HashSet;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;
import lombok.*;

@Builder
@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
@Entity
@Table(
        name = "users",
        indexes = {
            @Index(name = "idx_user_uuid", columnList = "user_uuid"),
            @Index(name = "idx_user_email", columnList = "email"),
            @Index(name = "idx_user_status", columnList = "status_id"),
            @Index(name = "idx_user_area", columnList = "area_id")
        })
public class User extends AbstractBaseModel {

    @Column(name = "user_uuid", nullable = false, unique = true, updatable = false, length = 36)
    private String userUUID;

    @Column(name = "age")
    private Integer age;

    @Column(name = "avatar", columnDefinition = "TEXT")
    private String avatar;

    @Column(name = "email", unique = true)
    private String email;

    @Column(name = "name")
    private String name;

    @Column(name = "password")
    private String password;

    @Column(name = "phone")
    private String phone;

    @Column(name = "active")
    private boolean active;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "area_id")
    private Area area;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "status_id", nullable = false)
    private Status status;

    @OneToOne(mappedBy = "user", cascade = CascadeType.ALL, optional = false)
    private Wallet wallet;

    @Builder.Default
    @ManyToMany(fetch = FetchType.LAZY)
    @JoinTable(
            name = "users_roles",
            joinColumns = @JoinColumn(name = "user_id"),
            inverseJoinColumns = @JoinColumn(name = "role_id"))
    private Set<Role> roles = new HashSet<>();

    @Builder.Default
    @OneToMany(mappedBy = "user", cascade = CascadeType.ALL, orphanRemoval = true)
    private Set<UserSubscription> userSubscriptions = new HashSet<>();

    @OneToOne(mappedBy = "user", cascade = CascadeType.ALL)
    private Dancer dancer;

    @OneToOne(mappedBy = "user", cascade = CascadeType.ALL)
    private Choreography choreography;

    @PrePersist
    public void prePersist() {
        if (userUUID == null) {
            userUUID = UUID.randomUUID().toString();
        }
        if (wallet == null) {
            wallet = Wallet.builder()
                    .user(this)
                    .balance(BigDecimal.ZERO)
                    .transactions(new HashSet<>())
                    .build();
        }
    }

    public boolean hasRole(RoleEnum role) {
        if (this.roles == null) {
            return false;
        }
        return this.roles.stream().anyMatch(r -> r.getName() == role);
    }

    public void update(UserUpdateRequest request) {
        this.avatar = request.getAvatar();
        this.name = request.getName();
        this.phone = request.getPhone();
    }

    public void setDancer(Dancer dancer) {
        this.dancer = dancer;
        if (dancer != null && dancer.getUser() != this) {
            dancer.setUser(this);
        }
    }

    private static final Set<String> PUSH_DURATION_KEYS =
            Set.of(StatusConstant.Subscription.BASE_PUSH_DURATION, StatusConstant.Subscription.VIP_PUSH_DURATION);

    public Set<String> getCurrentUserSubscriptionsPermissions() {
        if (userSubscriptions == null || userSubscriptions.isEmpty()) {
            return Set.of();
        }

        return userSubscriptions.stream()
                // chỉ lấy user_subscription đang active
                .filter(userSubscription -> userSubscription.getStatus() != null
                        && StatusEnum.USER_SUBSCRIPTION_ACTIVE
                                .getName()
                                .equals(userSubscription.getStatus().getStatusName()))
                // lấy subscription
                .map(UserSubscription::getSubscription)
                // lọc subscription có ít nhất 1 permission thuộc nhóm boost
                .filter(subscription -> subscription.getPermissions().stream()
                        .anyMatch(permissionKey -> PUSH_DURATION_KEYS.contains(permissionKey.getPermission())))
                // trả ra danh sách permission
                .flatMap(sub -> sub.getPermissions().stream())
                .map(SubscriptionPermission::getPermission)
                .collect(Collectors.toSet());
    }
}
