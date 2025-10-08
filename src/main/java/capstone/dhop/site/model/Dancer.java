package capstone.dhop.site.model;

import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.Set;

@Builder
@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
@Entity
@Table(name = "dancer")
public class Dancer extends AbstractBaseModel {

    @Lob
    @Column(name = "about")
    private String about;

    @Column(name = "dance_crew_name")
    private String danceCrewName;

    @Column(name = "price", precision = 10, scale = 2)
    private BigDecimal price;

    @Column(name = "team_size")
    private Integer teamSize;

    @Column(name = "year_experience")
    private Integer yearExperience;

    @Column(name = "bank_account")
    private String bankAccount;

    @Column(name = "business_license")
    private String businessLicense;

    @OneToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "status_id", nullable = false)
    private Status status;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @Builder.Default
    @OneToMany(mappedBy = "dancer", cascade = CascadeType.ALL, orphanRemoval = true)
    private Set<CrewDanceGroup> crewDanceGroups = new HashSet<>();

    @Builder.Default
    @JoinTable(
            name = "dancer_dance_type",
            joinColumns = @JoinColumn(name = "dancer_id"),
            inverseJoinColumns = @JoinColumn(name = "dance_type_id"))
    @ManyToMany(fetch = FetchType.LAZY)
    private Set<DanceType> danceTypes = new HashSet<>();

    @Builder.Default
    @ManyToMany(fetch = FetchType.LAZY)
    @JoinTable(
            name = "dancers_work_area_list",
            joinColumns = @JoinColumn(name = "dancer_id"),
            inverseJoinColumns = @JoinColumn(name = "area_id"))
    private Set<Area> areas = new HashSet<>();

    @Builder.Default
    @OneToMany(mappedBy = "dancer", cascade = CascadeType.ALL, orphanRemoval = true)
    private Set<ExtraService> extraServices = new LinkedHashSet<>();

    public void setUser(User user) {
        this.user = user;
        user.setDancer(this);
    }

    public void addCrewMember(CrewDanceGroup member) {
        crewDanceGroups.add(member);
        member.setDancer(this);
    }

    public void removeCrewMember(CrewDanceGroup member) {
        crewDanceGroups.remove(member);
        member.setDancer(null);
    }

    public void addArea(Area area) {
        areas.add(area);
        area.getDancers().add(this);
    }

    public void removeArea(Area area) {
        areas.remove(area);
        area.getDancers().remove(this);
    }
}
