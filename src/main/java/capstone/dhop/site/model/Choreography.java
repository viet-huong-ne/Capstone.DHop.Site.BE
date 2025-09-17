package capstone.dhop.site.model;

import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;

@Builder
@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
@Entity
@Table(name = "choreography")
public class Choreography extends AbstractBaseModel {
    @Column(name = "about")
    private String about;

    @Column(name = "price", precision = 10, scale = 2)
    private BigDecimal price;

    @Column(name = "year_experience")
    private Integer yearExperience;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "status_id", nullable = false)
    private Status status;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @Column(name = "bank_account")
    private String bankAccount;

}