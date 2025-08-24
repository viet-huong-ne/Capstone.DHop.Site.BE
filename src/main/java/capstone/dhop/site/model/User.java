package capstone.dhop.site.model;

import java.util.Set;

import jakarta.persistence.*;
import lombok.*;

@Getter
@Setter
@Entity
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Table(name = "users")
public class User extends AbstractBaseModel {

    private String email;

    private String password;

    @ManyToMany
    private Set<Role> roles;
}
