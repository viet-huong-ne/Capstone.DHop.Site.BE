package capstone.dhop.site.dto.response.choreographer;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class ChoreographerGoalResponse {
    private Long id;
    private String name;
    private String description;
    private Boolean isActive;
}

