package capstone.dhop.site.model.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum LocationOption {
    CUSTOMER_INPUT("CUSTOMER_INPUT", "Khách hàng tự ghi địa điểm"),
    CHOREOGRAPHER_RENT("CHOREOGRAPHER_RENT", "Nhờ biên đạo thuê giúp");

    private final String code;
    private final String description;

    public static LocationOption fromCode(String code) {
        for (LocationOption option : values()) {
            if (option.code.equals(code)) {
                return option;
            }
        }
        return null;
    }
}

