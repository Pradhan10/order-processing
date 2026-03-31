package com.ecommerce.orderprocessing.dto;

import org.junit.jupiter.api.Test;
import javax.validation.Validation;
import javax.validation.Validator;
import javax.validation.ValidatorFactory;
import javax.validation.ConstraintViolation;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

class CreateOrderItemRequestTest {

    private final ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
    private final Validator validator = factory.getValidator();

    @Test
    void shouldCreateValidOrderItemRequest() {
        CreateOrderItemRequest item = new CreateOrderItemRequest();
        item.setProductName("Laptop");
        item.setQuantity(2);
        item.setUnitPrice(999.99);
        
        Set<ConstraintViolation<CreateOrderItemRequest>> violations = validator.validate(item);
        assertTrue(violations.isEmpty());
    }

    @Test
    void shouldFailWhenProductNameIsNull() {
        CreateOrderItemRequest item = new CreateOrderItemRequest();
        item.setQuantity(2);
        item.setUnitPrice(999.99);
        
        Set<ConstraintViolation<CreateOrderItemRequest>> violations = validator.validate(item);
        assertFalse(violations.isEmpty());
    }

    @Test
    void shouldFailWhenProductNameIsBlank() {
        CreateOrderItemRequest item = new CreateOrderItemRequest();
        item.setProductName("   ");
        item.setQuantity(2);
        item.setUnitPrice(999.99);
        
        Set<ConstraintViolation<CreateOrderItemRequest>> violations = validator.validate(item);
        assertFalse(violations.isEmpty());
    }

    @Test
    void shouldFailWhenQuantityIsNull() {
        CreateOrderItemRequest item = new CreateOrderItemRequest();
        item.setProductName("Laptop");
        item.setUnitPrice(999.99);
        
        Set<ConstraintViolation<CreateOrderItemRequest>> violations = validator.validate(item);
        assertFalse(violations.isEmpty());
    }

    @Test
    void shouldFailWhenQuantityIsZero() {
        CreateOrderItemRequest item = new CreateOrderItemRequest();
        item.setProductName("Laptop");
        item.setQuantity(0);
        item.setUnitPrice(999.99);
        
        Set<ConstraintViolation<CreateOrderItemRequest>> violations = validator.validate(item);
        assertFalse(violations.isEmpty());
    }

    @Test
    void shouldFailWhenQuantityIsNegative() {
        CreateOrderItemRequest item = new CreateOrderItemRequest();
        item.setProductName("Laptop");
        item.setQuantity(-5);
        item.setUnitPrice(999.99);
        
        Set<ConstraintViolation<CreateOrderItemRequest>> violations = validator.validate(item);
        assertFalse(violations.isEmpty());
    }

    @Test
    void shouldFailWhenUnitPriceIsNull() {
        CreateOrderItemRequest item = new CreateOrderItemRequest();
        item.setProductName("Laptop");
        item.setQuantity(2);
        
        Set<ConstraintViolation<CreateOrderItemRequest>> violations = validator.validate(item);
        assertFalse(violations.isEmpty());
    }

    @Test
    void shouldFailWhenUnitPriceIsNegative() {
        CreateOrderItemRequest item = new CreateOrderItemRequest();
        item.setProductName("Laptop");
        item.setQuantity(2);
        item.setUnitPrice(-100.0);
        
        Set<ConstraintViolation<CreateOrderItemRequest>> violations = validator.validate(item);
        assertFalse(violations.isEmpty());
    }

    @Test
    void shouldFailWhenUnitPriceIsZero() {
        CreateOrderItemRequest item = new CreateOrderItemRequest();
        item.setProductName("Laptop");
        item.setQuantity(2);
        item.setUnitPrice(0.0);
        
        Set<ConstraintViolation<CreateOrderItemRequest>> violations = validator.validate(item);
        assertFalse(violations.isEmpty());
    }
}
