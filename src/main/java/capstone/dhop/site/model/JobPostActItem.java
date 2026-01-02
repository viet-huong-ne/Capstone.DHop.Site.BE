package capstone.dhop.site.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Entity lưu chi tiết từng act (tiết mục) của job post DANCER.
 *
 * <p>Một job post có thể có nhiều act, mỗi act gắn với một {@link DanceType}.
 */
@Builder
@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
@Entity
@Table(name = "job_post_act_item")
public class JobPostActItem extends AbstractBaseModel {

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "job_post_id", nullable = false)
    private JobPost jobPost;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "dance_type_id", nullable = false)
    private DanceType danceType;

    @Column(name = "song_name", length = 255, nullable = false)
    private String songName;

    @Column(name = "duration_minutes", nullable = false)
    private Integer durationMinutes;

    @Column(name = "description", columnDefinition = "TEXT")
    private String description;

    @Column(name = "reference_link", length = 1000)
    private String referenceLink;

    @Column(name = "order_index", nullable = false)
    private Integer orderIndex;
}

