package capstone.dhop.site.model;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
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

    @Column(name = "performance_date")
    private LocalDate performanceDate; // Ngày diễn ra sự kiện/show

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

    // ===========================
    // Price negotiation fields
    // ===========================
    @Column(name = "calculated_price", precision = 38, scale = 2)
    private BigDecimal calculatedPrice; // Giá sàn tự động tính từ hệ thống (dancer.price × numberOfPeople × durationHours + extra services)

    @Column(name = "expected_price", precision = 38, scale = 2)
    private BigDecimal expectedPrice; // Giá mong muốn của customer (optional)

    @Column(name = "proposed_price", precision = 38, scale = 2)
    private BigDecimal proposedPrice; // Giá đề xuất của provider/dancer (optional)

    @Column(name = "final_price", precision = 38, scale = 2)
    private BigDecimal finalPrice; // Giá cuối cùng sau khi customer chọn (dùng để thanh toán)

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

    // ❌ REMOVED: Direct relationship với CrewDanceGroup
    // Giờ sử dụng bảng trung gian BookingCrewAssignment
    // @Builder.Default
    // @OneToMany(mappedBy = "booking", cascade = CascadeType.ALL, orphanRemoval = true)
    // private Set<CrewDanceGroup> crewDanceGroups = new LinkedHashSet<>();

    // ✅ NEW: Relationship với BookingCrewAssignment (bảng trung gian)
    @Builder.Default
    @OneToMany(mappedBy = "booking", cascade = CascadeType.ALL, orphanRemoval = true)
    private Set<BookingCrewAssignment> crewAssignments = new LinkedHashSet<>();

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
    private Set<BookingActItem> actItems = new LinkedHashSet<>();

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "job_post_id")
    private JobPost jobPost;

    // ===========================
    // Goal (dùng chung cho cả DANCER và CHOREOGRAPHER)
    // ===========================

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "goal_id")
    private BookingGoal
            goal; // Mục tiêu booking (FK to booking_goal - lookup table do nền tảng quản lý, dùng cho cả DANCER và
    // CHOREOGRAPHER)

    // ===========================
    // FIELDS FOR NHÓM NHẢY (Dancer Booking)
    // ===========================
    // eventType và eventTypeRef đã được thay thế bằng goal (dùng chung cho cả DANCER và CHOREOGRAPHER)

    @Column(name = "reference_link", columnDefinition = "TEXT")
    private String referenceLink; // Link tham khảo (deprecated - dùng bookingDesiredSongLinks)

    // danceGenre đã bị bỏ, sử dụng danceTypes (Many-to-Many) thay thế

    @Builder.Default
    @ManyToMany(fetch = FetchType.LAZY)
    @JoinTable(
            name = "booking_dance_type",
            joinColumns = @JoinColumn(name = "booking_id"),
            inverseJoinColumns = @JoinColumn(name = "dance_type_id"))
    private Set<DanceType> danceTypes = new LinkedHashSet<>();

    @Column(name = "performance_duration_minutes")
    private Integer performanceDurationMinutes; // Thời lượng diễn (phút)

    @Column(name = "booking_type", length = 50)
    private String bookingType; // Tính chất booking (deprecated - dùng bookingNature)

    @Column(name = "booking_nature", length = 50)
    private String bookingNature; // Tính chất booking: STANDARD, URGENT

    @Column(name = "call_time")
    private Instant callTime; // Giờ có mặt (Call Time)

    // ===========================
    // FIELDS FOR BIÊN ĐẠO (Choreographer Booking)
    // ===========================
    // goal đã được di chuyển lên trên (dùng chung cho cả DANCER và CHOREOGRAPHER)

    @Column(name = "number_of_days")
    private Integer numberOfDays; // Số ngày muốn tập

    @Column(name = "schedule_type", length = 50)
    private String scheduleType; // Loại lịch học (deprecated - không còn sử dụng)

    // scheduleOption đã bị xóa - column schedule_option trong DB cần được xóa bằng migration script

    @Column(name = "number_of_students")
    private Integer numberOfStudents; // Số lượng học viên (tổng)

    @Column(name = "number_of_male_students")
    @Builder.Default
    private Integer numberOfMaleStudents = 0; // Số lượng học viên Nam

    @Column(name = "number_of_female_students")
    @Builder.Default
    private Integer numberOfFemaleStudents = 0; // Số lượng học viên Nữ

    @Column(name = "average_age")
    private Integer averageAge; // Độ tuổi trung bình

    @Column(name = "current_level", length = 50)
    private String currentLevel; // Trình độ hiện tại (deprecated - dùng studentLevel)

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "student_level_id")
    private StudentLevel studentLevel; // Trình độ hiện tại (FK)

    @Column(name = "student_gender", length = 20)
    private String studentGender; // Giới tính: MALE, FEMALE, BOTH
}
