package com.campus.lostandfound.api.validation;

import jakarta.validation.Constraint;
import jakarta.validation.Payload;

import java.lang.annotation.*;

@Documented
@Constraint(validatedBy = CustodyLockerValidator.class)
@Target({ElementType.FIELD, ElementType.PARAMETER})
@Retention(RetentionPolicy.RUNTIME)
public @interface ValidCustodyLocker {
    String message() default "Invalid custody locker format (expected LOCKER-XX or BIN-XX, e.g., LOCKER-E10)";
    Class<?>[] groups() default {};
    Class<? extends Payload>[] payload() default {};
}
