package com.nosibi.wms.stockmovement.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class StockMovementRequestItem {
    @NotNull
    private Long productId;
    @Min(1)
    private int quantity;
}
