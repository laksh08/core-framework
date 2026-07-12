package com.enterprise.framework.core.validation;

import jakarta.validation.Constraint;
import jakarta.validation.Payload;

import java.lang.annotation.Documented;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

@Documented
@Constraint(validatedBy = NoHtmlValidator.class)
@Target({ElementType.FIELD, ElementType.PARAMETER, ElementType.METHOD})
@Retention(RetentionPolicy.RUNTIME)
public @/**
 * Contract for NoHtml implementations.
 */
interface NoHtml {

    String message() default "HTML content is not allowed";

    Class<?>[] groups() default {};

    Class<? extends Payload>[] payload() default {};
}
