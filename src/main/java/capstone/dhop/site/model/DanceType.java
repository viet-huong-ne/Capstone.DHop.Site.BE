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
@Table(name = "dance_type")
public class DanceType extends AbstractBaseModel {
    @Column(name = "description")
    private String description;

    @Column(name = "type", length = 100)
    private String type;

}