package com.campus.lostandfound.item.validation;

import jakarta.validation.Constraint;
import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;
import jakarta.validation.Payload;

import java.lang.annotation.*;
import java.util.regex.Pattern;

@Documented
@Constraint(validatedBy = ValidCustodyLocker.Validator.class)
@Target({ElementType.FIELD, ElementType.PARAMETER})
@Retention(RetentionPolicy.RUNTIME)
public @interface ValidCustodyLocker {
    String message() default "Invalid custody locker format (expected LOCKER-XX or BIN-XX)";
    Class<?>[] groups() default {};
    Class<? extends Payload>[] payload() default {};

    class Validator implements ConstraintValidator<ValidCustodyLocker, String> {
        private static final Pattern PATTERN = Pattern.compile("^(LOCKER|BIN)-[A-Z0-9]{2,8}$");
        @Override
        public boolean isValid(String value, ConstraintValidatorContext context) {
            return value != null && PATTERN.matcher(value.trim().toUpperCase()).matches();
        }
    }
}
