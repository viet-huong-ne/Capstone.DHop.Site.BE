package capstone.dhop.site.dto.response;

import capstone.dhop.site.model.Status;
import capstone.dhop.site.model.Subscription;
import capstone.dhop.site.model.User;
import jakarta.persistence.Column;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import lombok.Builder;
import lombok.Data;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.Instant;
@Data
@NoArgsConstructor
public class UserSubscriptionResponse {
    private Long id;
    private Instant fromDate;
    private Instant toDate;
    private String statusName;
    private String subscriptionName;
    private String Name;
}
