package capstone.dhop.site.model;

import capstone.dhop.site.dto.request.user.UserAchievementsUpdate;
import capstone.dhop.site.dto.request.user.UserExperienceUpdate;
import capstone.dhop.site.dto.request.user.UserPerformanceUpdate;
import jakarta.persistence.*;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import lombok.*;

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
    @CollectionTable(name = "choreographer_profile_videos", joinColumns = @JoinColumn(name = "profile_id"))
    private Set<String> videos = new HashSet<>();

    @Builder.Default
    @ElementCollection
    @Column(name = "image_url")
    @CollectionTable(name = "choreographer_profile_images", joinColumns = @JoinColumn(name = "profile_id"))
    private Set<String> images = new HashSet<>();

    @Builder.Default
    @ElementCollection
    @Column(name = "achievement")
    @CollectionTable(name = "choreographer_profile_achievements", joinColumns = @JoinColumn(name = "profile_id"))
    private Set<String> achievements = new HashSet<>();

    @Builder.Default
    @OneToMany(mappedBy = "experiencesProfile", cascade = CascadeType.ALL, orphanRemoval = true)
    private Set<ChoreographerExperiences> experiences = new HashSet<>();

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

    public void updateAchievements(UserAchievementsUpdate achievementsRequest) {
        if (achievementsRequest != null) {
            this.getAchievements().clear();

            if (achievementsRequest.getAchievements() != null) {
                this.getAchievements().addAll(achievementsRequest.getAchievements());
            }
        }
    }

    public void updateExperiences(List<UserExperienceUpdate> experiencesRequest) {
        if (experiencesRequest == null) {
            return;
        }

        this.getExperiences().clear();

        for (UserExperienceUpdate experienceDto : experiencesRequest) {
            ChoreographerExperiences newExperience = ChoreographerExperiences.builder()
                    .title(experienceDto.getTitle())
                    .subject(experienceDto.getSubject())
                    .years(experienceDto.getYear())
                    .experiencesProfile(this)
                    .build();
            this.getExperiences().add(newExperience);
        }
    }
}
