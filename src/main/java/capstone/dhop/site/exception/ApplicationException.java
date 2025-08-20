package capstone.dhop.site.exception;

import lombok.Getter;

@Getter
public class ApplicationException extends RuntimeException {

    private final ErrorConstant errorConstant;

    public ApplicationException(final ErrorConstant errorConstant) {
        super(errorConstant.getMessage());
        this.errorConstant = errorConstant;
    }

    @Override
    public String toString() {
        return String.format(
                "ApplicationException{enum=%s, code=%d, message='%s', httpStatus=%s}",
                errorConstant.name(),
                errorConstant.getCode(),
                errorConstant.getMessage(),
                errorConstant.getStatus()
        );
    }

}
