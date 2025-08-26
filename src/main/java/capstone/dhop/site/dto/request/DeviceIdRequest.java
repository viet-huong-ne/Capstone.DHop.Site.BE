package capstone.dhop.site.dto.request;

import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
public class DeviceIdRequest {
    private String deviceId;
}
