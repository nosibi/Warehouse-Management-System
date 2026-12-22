package com.nosibi.wms.stockmovement.dto;

import com.nosibi.wms.stockmovement.MovementType;
import lombok.Data;

import java.util.ArrayList;
import java.util.List;

@Data
public class StockMovementRequest {
    private Long warehouseId;
    private MovementType movementType;
    private List<StockMovementRequestItem> stockMovementRequestItems = new ArrayList<>();

    public StockMovementRequest(Long warehouseId, MovementType movementType) {
        this.warehouseId = warehouseId;
        this.movementType = movementType;
    }

    public void addItems(StockMovementRequestItem stockMovementRequestItem) {
        this.getStockMovementRequestItems().add(stockMovementRequestItem);
    }
}