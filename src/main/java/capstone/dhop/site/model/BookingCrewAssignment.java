package capstone.dhop.site.model;

import jakarta.persistence.*;
import java.time.Instant;
import lombok.*;

/**
 * Bảng trung gian giữa Booking và CrewDanceGroup
 * Cho phép một crew member tham gia nhiều booking (không trùng lịch)
 * Mỗi crew member tối đa 3 booking đang hoạt động cùng lúc
 */
@Builder
@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
@Entity
@Table(name = "booking_crew_assignment")
public class BookingCrewAssignment extends AbstractBaseModel {

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "booking_id", nullable = false)
    private Booking booking;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "crew_id", nullable = false)
    private CrewDanceGroup crew;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "status_id", nullable = false)
    private Status status; // ACTIVE, COMPLETED, CANCELLED

    @Column(name = "assigned_at")
    private Instant assignedAt; // Thời gian assign crew vào booking

    @Column(name = "assigned_by_user_id")
    private Long assignedByUserId; // User ID của dancer owner
}

