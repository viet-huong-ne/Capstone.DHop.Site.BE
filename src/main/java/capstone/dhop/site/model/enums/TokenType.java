package capstone.dhop.site.model.enums;

import capstone.dhop.site.constant.ApplicationConstant.TokenConstant;
import lombok.Getter;

@Getter
public enum TokenType {
    ACCESS(TokenConstant.ACCESS_TOKEN_TYPE),
    REFRESH(TokenConstant.REFRESH_TOKEN_TYPE);

    private final String value;

    TokenType(String value) {
        this.value = value;
    }
}