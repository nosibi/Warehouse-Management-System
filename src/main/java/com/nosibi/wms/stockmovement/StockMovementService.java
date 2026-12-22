package com.nosibi.wms.stockmovement;

import com.nosibi.wms.common.exception.AccessDeniedException;
import com.nosibi.wms.common.exception.NotFoundException;
import com.nosibi.wms.inventory.InventoryService;
import com.nosibi.wms.member.Member;
import com.nosibi.wms.member.MemberRepository;
import com.nosibi.wms.member.MemberStatus;
import com.nosibi.wms.product.Product;
import com.nosibi.wms.product.ProductRepository;
import com.nosibi.wms.product.ProductStatus;
import com.nosibi.wms.stockmovement.dto.StockMovementHistory;
import com.nosibi.wms.stockmovement.dto.StockMovementRequest;
import com.nosibi.wms.stockmovement.dto.StockMovementRequestItem;
import com.nosibi.wms.stockmovement.dto.StockMovementResponse;
import com.nosibi.wms.warehouse.*;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Transactional;
import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional
public class StockMovementService {

    private final StockMovementRepository stockMovementRepository;
    private final WarehouseRepository warehouseRepository;
    private final MemberRepository memberRepository;
    private final ProductRepository productRepository;
    private final InventoryService inventoryService;
    private final WarehouseAssignmentRepository warehouseAssignmentRepository;

    //입출고 내역 조회
    @PreAuthorize("hasAnyRole('ADMIN','WAREHOUSE_MANAGER')")
    public List<StockMovementHistory> findStockMovementHistory(Long warehouseId, Long memberId) {
        validateWarehouseAccess(warehouseId, memberId);
        return stockMovementRepository.findStockMovementHistory(warehouseId);
    }

    @PreAuthorize("hasAnyRole('ADMIN','WAREHOUSE_MANAGER')")
    public StockMovementResponse findStockMovement(Long stockMovementId, Long memberId) {
        StockMovement stockMovement = stockMovementRepository.findById(stockMovementId).orElseThrow(() -> new NotFoundException("재고이동을 찾을 수 없습니다. id = " + stockMovementId));
        validateWarehouseAccess(stockMovement.getWarehouse().getId(),memberId);
        return stockMovement.convert();
    }

    @PreAuthorize("hasAnyRole('ADMIN','WAREHOUSE_MANAGER')")
    public List<StockMovementResponse> findAllStockMovement(Long memberId){
        List<StockMovement> stockMovements = new ArrayList<>();
        Member member = memberRepository.findById(memberId).orElseThrow(() -> new NotFoundException("사용자를 찾을 수 없습니다. id = " + memberId));
        if(member.getStatus() != MemberStatus.APPROVED){
            throw new AccessDeniedException("승인된 계정만 이용할 수 있습니다.");
        }
        switch (member.getRole()) {
            case ADMIN -> {
                stockMovements = stockMovementRepository.findAllStockMovement().orElseThrow(()->new NotFoundException("입출고 내역을 찾을 수 없습니다."));
            }
            case WAREHOUSE_MANAGER -> {
                stockMovements = stockMovementRepository.findAllAccessibleStockMovement(memberId).orElseThrow(()->new NotFoundException("입출고 내역을 찾을 수 없습니다."));
            }
        }
        List<StockMovementResponse> responseList =  new ArrayList<>();
        for (StockMovement stockMovement : stockMovements) {
            responseList.add(stockMovement.convert());
        }
        return responseList;
    }

    //입출고 등록은 관리자가 담당
    @PreAuthorize("hasRole('ADMIN')")
    public StockMovementResponse registerStockMovement(StockMovementRequest createRequest, Long memberId){
        Warehouse warehouse = warehouseRepository.findById(createRequest.getWarehouseId()).orElseThrow(()->new NotFoundException("창고를 찾을 수 없습니다. id = " + createRequest.getWarehouseId()));
        validateWarehouseActive(warehouse);
        Member member = memberRepository.findById(memberId).orElseThrow(()->new NotFoundException("사용자를 찾을 수 없습니다. id = " + memberId));

        StockMovement stockMovement = new StockMovement(warehouse, member, createRequest.getMovementType());

        for(StockMovementRequestItem item : createRequest.getStockMovementRequestItems()){
            Product product = validateProductActive(item.getProductId());
            stockMovement.addItem(product, item.getQuantity());
        }
        StockMovement savedStockMovement = stockMovementRepository.save(stockMovement);
        return savedStockMovement.convert();
    }

