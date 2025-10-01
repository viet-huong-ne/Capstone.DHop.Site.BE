package capstone.dhop.site.model;

import jakarta.persistence.*;
import lombok.*;

@Getter
@Setter
@Entity
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Table(
        name = "status",
        uniqueConstraints = @UniqueConstraint(columnNames = {"status_type", "status_name"}),
        indexes = {
                @Index(name = "idx_status_type", columnList = "status_type")
        }
)
public class Status extends AbstractBaseModel {

    @Column(name = "status_type", length = 50, nullable = false)
    private String statusType;

    @Column(name = "status_name", length = 100, nullable = false)
    private String statusName;

    @Column(name = "description")
    private String description;

    @Builder.Default
    @Column(name = "active", nullable = false)
    private Boolean active = true;
}
