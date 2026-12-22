package com.nosibi.wms.inventory;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface InventoryRepository extends JpaRepository<Inventory, Long> {
    Optional<Inventory> findByProductIdAndWarehouseId(Long productId, Long warehouseId);

    @Query("""
            select i from Inventory i join WarehouseAssignment wa
                        on wa.warehouse = i.warehouse
                        where wa.member.id = :memberId and wa.authority = com.nosibi.wms.warehouse.WarehouseAuthority.AUTHORIZED""")
    Page<Inventory> findAccessibleInventory(@Param("memberId") Long memberId, Pageable pageable);

    List<Inventory> findAllByProductId(Long productId);
}