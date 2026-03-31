package com.ecommerce.orderprocessing.dto;

import org.junit.jupiter.api.Test;
import javax.validation.Validation;
import javax.validation.Validator;
import javax.validation.ValidatorFactory;
import javax.validation.ConstraintViolation;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

class UpdateOrderStatusRequestTest {

    private final ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
    private final Validator validator = factory.getValidator();

    @Test
    void shouldCreateValidUpdateStatusRequest() {
        UpdateOrderStatusRequest request = new UpdateOrderStatusRequest();
        request.setStatus("PROCESSING");
        
        Set<ConstraintViolation<UpdateOrderStatusRequest>> violations = validator.validate(request);
        assertTrue(violations.isEmpty());
    }

    @Test
    void shouldFailWhenStatusIsNull() {
        UpdateOrderStatusRequest request = new UpdateOrderStatusRequest();
        
        Set<ConstraintViolation<UpdateOrderStatusRequest>> violations = validator.validate(request);
        assertFalse(violations.isEmpty());
    }

    @Test
    void shouldFailWhenStatusIsBlank() {
        UpdateOrderStatusRequest request = new UpdateOrderStatusRequest();
        request.setStatus("   ");
        
        Set<ConstraintViolation<UpdateOrderStatusRequest>> violations = validator.validate(request);
        assertFalse(violations.isEmpty());
    }
}
