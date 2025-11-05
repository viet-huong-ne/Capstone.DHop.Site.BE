package capstone.dhop.site.model;

import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.LinkedHashSet;
import java.util.Set;

@Builder
@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
@Entity
@Table(name = "booking")
public class Booking extends AbstractBaseModel {

    @Column(name = "address")
    private String address;

    @Column(name = "booking_date")
    private Instant bookingDate;

    @Column(name = "detail", columnDefinition = "TEXT")
    private String detail;

    @Column(name = "end_time")
    private Instant endTime;

    @Column(name = "number_of_team_member")
    private Integer numberOfTeamMember;

    @Column(name = "number_of_training_sessions")
    private Integer numberOfTrainingSessions;

    @Column(name = "price", precision = 38, scale = 2)
    private BigDecimal price;

    @Column(name = "start_time")
    private Instant startTime;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "area_id", nullable = false)
    private Area area;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "choreography_id")
    private Choreography choreography;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "customer_id", nullable = false)
    private User customer;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "dancer_id")
    private Dancer dancer;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "status_id", nullable = false)
    private Status status;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "previous_status_id", nullable = false)
    private Status previousStatus;

    @Builder.Default
    @OneToMany(mappedBy = "booking", cascade = CascadeType.ALL, orphanRemoval = true)
    private Set<CrewDanceGroup> crewDanceGroups = new LinkedHashSet<>();

    @Builder.Default
    @OneToMany(mappedBy = "booking", cascade = CascadeType.ALL, orphanRemoval = true)
    private Set<BookingExtraService> bookingExtraServices = new LinkedHashSet<>();

    @Builder.Default
    @OneToMany(mappedBy = "booking", cascade = CascadeType.ALL, orphanRemoval = true)
    private Set<TrainingSession> trainingSessions = new LinkedHashSet<>();

    @Builder.Default
    @OneToMany(mappedBy = "booking", cascade = CascadeType.ALL, orphanRemoval = true)
    private Set<BookingTransaction> bookingTransactions = new LinkedHashSet<>();

    @Builder.Default
    @OneToMany(mappedBy = "booking", cascade = CascadeType.ALL, orphanRemoval = true)
    private Set<BookingFeedback> bookingFeedbacks = new LinkedHashSet<>();

    @Builder.Default
    @OneToMany(mappedBy = "booking", cascade = CascadeType.ALL, orphanRemoval = true)
    private Set<Complain> bookingComplain = new LinkedHashSet<>();
}
