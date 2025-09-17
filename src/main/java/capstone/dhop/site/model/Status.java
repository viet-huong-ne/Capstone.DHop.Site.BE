package capstone.dhop.site.model;

import jakarta.persistence.*;
import lombok.*;

@Builder
@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
@Entity
@Table(name = "status")
public class Status extends AbstractBaseModel {
    @Column(name = "description")
    private String description;

    @Column(name = "status_name", length = 100)
    private String statusName;
}