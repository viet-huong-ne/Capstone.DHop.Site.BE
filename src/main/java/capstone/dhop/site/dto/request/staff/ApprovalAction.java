package capstone.dhop.site.dto.request.staff;

import com.fasterxml.jackson.annotation.JsonProperty;

public enum ApprovalAction {
    @JsonProperty("approve")
    APPROVE,
    @JsonProperty("reject")
    REJECT
}
