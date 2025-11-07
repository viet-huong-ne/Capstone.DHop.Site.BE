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
@Table(
        name = "area",
        indexes = {
            @Index(name = "idx_city", columnList = "city"),
            @Index(name = "idx_city_ward", columnList = "city,ward")
        })
public class Area extends AbstractBaseModel {
    @Column(name = "city", length = 100)
    private String city;

    @Column(name = "ward", length = 100)
    private String ward;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "status_id", nullable = false)
    private Status status;

    @Builder.Default
    @ManyToMany(mappedBy = "areas", fetch = FetchType.LAZY)
    private Set<Dancer> dancers = new HashSet<>();

    @Builder.Default
    @ManyToMany(mappedBy = "areas", fetch = FetchType.LAZY)
    private Set<Choreography> choreographers = new HashSet<>();

    @Builder.Default
    @OneToMany(mappedBy = "area", fetch = FetchType.LAZY)
    private Set<Booking> bookings = new HashSet<>();

    @Builder.Default
    @OneToMany(mappedBy = "area", fetch = FetchType.LAZY)
    private Set<User> users = new HashSet<>();
}
