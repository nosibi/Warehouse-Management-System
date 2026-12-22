package com.nosibi.wms.stockmovement.dto;

import com.nosibi.wms.stockmovement.MovementType;
import com.nosibi.wms.stockmovement.StockMovementStatus;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.Getter;

import java.time.LocalDateTime;

@Getter
@AllArgsConstructor
public class StockMovementHistory {
    private Long stockMovementId;
    private StockMovementStatus stockMovementStatus;
    private LocalDateTime enrolledAt;
    private LocalDateTime completedAt;
    private String productName;
    private MovementType movementType;
    private int quantity;
    private String memberName;

    @Override
    public String toString() {
        return "StockMovementHistory{" +
                "completedAt=" + completedAt +
                ", productName='" + productName + '\'' +
                ", movementType=" + movementType +
                ", quantity=" + quantity +
                ", memberName='" + memberName + '\'' +
                '}';
    }
}