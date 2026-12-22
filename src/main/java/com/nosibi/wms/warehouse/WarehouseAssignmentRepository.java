package com.nosibi.wms.warehouse;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface WarehouseAssignmentRepository extends JpaRepository<WarehouseAssignment, Long> {

    boolean existsByMemberIdAndAuthority(Long memberId, WarehouseAuthority authority);

    boolean existsByWarehouseIdAndMemberIdAndAuthority(Long warehouseId, Long memberId, WarehouseAuthority authority);

    Optional<List<WarehouseAssignment>> findByMemberIdAndAuthority(Long memberId, WarehouseAuthority authority);

    Optional<WarehouseAssignment> findByWarehouseIdAndMemberId(Long warehouseId, Long memberId);
}
