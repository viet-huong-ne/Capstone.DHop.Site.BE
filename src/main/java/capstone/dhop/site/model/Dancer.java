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

    @Column(name = "bank_account_name")
    private String bankAccountName;

    @Column(name = "bank_Name")
    private String bankName;

    @Column(name = "business_license")
    private String businessLicense;

    @Column(name = "identification_document")
    private String identificationDocument;

    @Builder.Default
    @Column(name = "vector_synced")
    private Boolean vectorSynced = false;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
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

    @Builder.Default
    @OneToMany(mappedBy = "dancer", cascade = CascadeType.ALL, orphanRemoval = true)
    private Set<DancerProfile> profiles = new LinkedHashSet<>();

    @Builder.Default
    @OneToMany(mappedBy = "dancer", cascade = CascadeType.ALL, orphanRemoval = true)
    private Set<Performance> performances = new LinkedHashSet<>();

    public void setAreas(Set<Area> areas) {
        this.areas.clear();
        if (areas != null) {
            this.areas.addAll(areas);
        }
    }

    public void updateFromRequest(DancerRegisterRequest request, Set<Area> areas, Set<DanceType> danceTypes) {
        updateBasicInfo(request);
        replaceAreas(areas);
        replaceDanceTypes(danceTypes);
    }

    private void updateBasicInfo(DancerRegisterRequest request) {
        this.about = request.getAbout();
        this.danceCrewName = request.getDanceCrewName();
        this.price = request.getPrice();
        this.teamSize = request.getTeamSize();
        this.yearExperience = request.getYearExperience();
        this.bankAccount = request.getBankAccount();
        this.identificationDocument = request.getIdentificationDocument();
        this.businessLicense = request.getBusinessLicense();
        this.bankAccountName = request.getBankAccountName();
        this.bankName = request.getBankName();
    }

    public void replaceAreas(Set<Area> newAreas) {
        this.areas.clear();
        if (newAreas != null && !newAreas.isEmpty()) {
            this.areas.addAll(newAreas);
        }
    }

    public void replaceDanceTypes(Set<DanceType> newDanceTypes) {
        this.danceTypes.clear();
        if (newDanceTypes != null && !newDanceTypes.isEmpty()) {
            this.danceTypes.addAll(newDanceTypes);
        }
    }

    public void setUser(User user) {
        this.user = user;
        if (user != null && user.getDancer() != this) {
            user.setDancer(this);
        }
    }
}
