package capstone.dhop.site.model.nosql;

import lombok.*;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ParticipantInfo {

    private String userUUID;

    private String avatar;

    private String name;
}
