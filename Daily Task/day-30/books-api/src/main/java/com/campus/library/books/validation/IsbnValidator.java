package com.campus.library.books.validation;

import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;

public class IsbnValidator implements ConstraintValidator<ValidIsbn, String> {

    @Override
    public boolean isValid(String value, ConstraintValidatorContext context) {
        if (value == null || value.isBlank()) {
            return false;
        }
        String normalized = value.replaceAll("[-\\s]", "");
        if (normalized.matches("\\d{13}")) {
            return isValidIsbn13(normalized);
        }
        if (normalized.matches("\\d{9}[\\dXx]")) {
            return isValidIsbn10(normalized);
        }
        return false;
    }

    private boolean isValidIsbn13(String isbn) {
        int sum = 0;
        for (int i = 0; i < 12; i++) {
            int digit = isbn.charAt(i) - '0';
            sum += (i % 2 == 0) ? digit : digit * 3;
        }
        int check = (10 - (sum % 10)) % 10;
        return check == (isbn.charAt(12) - '0');
    }

    private boolean isValidIsbn10(String isbn) {
        int sum = 0;
        for (int i = 0; i < 9; i++) {
            sum += (10 - i) * (isbn.charAt(i) - '0');
        }
        char last = Character.toUpperCase(isbn.charAt(9));
        sum += (last == 'X') ? 10 : (last - '0');
        return sum % 11 == 0;
    }
}
