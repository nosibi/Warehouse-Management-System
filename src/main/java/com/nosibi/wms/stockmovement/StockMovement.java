package com.nosibi.wms.stockmovement;

import com.nosibi.wms.member.Member;
import com.nosibi.wms.product.Product;
import com.nosibi.wms.stockmovement.dto.StockMovementResponse;
import com.nosibi.wms.warehouse.Warehouse;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Getter
@NoArgsConstructor
public class StockMovement {
    @Id
    @GeneratedValue
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "warehouse_id")
    @NotNull
    private Warehouse warehouse;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "member_id")
    @NotNull
    private Member member;

    //영속성 전이 설정으로 StockMovement만 저장해도 StockMovementItems도 자동 저장
    @OneToMany(mappedBy = "stockMovement", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<StockMovementItem> stockMovementItems = new ArrayList<>();

    @Column(name = "status")
    @Enumerated(EnumType.STRING)
    private StockMovementStatus status;

    @Column(name = "created_at")
    private LocalDateTime createdAt;

    @Column(name = "completed_at")
    private LocalDateTime completedAt;

    @Column(name = "movement_type")
    @Enumerated(EnumType.STRING)
    private MovementType movementType;

    //연관관계 편의 메서드, StockMovementItem 관리의 책임은 StockMovement가 가진다
    public void addItem(Product product, int quantity) {
        StockMovementItem item = new StockMovementItem(product, quantity);
        stockMovementItems.add(item);
        item.assignedTo(this);
    }

    public void complete(){
        this.completedAt = LocalDateTime.now();
        this.status = StockMovementStatus.COMPLETED;
    }

    public void cancel(){
        this.completedAt = LocalDateTime.now();
        this.status = StockMovementStatus.CANCELLED;
    }

    public StockMovementResponse convert(){
        return new StockMovementResponse(
                this.id,
                this.warehouse.getId(),
                this.member.getId(),
                this.status,
                this.createdAt,
                this.completedAt,
                this.movementType);
    }

    public StockMovement(Warehouse warehouse, Member member, MovementType movementType) {
        this.warehouse = warehouse;
        this.member = member;
        this.movementType = movementType;
        this.createdAt = LocalDateTime.now();
        this.status = StockMovementStatus.PENDING;
    }

}