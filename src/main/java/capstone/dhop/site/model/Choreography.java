package capstone.dhop.site.model;

import capstone.dhop.site.dto.request.auth.ChoreographerRegisterRequest;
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
@Table(
        name = "choreography",
        indexes = {@Index(name = "idx_choreography_nick_name", columnList = "nick_name")})
public class Choreography extends AbstractBaseModel {

    @Column(name = "nick_name")
    private String nickName;

    @Column(name = "about")
    private String about;

    @Column(name = "address")
    private String address;

    @Column(name = "price", precision = 10, scale = 2)
    private BigDecimal price;

    @Column(name = "year_experience")
    private Integer yearExperience;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "status_id", nullable = false)
    private Status status;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @Column(name = "bank_account")
    private String bankAccount;

    @Column(name = "identification_code")
    private String identificationCode;

    @Column(name = "business_license")
    private String businessLicense;

    @Column(name = "identification_document")
    private String identificationDocument;

    @Builder.Default
    @Column(name = "vector_synced")
    private Boolean vectorSynced = false;

    @Builder.Default
    @ManyToMany(fetch = FetchType.LAZY)
    @JoinTable(
            name = "area_choreographer_list",
            joinColumns = @JoinColumn(name = "choreographer_id"),
            inverseJoinColumns = @JoinColumn(name = "area_id"))
    private Set<Area> areas = new HashSet<>();

    @Builder.Default
    @OneToMany(mappedBy = "choreography", cascade = CascadeType.ALL, orphanRemoval = true)
    private Set<ExtraService> extraServices = new LinkedHashSet<>();

    @Builder.Default
    @ManyToMany(fetch = FetchType.LAZY)
    @JoinTable(
            name = "choreographer_dance_type",
            joinColumns = @JoinColumn(name = "choreography_id"),
            inverseJoinColumns = @JoinColumn(name = "dance_type_id"))
    private Set<DanceType> danceTypes = new HashSet<>();

    @Builder.Default
    @OneToMany(mappedBy = "choreography", cascade = CascadeType.ALL, orphanRemoval = true)
    private Set<ChoreographerProfile> profiles = new LinkedHashSet<>();

    @Builder.Default
    @OneToMany(mappedBy = "choreographer", cascade = CascadeType.ALL, orphanRemoval = true)
    private Set<Performance> performances = new LinkedHashSet<>();

    public void updateFromRequest(ChoreographerRegisterRequest request, Set<Area> areas, Set<DanceType> danceTypes) {
        updateBasicInfo(request);
        replaceAreas(areas);
        replaceDanceTypes(danceTypes);
    }

    private void updateBasicInfo(ChoreographerRegisterRequest request) {
        this.about = request.getAbout();
        this.nickName = request.getNickname();
        this.price = request.getPrice();
        this.yearExperience = request.getYearExperience();
        this.bankAccount = request.getBankAccount();
        this.identificationDocument = request.getIdentificationDocument();
        this.businessLicense = request.getBusinessLicense();
        this.address = request.getAddress();
        this.identificationCode = request.getIdentificationCode();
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
        if (user != null && user.getChoreography() != this) {
            user.setChoreography(this);
        }
    }
}
