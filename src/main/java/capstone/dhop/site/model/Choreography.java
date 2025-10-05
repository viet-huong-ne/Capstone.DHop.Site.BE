package capstone.dhop.site.model;

import jakarta.persistence.*;

import java.math.BigDecimal;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.Set;

import lombok.*;

@Builder
@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
@Entity
@Table(name = "choreography")
public class Choreography extends AbstractBaseModel {
    @Column(name = "about")
    private String about;

    @Column(name = "price", precision = 10, scale = 2)
    private BigDecimal price;

    @Column(name = "year_experience")
    private Integer yearExperience;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "status_id", nullable = false)
    private Status status;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @Column(name = "bank_account")
    private String bankAccount;

    @Builder.Default
    @ManyToMany(fetch = FetchType.LAZY)
    @JoinTable(
            name = "area_choreographer_list",
            joinColumns = @JoinColumn(name = "choreographer_id"),
            inverseJoinColumns = @JoinColumn(name = "area_id")
    )
    private Set<Area> areas = new HashSet<>();

    @Builder.Default
    @OneToMany(mappedBy = "choreography", cascade = CascadeType.ALL, orphanRemoval = true)
    private Set<ExtraService> extraServices = new LinkedHashSet<>();
}
