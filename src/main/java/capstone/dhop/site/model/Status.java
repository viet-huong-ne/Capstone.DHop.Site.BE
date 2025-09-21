package capstone.dhop.site.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import lombok.*;

@Builder
@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
@Entity
@Table(name = "status")
public class Status extends AbstractBaseModel {
    @Column(name = "status_name", length = 100, unique = true)
    private String statusName;

    @Column(name = "description")
    private String description;
}
