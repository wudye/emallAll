package com.mwu.one.framework.common.validation;

import jakarta.validation.Constraint;

import java.lang.annotation.*;

@Target({
        ElementType.METHOD,
        ElementType.FIELD,
        ElementType.ANNOTATION_TYPE,
        ElementType.CONSTRUCTOR,
        ElementType.PARAMETER,
        ElementType.TYPE_USE
})
@Documented
@Retention(RetentionPolicy.RUNTIME)
@Constraint(
        validatedBy = MobileValidator.class
)
public @interface Mobile {

    String message() default "mobile format is incorrect";

    Class<?>[] groups() default {};

    Class<?>[] payload() default {};
}
