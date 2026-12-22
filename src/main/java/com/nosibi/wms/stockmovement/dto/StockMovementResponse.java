package com.nosibi.wms.stockmovement.dto;

import com.nosibi.wms.stockmovement.MovementType;
import com.nosibi.wms.stockmovement.StockMovementStatus;
import lombok.AllArgsConstructor;
import lombok.Getter;

import java.time.LocalDateTime;

@Getter
@AllArgsConstructor
public class StockMovementResponse {
    private Long id;
    private Long warehouseId;
    private Long memberId;
    private StockMovementStatus stockMovementStatus;
    private LocalDateTime createdAt;
    private LocalDateTime completedAt;
    private MovementType movementType;
}
