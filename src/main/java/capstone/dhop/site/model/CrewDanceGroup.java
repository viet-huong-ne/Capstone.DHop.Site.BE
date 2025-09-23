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

    @Column(name = "dancer_status", nullable = false)
    private String dancerStatus;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "dancer_id", nullable = false)
    private Dancer dancer;
}
