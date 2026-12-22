package com.campus.lostandfound.api.validation;

import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;

public class CampusEmailValidator implements ConstraintValidator<ValidCampusEmail, String> {

    @Override
    public boolean isValid(String value, ConstraintValidatorContext context) {
        if (value == null || value.isBlank()) {
            return false;
        }
        String lower = value.trim().toLowerCase();
        return lower.contains("@") && (lower.endsWith("@campus.edu") || lower.endsWith(".campus.edu"));
    }
}
