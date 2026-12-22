package com.nosibi.wms.product.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class ProductRequest {
    @NotBlank
    private String sku;
    @NotBlank
    private String name;
    @NotBlank
    private String unit;
}