package capstone.dhop.site.dto.response.complain;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.*;

import java.time.LocalDateTime;

@Builder
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class ComplainResponse {

    private String content;

    private String complainPerson;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm")
    LocalDateTime complainTime;


}
