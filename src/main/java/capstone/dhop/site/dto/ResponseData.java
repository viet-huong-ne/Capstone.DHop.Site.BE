package capstone.dhop.site.dto;

import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
public class ResponseData {
    private int code;
    private String message;
    private Object result;
}
