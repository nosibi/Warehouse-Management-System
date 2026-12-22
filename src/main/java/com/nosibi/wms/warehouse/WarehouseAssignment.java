package com.nosibi.wms.warehouse;

import com.nosibi.wms.common.BaseEntity;
import com.nosibi.wms.member.Member;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Entity
@Table(uniqueConstraints = {
        @UniqueConstraint(
                name = "uk_warehouse_member",
                columnNames = {"warehouse_id", "member_id"})
})
@NoArgsConstructor
@Getter
public class WarehouseAssignment extends BaseEntity {
    @Id
    @GeneratedValue
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "warehouse_id")
    private Warehouse warehouse;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "member_id")
    private Member member;

    @Enumerated(EnumType.STRING)
    private WarehouseAuthority authority;

    public WarehouseAssignment(Warehouse warehouse, Member member, WarehouseAuthority authority) {
        this.warehouse = warehouse;
        this.member = member;
        this.authority = authority;
        this.setCreatedAt(LocalDateTime.now());
    }

    public void grantAuthority(){
        this.authority = WarehouseAuthority.AUTHORIZED;
        this.setUpdatedAt(LocalDateTime.now());
    }

    public void revokeAuthority(){
        this.authority = WarehouseAuthority.UNAUTHORIZED;
        this.setUpdatedAt(LocalDateTime.now());
    }
}
