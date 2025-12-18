package capstone.dhop.site.model;

import capstone.dhop.site.model.enums.JobProviderType;
import jakarta.persistence.*;
import lombok.*;

@Builder
@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
@Entity
@Table(name = "booking_goal")
public class BookingGoal extends AbstractBaseModel {

    @Column(name = "name", nullable = false, unique = true, length = 255)
    private String name;

    @Column(name = "description", columnDefinition = "TEXT")
    private String description;

    @Enumerated(EnumType.STRING)
    @Column(name = "provider_type", nullable = false, length = 20)
    private JobProviderType providerType;

    @Column(name = "is_active")
    @Builder.Default
    private Boolean isActive = true;
}

