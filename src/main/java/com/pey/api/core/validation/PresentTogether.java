package com.pey.api.core.validation;

import jakarta.validation.Constraint;
import jakarta.validation.Payload;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

@Target(ElementType.TYPE)
@Retention(RetentionPolicy.RUNTIME)
@Constraint(validatedBy = PresentTogetherValidator.class)
public @interface PresentTogether {
    String[] fields();

    String message();

    Class<?>[] groups() default {};

    Class<? extends Payload>[] payload() default {};
}
