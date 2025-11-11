package capstone.dhop.site.model;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

@Getter
@Setter
@Entity
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Table(
        name = "training_session",
        uniqueConstraints = {
                @UniqueConstraint(
                        name = "uq_booking_session",
                        columnNames = {"booking_id", "session_no"})
        },
        indexes = {@Index(name = "idx_training_session_choreography", columnList = "choreography_id")})
public class TrainingSession extends AbstractBaseModel {

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "booking_id", nullable = false)
    private Booking booking;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "choreography_id", nullable = false)
    private Choreography choreography;

    @Column(name = "session_no")
    private Integer sessionNo;

    @Column(name = "scheduled_time")
    private LocalDateTime scheduledTime;

    @Column(name = "duration_minutes", nullable = false)
    private Integer durationMinutes;

    @Column(name = "note", columnDefinition = "TEXT")
    private String note;

    @Column(name = "feed_back", columnDefinition = "TEXT")
    private String feedBack;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "status_id", nullable = false)
    private Status status;

    @Builder.Default
    @Column(name = "customer_checked")
    private Boolean customerChecked = false;

    @Builder.Default
    @Column(name = "choreographer_checked")
    private Boolean choreographerChecked = false;
}
