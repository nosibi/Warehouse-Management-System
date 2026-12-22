package com.nosibi.wms.warehouse;

import com.nosibi.wms.stockmovement.StockMovement;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface WarehouseRepository extends JpaRepository<Warehouse, Long> {
    //창고에 대한 권한이 있는지 확인 후 조회(WarehouseAssignment를 이용)
    @Query("""
            select w from Warehouse w join WarehouseAssignment wa on w.id = wa.warehouse.id
            where wa.warehouse.id = :warehouseId
            and wa.member.id = :memberId
            and wa.authority = com.nosibi.wms.warehouse.WarehouseAuthority.AUTHORIZED""")
    Optional<Warehouse> findAccessibleWarehouse(
            @Param("warehouseId")Long warehouseId,
            @Param("memberId")Long memberId);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select w from Warehouse as w where w.id = :id")
    Optional<Warehouse> findByIdForUpdate(@Param("id")Long id);

}
