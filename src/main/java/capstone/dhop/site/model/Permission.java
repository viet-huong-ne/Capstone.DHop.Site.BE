package capstone.dhop.site.model;

import capstone.dhop.site.model.enums.PermissionEnum;
import jakarta.persistence.*;
import lombok.*;

@Builder
@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
@Entity
@Table(name = "permission")
public class Permission extends AbstractBaseModel {
    @Column(name = "name")
    @Enumerated(EnumType.STRING)
    private PermissionEnum name;
}
