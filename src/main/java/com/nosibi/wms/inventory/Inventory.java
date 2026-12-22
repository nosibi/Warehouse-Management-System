package com.nosibi.wms.inventory;

import com.nosibi.wms.common.BaseEntity;
import com.nosibi.wms.common.exception.InsufficientStockException;
import com.nosibi.wms.inventory.dto.InventoryResponse;
import com.nosibi.wms.product.Product;
import com.nosibi.wms.warehouse.Warehouse;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Entity
@Table(uniqueConstraints = {
        @UniqueConstraint(
                name = "uk_product_warehouse",
                columnNames = {"product_id", "warehouse_id"})
})
@NoArgsConstructor
@Getter
public class Inventory extends BaseEntity {
    @Id
    @GeneratedValue
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "product_id")
    private Product product;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "warehouse_id")
    private Warehouse warehouse;

    private int quantity;

    public Inventory(Product product, Warehouse warehouse, int quantity) {
        this.product = product;
        this.warehouse = warehouse;
        this.quantity = quantity;
        this.setCreatedAt(LocalDateTime.now());
    }

    public void increaseStockQuantity(int quantity) {
        if(quantity <= 0){
            throw new IllegalArgumentException("수량은 1이상이어야 합니다.");
        }
        this.quantity += quantity;
        this.setUpdatedAt(LocalDateTime.now());
    }

    public void decreaseStockQuantity(int quantity) {
        if(quantity <= 0){
            throw new IllegalArgumentException("수량은 1이상이어야 합니다.");
        }
        if(this.quantity < quantity) {
            throw new InsufficientStockException();
        }
        this.quantity -= quantity;
        this.setUpdatedAt(LocalDateTime.now());
    }

    public InventoryResponse convert(){
        return new InventoryResponse(this.id, this.product.getName(), this.warehouse.getName(), this.quantity,this.getCreatedAt(), this.getUpdatedAt());
    }
}
