package capstone.dhop.site.model.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum StudentGender {
    MALE("MALE", "Nam"),
    FEMALE("FEMALE", "Nữ"),
    BOTH("BOTH", "Cả Nam và Nữ");

    private final String code;
    private final String description;

    public static StudentGender fromCode(String code) {
        for (StudentGender gender : values()) {
            if (gender.code.equals(code)) {
                return gender;
            }
        }
        return null;
    }
}

