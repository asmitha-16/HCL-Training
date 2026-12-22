package com.campus.lostandfound.api.validation;

import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;

import java.util.regex.Pattern;

public class CustodyLockerValidator implements ConstraintValidator<ValidCustodyLocker, String> {

    private static final Pattern LOCKER_PATTERN = Pattern.compile("^(LOCKER|BIN)-[A-Z0-9]{2,8}$");

    @Override
    public boolean isValid(String value, ConstraintValidatorContext context) {
        if (value == null || value.isBlank()) {
            return false;
        }
        return LOCKER_PATTERN.matcher(value.trim().toUpperCase()).matches();
    }
}
