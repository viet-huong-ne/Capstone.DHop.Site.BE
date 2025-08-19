package capstone.dhop.site.model;

import jakarta.persistence.*;
import lombok.*;

import java.util.Set;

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
