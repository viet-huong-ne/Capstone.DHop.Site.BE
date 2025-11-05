package capstone.dhop.site.dto;

import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
public class ResponseData {
    private Integer code;
    private String message;
    private Object result;
}
