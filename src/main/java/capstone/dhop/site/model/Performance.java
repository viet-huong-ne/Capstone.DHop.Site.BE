package capstone.dhop.site.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import java.util.HashSet;
import java.util.Set;
import lombok.*;

@Builder
@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
@Entity
@Table(name = "performance")
public class Performance extends AbstractBaseModel {
    @Column(name = "description")
    private String description;

    @Builder.Default
    @ElementCollection
    @Column(name = "video_url")
    @CollectionTable(name = "performance_videos", joinColumns = @JoinColumn(name = "performance_id"))
    @JsonIgnore // Ngăn Jackson serialize trực tiếp, chỉ serialize qua DTO
    private Set<String> videos = new HashSet<>();

    @Builder.Default
    @ElementCollection
    @Column(name = "image_url")
    @CollectionTable(name = "performance_images", joinColumns = @JoinColumn(name = "performance_id"))
    @JsonIgnore // Ngăn Jackson serialize trực tiếp, chỉ serialize qua DTO
    private Set<String> images = new HashSet<>();

    @Column(name = "purpose")
    private String purpose;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "booking_id")
    private Booking booking;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "status_id", nullable = false)
    private Status status;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "dancer_id")
    private Dancer dancer;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "choreographer_id")
    private Choreography choreographer;
}
