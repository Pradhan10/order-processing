package com.ecommerce.orderprocessing.dto;

import org.junit.jupiter.api.Test;
import javax.validation.Validation;
import javax.validation.Validator;
import javax.validation.ValidatorFactory;
import javax.validation.ConstraintViolation;
import java.util.Set;
import java.util.List;
import java.util.ArrayList;

import static org.junit.jupiter.api.Assertions.*;

class CreateOrderRequestTest {

    private final ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
    private final Validator validator = factory.getValidator();

    @Test
    void shouldCreateValidOrderRequest() {
        CreateOrderItemRequest item = new CreateOrderItemRequest();
        item.setProductName("Laptop");
        item.setQuantity(1);
        item.setUnitPrice(999.99);
        
        List<CreateOrderItemRequest> items = new ArrayList<>();
        items.add(item);
        
        CreateOrderRequest request = new CreateOrderRequest();
        request.setCustomerName("John Doe");
        request.setCustomerEmail("john@example.com");
        request.setItems(items);
        
        Set<ConstraintViolation<CreateOrderRequest>> violations = validator.validate(request);
        assertTrue(violations.isEmpty());
    }

    @Test
    void shouldFailWhenCustomerNameIsNull() {
        CreateOrderItemRequest item = new CreateOrderItemRequest();
        item.setProductName("Laptop");
        item.setQuantity(1);
        item.setUnitPrice(999.99);
        
        List<CreateOrderItemRequest> items = new ArrayList<>();
        items.add(item);
        
        CreateOrderRequest request = new CreateOrderRequest();
        request.setCustomerEmail("john@example.com");
        request.setItems(items);
        
        Set<ConstraintViolation<CreateOrderRequest>> violations = validator.validate(request);
        assertFalse(violations.isEmpty());
    }

    @Test
    void shouldFailWhenCustomerEmailIsNull() {
        CreateOrderItemRequest item = new CreateOrderItemRequest();
        item.setProductName("Laptop");
        item.setQuantity(1);
        item.setUnitPrice(999.99);
        
        List<CreateOrderItemRequest> items = new ArrayList<>();
        items.add(item);
        
        CreateOrderRequest request = new CreateOrderRequest();
        request.setCustomerName("John Doe");
        request.setItems(items);
        
        Set<ConstraintViolation<CreateOrderRequest>> violations = validator.validate(request);
        assertFalse(violations.isEmpty());
    }

    @Test
    void shouldFailWhenCustomerEmailIsInvalid() {
        CreateOrderItemRequest item = new CreateOrderItemRequest();
        item.setProductName("Laptop");
        item.setQuantity(1);
        item.setUnitPrice(999.99);
        
        List<CreateOrderItemRequest> items = new ArrayList<>();
        items.add(item);
        
        CreateOrderRequest request = new CreateOrderRequest();
        request.setCustomerName("John Doe");
        request.setCustomerEmail("invalid-email");
        request.setItems(items);
        
        Set<ConstraintViolation<CreateOrderRequest>> violations = validator.validate(request);
        assertFalse(violations.isEmpty());
    }

    @Test
    void shouldFailWhenItemsIsNull() {
        CreateOrderRequest request = new CreateOrderRequest();
        request.setCustomerName("John Doe");
        request.setCustomerEmail("john@example.com");
        
        Set<ConstraintViolation<CreateOrderRequest>> violations = validator.validate(request);
        assertFalse(violations.isEmpty());
    }

    @Test
    void shouldFailWhenItemsIsEmpty() {
        CreateOrderRequest request = new CreateOrderRequest();
        request.setCustomerName("John Doe");
        request.setCustomerEmail("john@example.com");
        request.setItems(new ArrayList<>());
        
        Set<ConstraintViolation<CreateOrderRequest>> violations = validator.validate(request);
        assertFalse(violations.isEmpty());
    }
}
