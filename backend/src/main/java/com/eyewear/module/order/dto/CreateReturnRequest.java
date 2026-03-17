package com.eyewear.module.order.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class CreateReturnRequest {
    @NotBlank private String reason;
    private String description;
}

