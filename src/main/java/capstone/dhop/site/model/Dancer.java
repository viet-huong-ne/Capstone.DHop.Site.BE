package capstone.dhop.site.model;

import capstone.dhop.site.dto.request.auth.DancerRegisterRequest;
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
@Table(name = "dancer")
public class Dancer extends AbstractBaseModel {

    @Column(name = "about", columnDefinition = "TEXT")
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

    public Dancer dancerFillInformation(DancerRegisterRequest request, Set<Area> areas, Set<DanceType> danceTypes) {
        this.about = request.getAbout();
        this.danceCrewName = request.getDanceCrewName();
        this.price = request.getPrice();
        this.teamSize = request.getTeamSize();
        this.yearExperience = request.getYearExperience();
        this.bankAccount = request.getBankAccount();
        this.businessLicense = request.getBusinessLicense();
        this.setAreas(areas);
        this.setDanceTypes(danceTypes);
        return this;
    }

    public void setUser(User user) {
        this.user = user;
        if (user != null) {
            user.setDancer(this);
        }
    }

    public void setCrewDanceGroups(Set<CrewDanceGroup> newGroups) {
        this.crewDanceGroups.clear();
        if (newGroups != null) {
            for (CrewDanceGroup group : newGroups) {
                group.setDancer(this);
                this.crewDanceGroups.add(group);
            }
        }
    }

    public void setExtraServices(Set<ExtraService> newServices) {
        this.extraServices.clear();
        if (newServices != null) {
            for (ExtraService service : newServices) {
                service.setDancer(this);
                this.extraServices.add(service);
            }
        }
    }

    public void setAreas(Set<Area> areas) {
        this.areas.clear();
        if (areas != null) {
            this.areas.addAll(areas);
        }
    }

    public void setDanceTypes(Set<DanceType> danceTypes) {
        this.danceTypes.clear();
        if (danceTypes != null) {
            this.danceTypes.addAll(danceTypes);
        }
    }
}
