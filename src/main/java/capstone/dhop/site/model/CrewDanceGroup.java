package capstone.dhop.site.model;

import jakarta.persistence.*;
import lombok.*;

@Builder
@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
@Entity
@Table(name = "crew_dance_group")
public class CrewDanceGroup extends AbstractBaseModel {

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "booking_id", nullable = false)
    private Booking booking;

    @Column(name = "dancer_name", nullable = false)
    private String dancerName;

    @Column(name = "sex")
    private boolean sex;

    @Column(name = "description")
    private String description;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "status_id", nullable = false)
    private Status status;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "dancer_id", nullable = false)
    private Dancer dancer;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "original_crew_id")
    private CrewDanceGroup originalCrew; // Link về member gốc trong dancer.crewDanceGroups
}
