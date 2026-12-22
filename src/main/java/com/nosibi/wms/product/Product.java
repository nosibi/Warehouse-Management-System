package com.nosibi.wms.product;

import com.nosibi.wms.common.BaseEntity;
import com.nosibi.wms.inventory.Inventory;
import com.nosibi.wms.product.dto.ProductRequest;
import com.nosibi.wms.product.dto.ProductResponse;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@NoArgsConstructor
@Getter
public class Product extends BaseEntity {
    @Id
    @GeneratedValue
    private Long id;

    @Column(nullable = false, unique = true)
    private String sku;

    private String name;

    private String unit;

    @Enumerated(EnumType.STRING)
    private ProductStatus status;

    @OneToMany(mappedBy = "product")
    private List<Inventory> inventories = new ArrayList<>();

    public Product(String sku, String name, String unit) {
        this.sku = sku;
        this.name = name;
        this.unit = unit;
        this.status = ProductStatus.ACTIVE;
        this.setCreatedAt(LocalDateTime.now());
    }

    public void updateProductInfo(ProductRequest updateRequest){
        this.sku = updateRequest.getSku();
        this.name = updateRequest.getName();
        this.unit = updateRequest.getUnit();
        this.setUpdatedAt(LocalDateTime.now());
    }

    public ProductResponse convert(){
        return new ProductResponse(this.id, this.sku, this.name, this.unit, this.status, this.getCreatedAt(), this.getUpdatedAt());
    }

    //Product 삭제시 Inventory 에도 영향이 가기 때문에 물리적 삭제가 아닌 논리 삭제로 변경
    public void softDelete(){
        this.status = ProductStatus.INACTIVE;
    }

    public void activate(){
        this.status = ProductStatus.ACTIVE;
    }
}
