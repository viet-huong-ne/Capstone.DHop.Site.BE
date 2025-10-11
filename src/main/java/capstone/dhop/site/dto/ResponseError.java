package capstone.dhop.site.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
@Schema(description = "ResponseError payload: code, message")
public class ResponseError {
    private int code;
    private String message;
    private String path;
}
