package capstone.dhop.site.model;

import capstone.dhop.site.model.enums.RoleEnum;
import jakarta.persistence.*;
import lombok.*;

import java.util.Set;

@Builder
@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
@ToString
@Entity
@Table(name = "role")
public class Role extends AbstractBaseModel {
    @Column(name = "name")
    @Enumerated(EnumType.STRING)
    private RoleEnum name;

    @JoinTable(
            name = "roles_permissions",
            joinColumns = @JoinColumn(name = "role_id"),
            inverseJoinColumns = @JoinColumn(name = "permission_id"))
    @ManyToMany(fetch = FetchType.LAZY)
    private Set<Permission> permissions;
}
