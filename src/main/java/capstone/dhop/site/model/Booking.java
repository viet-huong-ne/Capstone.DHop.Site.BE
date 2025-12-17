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
    
    @Column(name = "event_type", length = 50)
    private String eventType; // Loại hình sự kiện: EVENT_PERFORMANCE, MV_VIDEO, BACKUP_DANCER, INTERACTIVE_DANCE, BATTLE_COMPETITION

    @Column(name = "reference_link", columnDefinition = "TEXT")
    private String referenceLink; // Link tham khảo cho phong cách nhảy

    @Column(name = "dance_genre", length = 100)
    private String danceGenre; // Thể loại nhảy (Hip-hop, K-pop, Jazz, etc.)

    @Column(name = "specific_song", length = 255)
    private String specificSong; // Bài hát cụ thể muốn nhảy

    @Column(name = "performance_duration_minutes")
    private Integer performanceDurationMinutes; // Thời lượng diễn tính bằng phút

    @Column(name = "booking_type", length = 50)
    private String bookingType; // Tính chất booking: STANDARD_BOOKING (đặt trước >24h), URGENT_BOOKING

    @Column(name = "call_time")
    private Instant callTime; // Giờ có mặt (Call Time) trước giờ diễn
    
    @Column(name = "choreography_goal", length = 50)
    private String choreographyGoal; // Mục tiêu: EVENT_CHOREOGRAPHY, BASIC_ADVANCED_LEARNING, COMPETITION_TRAINING, MV_CHOREOGRAPHY

    @Column(name = "session_duration_minutes")
    private Integer sessionDurationMinutes; // Thời lượng mỗi buổi tập: 60, 90, hoặc 120 phút

    @Column(name = "schedule_type", length = 50)
    private String scheduleType; // Loại lịch học: FLEXIBLE_SCHEDULE (linh hoạt 1 tuần), URGENT_BOOKING

    @Column(name = "number_of_students")
    private Integer numberOfStudents; // Số lượng học viên

    @Column(name = "average_age")
    private Integer averageAge; // Độ tuổi trung bình của các học viên

    @Column(name = "current_level", length = 50)
    private String currentLevel; // Trình độ: BEGINNER (chưa biết gì), BASIC (cơ bản), ADVANCED (nâng cao)

    @Column(name = "student_gender", length = 20)
    private String studentGender; // Giới tính: MALE, FEMALE, BOTH

    @Column(name = "location_type", length = 50)
    private String locationType; // Loại địa điểm: SELF_PROVIDED (tự ghi), CHOREOGRAPHER_RENT (nhờ biên đạo thuê)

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
}
