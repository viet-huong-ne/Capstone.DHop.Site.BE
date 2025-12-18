package capstone.dhop.site.model;

import capstone.dhop.site.model.enums.JobApplicationStatus;
import jakarta.persistence.*;
import java.math.BigDecimal;
import lombok.*;

@Builder
@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
@Entity
@Table(name = "job_application")
public class JobApplication extends AbstractBaseModel {

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "job_post_id", nullable = false)
    private JobPost jobPost;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "provider_user_id", nullable = false)
    private User providerUser;

    @Column(name = "cover_note", columnDefinition = "TEXT")
    private String coverNote;

    /**
     * Giá đề xuất của ứng viên.
     * Nếu null, sử dụng expectedPrice của JobPost.
     */
    @Column(name = "proposed_price", precision = 38, scale = 2)
    private BigDecimal proposedPrice;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 20)
    @Builder.Default
    private JobApplicationStatus status = JobApplicationStatus.APPLIED;
}


