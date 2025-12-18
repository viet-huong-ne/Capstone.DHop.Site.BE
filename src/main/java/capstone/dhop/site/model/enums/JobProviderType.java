package capstone.dhop.site.model.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum JobProviderType {
    DANCER("DANCER"),
    CHOREOGRAPHER("CHOREOGRAPHER");

    private final String code;

    public static JobProviderType fromCode(String code) {
        if (code == null) return null;
        for (JobProviderType type : values()) {
            if (type.code.equalsIgnoreCase(code)) {
                return type;
            }
        }
        return null;
    }
}


