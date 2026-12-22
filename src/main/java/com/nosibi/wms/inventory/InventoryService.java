package com.nosibi.wms.inventory;

import com.nosibi.wms.common.exception.AccessDeniedException;
import com.nosibi.wms.common.exception.NotFoundException;
import com.nosibi.wms.inventory.dto.InventoryResponse;
import com.nosibi.wms.member.Member;
import com.nosibi.wms.member.MemberRepository;
import com.nosibi.wms.member.MemberStatus;
import com.nosibi.wms.stockmovement.MovementType;
import com.nosibi.wms.stockmovement.StockMovement;
import com.nosibi.wms.warehouse.WarehouseAssignmentRepository;
import com.nosibi.wms.warehouse.WarehouseAuthority;
import com.nosibi.wms.warehouse.WarehouseService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional
public class InventoryService {

    private final InventoryRepository inventoryRepository;
    private final MemberRepository memberRepository;
    private final WarehouseAssignmentRepository warehouseAssignmentRepository;
    private final WarehouseService warehouseService;

    /**
     * StockMovementItem이 여러 개 예를 들어 A,B,C가 있을 수 있는데
     * 그 중 A,B는 정상적으로 반영이 되었는데 C가 재고가 없는데 출고가 발생하는 상황일 경우
     * Transactional로 인해 전체 롤백이 된다
     * 입출고의 경우를 나누어 재고량 반영
     * 입고 시 재고 정보가 없다면 새로 생성 후 반영
     * 출고 시 재고 정보가 없다면 출고 취소
     * @param stockMovement
     */
    public void applyStockMovement(StockMovement stockMovement) {
        MovementType movementType = stockMovement.getMovementType();

        stockMovement.getStockMovementItems().forEach(item -> {

            Inventory inventory;

            switch (movementType) {
                case INBOUND -> {
                    inventory = inventoryRepository.findByProductIdAndWarehouseId(
                            item.getProduct().getId(),
                            stockMovement.getWarehouse().getId())
                            .orElseGet(()
                                    -> inventoryRepository.save(new Inventory(item.getProduct(), stockMovement.getWarehouse(), 0)));
                    inventory.increaseStockQuantity(item.getQuantity());
                }
                case OUTBOUND -> {
                    inventory = inventoryRepository.findByProductIdAndWarehouseId(
                            item.getProduct().getId(),
                            stockMovement.getWarehouse().getId())
                            .orElseThrow(()
                                    ->new NotFoundException("재고를 찾을 수 없습니다. productId = " + item.getProduct().getId() + ", warehouseId = " + stockMovement.getWarehouse().getId()));
                    inventory.decreaseStockQuantity(item.getQuantity());
                }
            }
        }); 
    }

    @PreAuthorize("hasAnyRole('ADMIN','WAREHOUSE_MANAGER')")
    public InventoryResponse findInventory(Long memberId, Long productId, Long warehouseId) {
        Member member = memberRepository.findById(memberId).orElseThrow(() -> new NotFoundException("사용자를 찾을 수 없습니다."));
        if(member.getStatus() == MemberStatus.PENDING){
            throw new AccessDeniedException("승인되지 않은 계정입니다.");
        }
        switch (member.getRole()) {
            case ADMIN -> {
                return inventoryRepository.findByProductIdAndWarehouseId(productId, warehouseId)
                        .orElseThrow(()-> new NotFoundException("재고를 찾을 수 없습니다. productId = " + productId)).convert();
            }
            case WAREHOUSE_MANAGER -> {
                if(!warehouseAssignmentRepository.existsByWarehouseIdAndMemberIdAndAuthority(warehouseId,memberId, WarehouseAuthority.AUTHORIZED)){
                    throw new AccessDeniedException("접근 권한이 없습니다.");
                }else {
                    return inventoryRepository.findByProductIdAndWarehouseId(productId, warehouseId)
                            .orElseThrow(()-> new NotFoundException("재고를 찾을 수 없습니다. productId = " + productId)).convert();
                }
            }
            case USER -> {
                throw new AccessDeniedException("접근 권한이 없습니다.");
            }
        }
        return null;
    }

    @PreAuthorize("hasRole('WAREHOUSE_MANAGER')")
    public Page<InventoryResponse> findInventoryList(Long memberId, Pageable pageable) {
        return inventoryRepository.findAccessibleInventory(memberId, pageable)
                .map(Inventory::convert);
    }

    @PreAuthorize("hasRole('ADMIN')")
    public Page<InventoryResponse> findAllInventory(Pageable pageable) {
        return inventoryRepository.findAll(pageable).map(Inventory::convert);
    }

}
