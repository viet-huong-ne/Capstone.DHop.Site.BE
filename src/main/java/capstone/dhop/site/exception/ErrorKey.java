package capstone.dhop.site.exception;

import java.lang.annotation.*;

@Target(ElementType.FIELD)
@Retention(RetentionPolicy.RUNTIME)
public @interface ErrorKey {
    Mapping[] value();

    @interface Mapping {
        Class<? extends Annotation> constraint();

        ErrorConstant error();
    }
}
