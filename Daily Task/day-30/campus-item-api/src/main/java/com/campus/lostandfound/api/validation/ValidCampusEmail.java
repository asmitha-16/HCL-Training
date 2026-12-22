package com.campus.lostandfound.api.validation;

import jakarta.validation.Constraint;
import jakarta.validation.Payload;

import java.lang.annotation.*;

@Documented
@Constraint(validatedBy = CampusEmailValidator.class)
@Target({ElementType.FIELD, ElementType.PARAMETER})
@Retention(RetentionPolicy.RUNTIME)
public @interface ValidCampusEmail {
    String message() default "Must be an official campus email address ending in @campus.edu or .campus.edu";
    Class<?>[] groups() default {};
    Class<? extends Payload>[] payload() default {};
}
