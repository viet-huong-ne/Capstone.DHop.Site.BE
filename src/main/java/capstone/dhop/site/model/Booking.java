package capstone.dhop.site.model;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.LinkedHashSet;
import java.util.Set;
import lombok.*;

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
    private BigDecimal price; // Final price (basePrice + platformFee)

    @Column(name = "base_price", precision = 38, scale = 2)
    private BigDecimal basePrice; // Base price before platform fee

    @Column(name = "platform_fee", precision = 38, scale = 2)
    private BigDecimal platformFee; // Platform fee (20% of basePrice)

    @Column(name = "start_time")
    private Instant startTime;

    @Column(name = "activated_at")
    private Instant activatedAt; // Thời gian khi booking được set status ACTIVATE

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

    @Builder.Default
    @OneToMany(mappedBy = "booking", cascade = CascadeType.ALL, orphanRemoval = true)
    private Set<BookingDesiredSongLink> bookingDesiredSongLinks = new LinkedHashSet<>();

    // ===========================
    // FIELDS FOR NHÓM NHẢY (Dancer Booking)
    // ===========================

    @Column(name = "event_type", length = 50)
    private String eventType; // Loại hình sự kiện

    @Column(name = "reference_link", columnDefinition = "TEXT")
    private String referenceLink; // Link tham khảo

    @Column(name = "dance_genre", length = 100)
    private String danceGenre; // Thể loại nhảy

    @Column(name = "specific_song", length = 255)
    private String specificSong; // Bài hát cụ thể

    @Column(name = "performance_duration_minutes")
    private Integer performanceDurationMinutes; // Thời lượng diễn (phút)

    @Column(name = "booking_type", length = 50)
    private String bookingType; // Tính chất booking

    @Column(name = "call_time")
    private Instant callTime; // Giờ có mặt (Call Time)

    // ===========================
    // FIELDS FOR BIÊN ĐẠO (Choreographer Booking)
    // ===========================

    @Column(name = "choreography_goal", length = 50)
    private String choreographyGoal; // Mục tiêu

    @Column(name = "session_duration_minutes")
    private Integer sessionDurationMinutes; // Thời lượng mỗi buổi (phút)

    @Column(name = "schedule_type", length = 50)
    private String scheduleType; // Loại lịch học

    @Column(name = "number_of_students")
    private Integer numberOfStudents; // Số lượng học viên

    @Column(name = "average_age")
    private Integer averageAge; // Độ tuổi trung bình

    @Column(name = "current_level", length = 50)
    private String currentLevel; // Trình độ hiện tại

    @Column(name = "student_gender", length = 20)
    private String studentGender; // Giới tính

    @Column(name = "location_type", length = 50)
    private String locationType; // Loại địa điểm
}
