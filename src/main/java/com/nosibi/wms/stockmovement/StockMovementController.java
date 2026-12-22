package com.nosibi.wms.stockmovement;

import com.nosibi.wms.security.principal.MemberPrincipal;
import com.nosibi.wms.stockmovement.dto.StockMovementHistory;
import com.nosibi.wms.stockmovement.dto.StockMovementRequest;
import com.nosibi.wms.stockmovement.dto.StockMovementResponse;
import io.swagger.v3.oas.annotations.Operation;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/stock-movement")
@RequiredArgsConstructor
public class StockMovementController {
    private final StockMovementService stockMovementService;

    @PostMapping
    @Operation(summary = "재고 입출고 등록 API", description = "창고 담당자에 한하여 입,출고 등록을 하고 응답 DTO를 결과로 반환받아 클라이언트에게 제공")
    public ResponseEntity<StockMovementResponse> enrollStockMovement(@AuthenticationPrincipal MemberPrincipal memberPrincipal, @RequestBody StockMovementRequest stockMovementRequest) {
        StockMovementResponse response = stockMovementService.registerStockMovement(stockMovementRequest, memberPrincipal.getId());
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @PutMapping("/process")
    @Operation(summary = "재고 입출고 처리 API", description = "창고 담당자에 한하여 입,출고을 처리하고 응답 DTO를 결과로 반환받아 클라이언트에게 제공")
    public ResponseEntity<StockMovementResponse> processStockMovement(@RequestParam Long stockMovementId, @AuthenticationPrincipal MemberPrincipal memberPrincipal) {
        StockMovementResponse response = stockMovementService.processStockMovement(stockMovementId, memberPrincipal.getId());
        return ResponseEntity.status(HttpStatus.OK).body(response);
    }

    @PutMapping("/cancel")
    @Operation(summary = "재고 입출고 취소 API", description = "창고 담당자에 한하여 입,출고을 취소하고 정상 처리일 경우 Http 응답")
    public ResponseEntity<Void> withdrawStockMovement(@RequestParam Long stockMovementId, @AuthenticationPrincipal MemberPrincipal memberPrincipal) {
        stockMovementService.cancelStockMovement(stockMovementId, memberPrincipal.getId());
        return ResponseEntity.status(HttpStatus.NO_CONTENT).build();
    }

    @GetMapping("/{stockMovementId}")
    @Operation(summary = "재고 입출고 조회 API", description = "관리자, 창고 담당자에 한하여 특정 id의 재고 이동을 조회하며 창고 담당자는 해당 창고에 대한 권한이 있어야 함")
    public ResponseEntity<StockMovementResponse> getStockMovement(@PathVariable Long stockMovementId, @AuthenticationPrincipal MemberPrincipal memberPrincipal) {
        StockMovementResponse response = stockMovementService.findStockMovement(stockMovementId, memberPrincipal.getId());
        return ResponseEntity.status(HttpStatus.OK).body(response);
    }

    @GetMapping
    @Operation(summary = "재고 전체 입출고 조회 API", description = "관리자의 경우 모든 창고의 입출고 내역을, 창고 관리자의 경우 권한이 부여된 창고의 입출고 내역을 전체 조회")
    public ResponseEntity<List<StockMovementResponse>> getStockMovements(@AuthenticationPrincipal MemberPrincipal memberPrincipal) {
        List<StockMovementResponse> responseList = stockMovementService.findAllStockMovement(memberPrincipal.getId());
        return ResponseEntity.status(HttpStatus.OK).body(responseList);
    }

    @GetMapping("/history/{warehouseId}")
    @Operation(summary = "특정 창고의 재고 입출고 이력 조회 API", description = "관리자, 창고 담당자에 한하여 특정 창고에 대한 입출고 이력을 조회하고 창고 담당자의 경우에는 해당 창고에 대한 권한이 있어야 함")
    public ResponseEntity<List<StockMovementHistory>> getStockMovementHistory(@PathVariable Long warehouseId, @AuthenticationPrincipal MemberPrincipal memberPrincipal) {
        List<StockMovementHistory> historyList = stockMovementService.findStockMovementHistory(warehouseId, memberPrincipal.getId());
        return ResponseEntity.status(HttpStatus.OK).body(historyList);
    }
}
