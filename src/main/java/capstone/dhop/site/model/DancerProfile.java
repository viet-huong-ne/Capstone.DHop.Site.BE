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

@Getter
@Setter
@Entity
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Table(name = "dancer_profile")
public class DancerProfile extends AbstractBaseModel {

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "dancer_id", nullable = false)
    private Dancer dancer;

    @Builder.Default
    @ElementCollection
    @Column(name = "video_url")
    @CollectionTable(name = "dancer_profile_videos", joinColumns = @JoinColumn(name = "profile_id"))
    @JsonIgnore // Ngăn Jackson serialize trực tiếp, chỉ serialize qua DTO
    private Set<String> videos = new HashSet<>();

    @Builder.Default
    @ElementCollection
    @Column(name = "image_url")
    @CollectionTable(name = "dancer_profile_images", joinColumns = @JoinColumn(name = "profile_id"))
    @JsonIgnore // Ngăn Jackson serialize trực tiếp, chỉ serialize qua DTO
    private Set<String> images = new HashSet<>();

    @Builder.Default
    @ElementCollection
    @Column(name = "achievement")
    @CollectionTable(name = "dancer_profile_achievements", joinColumns = @JoinColumn(name = "profile_id"))
    @JsonIgnore // Ngăn Jackson serialize trực tiếp, chỉ serialize qua DTO
    private Set<String> achievements = new HashSet<>();

    @Builder.Default
    @OrderBy("experienceIndex ASC")
    @OrderColumn(name = "experience_index")
    @OneToMany(mappedBy = "experiencesProfile", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<DancerExperiences> experiences = new ArrayList<>();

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
        for (UserExperienceUpdate experienceDto : experiencesRequest) {
            DancerExperiences newExperience = DancerExperiences.builder()
                    .title(experienceDto.getTitle())
                    .subject(experienceDto.getSubject())
                    .years(experienceDto.getYear())
                    .experiencesProfile(this)
                    .experienceIndex(index)
                    .build();

            this.experiences.add(newExperience);
            index++;
        }
    }
}
