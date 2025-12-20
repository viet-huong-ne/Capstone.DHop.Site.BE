package capstone.dhop.site.model.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum JobPostStatus {
    OPEN("OPEN"),
    CLOSED("CLOSED"),
    CANCELLED("CANCELLED"), // Deprecated - dùng DELETED_BY_CUSTOMER thay thế
    DELETED_BY_CUSTOMER("DELETED_BY_CUSTOMER"), // Tin đăng bị khách hàng xóa/hủy
    EXPIRED("EXPIRED");

    private final String code;

    public static JobPostStatus fromCode(String code) {
        if (code == null) return null;
        for (JobPostStatus status : values()) {
            if (status.code.equalsIgnoreCase(code)) {
                return status;
            }
        }
        return null;
    }
}
