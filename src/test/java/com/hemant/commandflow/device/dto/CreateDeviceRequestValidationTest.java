package com.hemant.commandflow.device.dto;

import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import jakarta.validation.ValidatorFactory;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class CreateDeviceRequestValidationTest {

    private static Validator validator;

    @BeforeAll
    static void setUpValidator() {
        ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
        validator = factory.getValidator();
    }

    @Test
    void validation_shouldFail_whenRequiredFieldsAreMissing() {
        CreateDeviceRequest request = new CreateDeviceRequest();

        Set<ConstraintViolation<CreateDeviceRequest>> violations = validator.validate(request);

        assertFalse(violations.isEmpty());
        assertTrue(violations.stream().anyMatch(v -> v.getPropertyPath().toString().equals("deviceId")));
        assertTrue(violations.stream().anyMatch(v -> v.getPropertyPath().toString().equals("deviceName")));
        assertTrue(violations.stream().anyMatch(v -> v.getPropertyPath().toString().equals("deviceType")));
        assertTrue(violations.stream().anyMatch(v -> v.getPropertyPath().toString().equals("firmwareVersion")));
        assertTrue(violations.stream().anyMatch(v -> v.getPropertyPath().toString().equals("ipAddress")));
    }
}
