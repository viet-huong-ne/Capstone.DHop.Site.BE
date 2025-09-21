package capstone.dhop.site.model;

import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

@Builder
@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
@Entity
@Table(name = "users")
public class User extends AbstractBaseModel {

    @Column(name = "user_uuid", nullable = false, unique = true, updatable = false, length = 36)
    private String userUUID;

    @Column(name = "age")
    private Integer age;

    @Lob
    @Column(name = "avatar")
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

    @ManyToMany(fetch = FetchType.EAGER)
    @JoinTable(
            name = "users_roles",
            joinColumns = @JoinColumn(name = "user_id"),
            inverseJoinColumns = @JoinColumn(name = "role_id"))
    private Set<Role> roles;

    @OneToMany(mappedBy = "user", cascade = CascadeType.ALL)
    private Set<UserSubscription> userSubscriptions;

    @PrePersist
    public void prePersist() {
        if (userUUID == null) {
            userUUID = UUID.randomUUID().toString();
        }
        if (wallet == null) {
            wallet =
                    Wallet.builder()
                            .user(this)
                            .balance(BigDecimal.ZERO)
                            .transactions(new HashSet<>())
                            .build();
    }
    }
}
