package com.inventory.management.system.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ProductRequest {

    @NotBlank(message = "Product name is required")
    private String name;

    private String description;

    @Min(value = 0, message = "stockQuantity must be non-negative")
    private Integer stockQuantity = 0;

    @Min(value = 0, message = "lowStockThreshold must be non-negative")
    private Integer lowStockThreshold = 5;
}
