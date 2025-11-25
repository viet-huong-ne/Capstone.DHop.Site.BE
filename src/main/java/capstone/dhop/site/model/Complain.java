package capstone.dhop.site.model;

import jakarta.persistence.*;
import lombok.*;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "complain")
public class Complain extends AbstractBaseModel {

    @Column(name = "available_complain")
    private Boolean availableComplain;

    @Column(name = "content", columnDefinition = "TEXT")
    private String content;

    @Column(name = "resolution_note", columnDefinition = "TEXT")
    private String resolutionNote;

    @Column(name = "evidence_url")
    private String evidenceUrl;

    // Người gửi complain
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "from_user")
    private User fromUser;

    // Người huỷ complaint
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "cancel_by_user")
    private User cancelByUser;

    // Nhân viên xử lý complain
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "process_by_user")
    private User processByUser;

    // Booking liên quan
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "booking_id", nullable = false)
    private Booking booking;

    // Status trước đó
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "previous_status_id", nullable = false)
    private Status previousStatus;

    // Status hiện tại
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "status_id", nullable = false)
    private Status status;
}
