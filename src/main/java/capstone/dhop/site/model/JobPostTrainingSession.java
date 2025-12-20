package capstone.dhop.site.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;
import lombok.*;

@Builder
@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
@Entity
@Table(name = "job_post_training_session")
public class JobPostTrainingSession extends AbstractBaseModel {

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "job_post_id", nullable = false)
    private JobPost jobPost;

    @Column(name = "scheduled_time", nullable = false)
    private LocalDateTime scheduledTime;

    @Column(name = "duration_minutes", nullable = false)
    private Integer durationMinutes;

    @Column(name = "session_order")
    private Integer sessionOrder; // Thứ tự buổi tập (1, 2, 3, ...)
}

