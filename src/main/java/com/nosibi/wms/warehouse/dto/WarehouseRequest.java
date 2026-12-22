package com.nosibi.wms.warehouse.dto;

import com.nosibi.wms.warehouse.WarehouseStatus;
import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class WarehouseRequest {
    @NotBlank
    private String code;
    @NotBlank
    private String name;
    @NotBlank
    private String address;
    @NotBlank
    private WarehouseStatus status;
}