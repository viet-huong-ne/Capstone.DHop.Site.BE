package capstone.dhop.site.model;

import jakarta.persistence.*;
import lombok.*;
import org.springframework.data.mongodb.core.index.Indexed;

import java.util.HashSet;
import java.util.Set;

@Builder
@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
@Entity
@Table(name = "area",
        indexes = {
                @Index(name = "idx_city", columnList = "city"),
                @Index(name = "idx_city_district", columnList = "city,district")
        })
public class Area extends AbstractBaseModel {
    @Column(name = "city", length = 100)
    private String city;

    @Column(name = "district", length = 100)
    private String district;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "status_id", nullable = false)
    private Status status;

    @Builder.Default
    @ManyToMany(mappedBy = "areas", fetch = FetchType.LAZY)
    private Set<Dancer> dancers = new HashSet<>();

    @Builder.Default
    @ManyToMany(mappedBy = "areas", fetch = FetchType.LAZY)
    private Set<Choreography> choreographers = new HashSet<>();
}
