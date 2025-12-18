package capstone.dhop.site.model.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum JobApplicationStatus {
    APPLIED("APPLIED"),
    ACCEPTED("ACCEPTED"),
    REJECTED("REJECTED"),
    WITHDRAWN("WITHDRAWN");

    private final String code;

    public static JobApplicationStatus fromCode(String code) {
        if (code == null) return null;
        for (JobApplicationStatus status : values()) {
            if (status.code.equalsIgnoreCase(code)) {
                return status;
            }
        }
        return null;
    }
}


