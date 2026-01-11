package capstone.dhop.site.model;

import capstone.dhop.site.model.enums.JobPostStatus;
import capstone.dhop.site.model.enums.JobProviderType;
import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.LinkedHashSet;
import java.util.Set;
import lombok.*;

@Builder
@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
@Entity
@Table(name = "job_post")
public class JobPost extends AbstractBaseModel {

    @Column(name = "title", nullable = false, length = 255)
    private String title;

    @Column(name = "description", columnDefinition = "TEXT")
    private String description;

    @Enumerated(EnumType.STRING)
    @Column(name = "provider_type", nullable = false, length = 20)
    private JobProviderType providerType;

    @Column(name = "expected_price", precision = 38, scale = 2, nullable = false)
    private BigDecimal expectedPrice;

    // Generic schedule fields to support both dancer & choreographer use cases

    @Column(name = "event_date")
    private LocalDate eventDate;

    @Column(name = "start_time")
    private LocalTime startTime;

    @Column(name = "end_time")
    private LocalTime endTime;

    @Column(name = "number_of_sessions")
    private Integer numberOfSessions;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "area_id")
    private Area area;

    @Column(name = "location_text")
    private String locationText;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 20)
    @Builder.Default
    private JobPostStatus status = JobPostStatus.OPEN;

    @Column(name = "expires_at")
    private Instant expiresAt;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "posted_by_user_id", nullable = false)
    private User postedBy;

    // ===== DANCER-specific fields =====
    // eventType đã được thay thế bằng goal (dùng chung cho cả DANCER và CHOREOGRAPHER)

    @Column(name = "reference_link", length = 500)
    private String referenceLink;

    @Column(name = "specific_song", length = 255)
    private String specificSong;

    @Column(name = "performance_duration_minutes")
    private Integer performanceDurationMinutes;

    @Column(name = "booking_type", length = 50)
    private String bookingType;

    @Column(name = "number_of_people")
    private Integer numberOfPeople;

    // ===== Dance Types (dùng chung cho cả DANCER và CHOREOGRAPHER) =====

    @Builder.Default
    @ManyToMany(fetch = FetchType.LAZY)
    @JoinTable(
            name = "job_post_dance_type",
            joinColumns = @JoinColumn(name = "job_post_id"),
            inverseJoinColumns = @JoinColumn(name = "dance_type_id"))
    private Set<DanceType> danceTypes = new LinkedHashSet<>();

    // ===== Goal (dùng chung cho cả DANCER và CHOREOGRAPHER) =====

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "goal_id")
    private BookingGoal goal; // Mục tiêu booking (FK to booking_goal - dùng cho cả DANCER và CHOREOGRAPHER)

    // ===== CHOREOGRAPHER-specific fields =====

    @Column(name = "schedule_type", length = 50)
    @Deprecated
    private String scheduleType; // Deprecated - không còn sử dụng

    @Column(name = "number_of_students")
    private Integer numberOfStudents;

    @Column(name = "number_of_male_students")
    @Builder.Default
    private Integer numberOfMaleStudents = 0; // Số lượng học viên Nam

    @Column(name = "number_of_female_students")
    @Builder.Default
    private Integer numberOfFemaleStudents = 0; // Số lượng học viên Nữ

    @Column(name = "average_age")
    private Integer averageAge;

    @Column(name = "current_level", length = 100)
    private String currentLevel;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "student_level_id")
    private StudentLevel studentLevel;

    @Column(name = "student_gender", length = 20)
    private String studentGender;

    // ===== Relationships =====

    @Builder.Default
    @OneToMany(mappedBy = "jobPost", cascade = CascadeType.ALL, orphanRemoval = true)
    private Set<JobApplication> applications = new LinkedHashSet<>();

    @Builder.Default
    @OneToMany(mappedBy = "jobPost", cascade = CascadeType.ALL, orphanRemoval = true)
    private Set<JobPostDesiredSongLink> desiredSongLinks = new LinkedHashSet<>();

    @Builder.Default
    @OneToMany(mappedBy = "jobPost", cascade = CascadeType.ALL, orphanRemoval = true)
    private Set<JobPostTrainingSession> trainingSessions = new LinkedHashSet<>();

    @Builder.Default
    @OneToMany(mappedBy = "jobPost", cascade = CascadeType.ALL, orphanRemoval = true)
    private Set<JobPostActItem> actItems = new LinkedHashSet<>();
}
