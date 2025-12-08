package capstone.dhop.site.model;

import jakarta.persistence.*;
import java.util.HashSet;
import java.util.Set;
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

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "status_id", nullable = false)
    private Status status;

    @Builder.Default
    @ManyToMany(mappedBy = "danceTypes", fetch = FetchType.LAZY)
    private Set<Dancer> dancers = new HashSet<>();

    @Builder.Default
    @ManyToMany(mappedBy = "danceTypes", fetch = FetchType.LAZY)
    private Set<Choreography> choreographers = new HashSet<>();

    //    @Builder.Default
    //    @OneToMany(mappedBy = "danceTypes", fetch = FetchType.LAZY)
    //    private Set<Booking> bookings = new HashSet<>();
}
