package com.nosibi.wms.warehouse;

import com.nosibi.wms.common.BaseEntity;
import com.nosibi.wms.inventory.Inventory;
import com.nosibi.wms.stockmovement.StockMovement;
import com.nosibi.wms.warehouse.dto.WarehouseRequest;
import com.nosibi.wms.warehouse.dto.WarehouseResponse;
import com.nosibi.wms.warehouse.dto.WarehouseUpdate;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@NoArgsConstructor
@Getter
public class Warehouse extends BaseEntity {
    @Id
    @GeneratedValue
    private Long id;

    @Column(unique = true)
    private String code;

    private String name;

    private String address;

    @Enumerated(EnumType.STRING)
    private WarehouseStatus status;

    @OneToMany(mappedBy = "warehouse")
    private List<StockMovement> stockMovements = new ArrayList<>();

    @OneToMany(mappedBy = "warehouse")
    private List<WarehouseAssignment> warehouseAssignments = new ArrayList<>();

    @OneToMany(mappedBy = "warehouse")
    private List<Inventory> inventories = new ArrayList<>();

    public Warehouse(String code, String name, String address, WarehouseStatus status) {
        this.code = code;
        this.name = name;
        this.address = address;
        this.status = status;
        this.setCreatedAt(LocalDateTime.now());
    }

    public void updateWarehouseInfo(WarehouseUpdate updateRequest){
        if(updateRequest.getCode() != null){
            this.code = updateRequest.getCode();
        }
        if(updateRequest.getName() != null){
            this.name = updateRequest.getName();
        }
        if(updateRequest.getStatus() != null){
            this.status = updateRequest.getStatus();
        }
        if(updateRequest.getAddress() != null){
            this.address = updateRequest.getAddress();
        }
        this.setUpdatedAt(LocalDateTime.now());
    }

    public void activate(){
        this.status = WarehouseStatus.ACTIVE;
    }

    public void softDelete(){
        this.status = WarehouseStatus.INACTIVE;
    }

    public WarehouseResponse convert(){
        return new WarehouseResponse(
                this.getId(),
                this.getCode(),
                this.getName(),
                this.getAddress(),
                this.getStatus(),
                this.getCreatedAt(),
                this.getUpdatedAt());

    }
}