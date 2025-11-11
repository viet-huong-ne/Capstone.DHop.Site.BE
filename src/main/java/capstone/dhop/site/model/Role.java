package capstone.dhop.site.model;

import capstone.dhop.site.model.enums.RoleEnum;
import jakarta.persistence.*;
import lombok.*;

import java.util.Collection;
import java.util.HashSet;
import java.util.Set;

import static jakarta.persistence.CascadeType.PERSIST;

@Builder
@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
@Entity
@Table(name = "role")
public class Role extends AbstractBaseModel {
    @Column(name = "name")
    @Enumerated(EnumType.STRING)
    private RoleEnum name;

    @Builder.Default
    @JoinTable(
            name = "roles_permissions",
            joinColumns = @JoinColumn(name = "role_id"),
            inverseJoinColumns = @JoinColumn(name = "permission_id"))
    @ManyToMany(fetch = FetchType.EAGER, cascade = PERSIST)
    private Set<Permission> permissions = new HashSet<>();

    public void addPermissions(Collection<Permission> perms) {
        if (perms == null || perms.isEmpty()) return;
        if (this.permissions == null) this.permissions = new HashSet<>();
        this.permissions.addAll(perms);
    }
}
