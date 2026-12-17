package com.example.user.dto;

import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class RegisterRequestValidationTest {

    private static Validator validator;

    @BeforeAll
    static void setUpValidator() {
        validator = Validation.buildDefaultValidatorFactory().getValidator();
    }

    @Test
    void rejectsDigitsInNames() {
        RegisterRequest request = validRequest();
        request.setFirstName("Rahul2");
        request.setLastName("Sharma3");

        Set<ConstraintViolation<RegisterRequest>> violations = validator.validate(request);

        assertTrue(violations.stream().anyMatch(v -> v.getPropertyPath().toString().equals("firstName")));
        assertTrue(violations.stream().anyMatch(v -> v.getPropertyPath().toString().equals("lastName")));
    }

    @Test
    void acceptsUnicodeLettersAndNamePunctuation() {
        RegisterRequest request = validRequest();
        request.setFirstName("José");
        request.setLastName("D'Angelo");

        assertFalse(validator.validate(request).stream()
                .anyMatch(v -> v.getPropertyPath().toString().equals("firstName")
                        || v.getPropertyPath().toString().equals("lastName")));
    }

    private RegisterRequest validRequest() {
        RegisterRequest request = new RegisterRequest();
        request.setFirstName("Rahul");
        request.setLastName("Sharma");
        request.setEmail("rahul@example.com");
        request.setPassword("Secure123");
        request.setPhone("");
        return request;
    }
}
