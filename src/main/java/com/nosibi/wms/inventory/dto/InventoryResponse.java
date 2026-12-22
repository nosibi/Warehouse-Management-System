package com.nosibi.wms.inventory.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;

import java.time.LocalDateTime;

@Getter
@AllArgsConstructor
public class InventoryResponse {
    private Long id;
    private String productName;
    private String warehouseName;
    private int quantity;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}