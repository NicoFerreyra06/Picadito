package com.nicoferreyra.picadito.common;

import jakarta.validation.Constraint;
import jakarta.validation.Payload;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

// Donde se puede pegar la etiqueta
@Target(ElementType.FIELD)
@Retention(RetentionPolicy.RUNTIME)
@Constraint(validatedBy = MaxBytesValidator.class)
public @interface MaxBytes {

    int value();
    String message() default "no puede tener más de {value} bytes";

    Class<?>[] groups() default {};
    Class<? extends Payload>[] payload() default {};

}
