package capstone.dhop.site.mapper;

import capstone.dhop.site.dto.ResponseData;
import org.springframework.stereotype.Component;

@Component
public class CommonMapper {

    public static ResponseData successResponse(String message, Object result) {
        return ResponseData.builder()
                .code(200)
                .message(message)
                .result(result)
                .build();
    }
}
