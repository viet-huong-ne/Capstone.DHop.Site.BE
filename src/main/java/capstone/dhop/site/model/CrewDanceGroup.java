package capstone.dhop.site.model;

import jakarta.persistence.*;
import java.util.LinkedHashSet;
import java.util.Set;
import lombok.*;

@Builder
@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
@Entity
@Table(name = "crew_dance_group")
public class CrewDanceGroup extends AbstractBaseModel {

    // ❌ REMOVED: FK booking_id - Giờ sử dụng bảng trung gian BookingCrewAssignment
    // @ManyToOne(fetch = FetchType.LAZY, optional = false)
    // @JoinColumn(name = "booking_id")
    // private Booking booking;

    @Column(name = "dancer_name", nullable = false)
    private String dancerName;

    @Column(name = "sex")
    private boolean sex;

    @Column(name = "description")
    private String description;

    // ❌ DEPRECATED: Field status cũ (giữ lại cho backward compatibility)
    // Sẽ được thay thế bởi activationStatus và workStatus
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "status_id")
    private Status status;

    // ✅ NEW: Activation Status - Trạng thái kích hoạt (ACTIVATED hoặc DEACTIVATED)
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "activation_status_id", nullable = false)
    private Status activationStatus;

    // ✅ NEW: Work Status - Trạng thái làm việc (AVAILABLE, BUSY, hoặc FULL)
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "work_status_id", nullable = false)
    private Status workStatus;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "dancer_id", nullable = false)
    private Dancer dancer;

    // ❌ REMOVED: original_crew_id - Không còn cần clone crew
    // @ManyToOne(fetch = FetchType.LAZY)
    // @JoinColumn(name = "original_crew_id")
    // private CrewDanceGroup originalCrew;

    // ✅ NEW: Relationship với BookingCrewAssignment (bảng trung gian)
    @Builder.Default
    @OneToMany(mappedBy = "crew", cascade = CascadeType.ALL, orphanRemoval = true)
    private Set<BookingCrewAssignment> bookingAssignments = new LinkedHashSet<>();
}
