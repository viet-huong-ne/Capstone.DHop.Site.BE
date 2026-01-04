package capstone.dhop.site.model;

import capstone.dhop.site.dto.request.user.UserExperienceUpdate;
import capstone.dhop.site.dto.request.user.UserPerformanceUpdate;
import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import lombok.*;
import org.hibernate.annotations.Fetch;
import org.hibernate.annotations.FetchMode;

@Getter
@Setter
@Entity
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Table(name = "choreographer_profile")
public class ChoreographerProfile extends AbstractBaseModel {

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "choreography_id", nullable = false)
    private Choreography choreography;

    @Builder.Default
    @ElementCollection
    @Column(name = "video_url")
    @Fetch(FetchMode.SUBSELECT)
    @CollectionTable(name = "choreographer_profile_videos", joinColumns = @JoinColumn(name = "profile_id"))
    @JsonIgnore // Ngăn Jackson serialize trực tiếp, chỉ serialize qua DTO
    private Set<String> videos = new HashSet<>();

    @Builder.Default
    @ElementCollection
    @Column(name = "image_url")
    @Fetch(FetchMode.SUBSELECT)
    @CollectionTable(name = "choreographer_profile_images", joinColumns = @JoinColumn(name = "profile_id"))
    @JsonIgnore // Ngăn Jackson serialize trực tiếp, chỉ serialize qua DTO
    private Set<String> images = new HashSet<>();

    @Builder.Default
    @ElementCollection
    @Column(name = "achievement")
    @Fetch(FetchMode.SUBSELECT)
    @CollectionTable(name = "choreographer_profile_achievements", joinColumns = @JoinColumn(name = "profile_id"))
    @JsonIgnore // Ngăn Jackson serialize trực tiếp, chỉ serialize qua DTO
    private Set<String> achievements = new HashSet<>();

    @Builder.Default
    @OrderBy("experienceIndex ASC")
    @OrderColumn(name = "experience_index")
    @OneToMany(mappedBy = "experiencesProfile", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<ChoreographerExperiences> experiences = new ArrayList<>();

    public void updatePerformances(UserPerformanceUpdate performancesRequest) {
        if (performancesRequest != null) {
            this.getVideos().clear();
            this.getImages().clear();

            if (performancesRequest.getVideos() != null) {
                this.getVideos().addAll(performancesRequest.getVideos());
            }
            if (performancesRequest.getImages() != null) {
                this.getImages().addAll(performancesRequest.getImages());
            }
        }
    }

    public void updateAchievements(List<String> achievements) {
        if (achievements != null) {
            this.getAchievements().clear();
            if (!achievements.isEmpty()) {
                this.getAchievements().addAll(achievements);
            }
        }
    }

    public void updateExperiences(List<UserExperienceUpdate> experiencesRequest) {
        if (experiencesRequest == null) {
            return;
        }

        this.getExperiences().clear();

        int index = 0;
        for (UserExperienceUpdate exp : experiencesRequest) {
            ChoreographerExperiences newItem = ChoreographerExperiences.builder()
                    .title(exp.getTitle())
                    .subject(exp.getSubject())
                    .years(exp.getYear())
                    .experiencesProfile(this)
                    .experienceIndex(index)
                    .build();

            this.experiences.add(newItem);
            index++;
        }
    }
}
