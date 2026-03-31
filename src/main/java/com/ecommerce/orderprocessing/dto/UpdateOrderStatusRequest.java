package com.ecommerce.orderprocessing.dto;

import javax.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class UpdateOrderStatusRequest {
    
    @NotBlank(message = "Status is required")
    private String status;
}