    //입출고 처리는 창고 담당자가 담당
    @Transactional(isolation = Isolation.READ_COMMITTED)
    @PreAuthorize("hasRole('WAREHOUSE_MANAGER')")
    public StockMovementResponse processStockMovement(Long stockMovementId, Long memberId){
        StockMovement stockMovement = stockMovementRepository.findByIdForUpdate(stockMovementId).orElseThrow(()->new NotFoundException("재고이동을 찾을 수 없습니다. id = " + stockMovementId));
        Long warehouseId = stockMovement.getWarehouse().getId();
        Warehouse warehouse = warehouseRepository.findByIdForUpdate(warehouseId).orElseThrow(()-> new NotFoundException("창고를 찾을 수 없습니다. id = " + warehouseId));
        validateWarehouseAccess(warehouseId, memberId);
        if(stockMovement.getStatus() != StockMovementStatus.PENDING){
            throw new IllegalStateException("처리할 수 없는 상태입니다.");
        }
        validateWarehouseActive(warehouse);
        inventoryService.applyStockMovement(stockMovement);
        stockMovement.complete();
        return stockMovement.convert();
    }

    //등록된 입출고 취소
    @PreAuthorize("hasRole('ADMIN')")
    public void cancelStockMovement(Long stockMovementId, Long memberId){
        StockMovement stockMovement = stockMovementRepository.findByIdForUpdate(stockMovementId).orElseThrow(() -> new NotFoundException("재고이동을 찾을 수 없습니다. id = " + stockMovementId));
        switch (stockMovement.getStatus()) {
            case COMPLETED -> throw new IllegalStateException("이미 입출고 처리가 완료되어 취소할 수 없습니다.");
            case CANCELLED -> throw new IllegalStateException("이미 취소 되었습니다.");
        }
        stockMovement.cancel();
    }

    private void validateWarehouseAccess(Long warehouseId, Long memberId){
        Member member = memberRepository.findById(memberId)
                .orElseThrow(() -> new NotFoundException("사용자를 찾을 수 없습니다."));

        if(member.getStatus() != MemberStatus.APPROVED){
            throw new AccessDeniedException("승인되지 않은 계정입니다.");
        }

        switch (member.getRole()) {
            case ADMIN -> {
                // 모든 창고 접근 가능
            }
            case WAREHOUSE_MANAGER -> {
                boolean hasAuthority =
                        warehouseAssignmentRepository.existsByWarehouseIdAndMemberIdAndAuthority(
                                warehouseId, memberId, WarehouseAuthority.AUTHORIZED);

                if (!hasAuthority) {
                    throw new AccessDeniedException("창고 접근 권한이 없습니다.");
                }
            }
            case USER -> throw new AccessDeniedException("창고 접근 권한이 없습니다.");
        }
    }

    private void validateWarehouseActive(Warehouse warehouse){
        if(warehouse.getStatus() != WarehouseStatus.ACTIVE){
            throw new AccessDeniedException("운영이 중단된 창고입니다. 창고 코드 = " + warehouse.getCode() + " 창고명 = " + warehouse.getName() + " 창고 주소 = " + warehouse.getAddress());
        }
    }

    private Product validateProductActive(Long productId){
        Product product = productRepository.findById(productId).orElseThrow(() -> new NotFoundException("상품을 찾을 수 없습니다. id = " + productId));
        if(product.getStatus() != ProductStatus.ACTIVE){
            throw new AccessDeniedException("삭제된 상품입니다. id = " +  productId);
        }
        return product;
    }
}