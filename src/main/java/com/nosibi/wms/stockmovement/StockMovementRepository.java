package com.nosibi.wms.stockmovement;

import com.nosibi.wms.stockmovement.dto.StockMovementHistory;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface StockMovementRepository extends JpaRepository<StockMovement, Long> {
    @Query("""
select new com.nosibi.wms.stockmovement.dto.StockMovementHistory(
sm.id, sm.status, sm.createdAt,sm.completedAt, p.name, sm.movementType, smi.quantity, m.name) from StockMovement sm
join sm.stockMovementItems smi join sm.member m join smi.product p
where sm.warehouse.id = :warehouseId order by sm.completedAt desc
""")
    List<StockMovementHistory> findStockMovementHistory(@Param("warehouseId")Long warehouseId);

    @Query("select s from StockMovement as s where s.member.id = :id")
    Optional<List<StockMovement>> findAllAccessibleStockMovement(@Param("id")Long id);

    @Query("select s from StockMovement as s")
    Optional<List<StockMovement>> findAllStockMovement();

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select s from StockMovement as s where s.id = :id")
    Optional<StockMovement> findByIdForUpdate(@Param("id")Long id);
}