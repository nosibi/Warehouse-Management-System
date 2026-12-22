package com.nosibi.wms.stockmovement;

import com.nosibi.wms.product.Product;
import jakarta.persistence.*;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Entity
@NoArgsConstructor
@Getter
public class StockMovementItem {
    @Id
    @GeneratedValue
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "product_id")
    @NotNull
    private Product product;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "stock_movement_id")
    private StockMovement stockMovement;

    @Min(1)
    private int quantity;

    public StockMovementItem(Product product, int quantity) {
        this.product = product;
        this.quantity = quantity;
    }

    void assignedTo(StockMovement stockMovement) {
        this.stockMovement = stockMovement;
    }
}
