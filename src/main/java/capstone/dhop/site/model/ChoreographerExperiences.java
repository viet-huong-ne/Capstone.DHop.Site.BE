package capstone.dhop.site.model;

import jakarta.persistence.*;
import lombok.*;

@Getter
@Setter
@Entity
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Table(name = "choreographer_experiences")
public class ChoreographerExperiences extends AbstractBaseModel {

    @Column(name = "experience_index", insertable = false, updatable = false)
    private Integer experienceIndex;

    @Column(name = "title")
    private String title;

    @Column(name = "subject")
    private String subject;

    @Column(name = "years")
    private String years;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "profile_id", nullable = false)
    private ChoreographerProfile experiencesProfile;
}
