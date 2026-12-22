package com.nosibi.wms.inventory;

import com.nosibi.wms.inventory.dto.InventoryResponse;
import com.nosibi.wms.security.principal.MemberPrincipal;
import io.swagger.v3.oas.annotations.Operation;
import lombok.RequiredArgsConstructor;
import org.springdoc.core.annotations.ParameterObject;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/admin/inventory")
@RequiredArgsConstructor
public class AdminInventoryController {
    private final InventoryService inventoryService;

    @GetMapping
    @Operation(summary = "재고 조회 API", description = "로그인한 계정의 id와 상품 id, 창고 id의 조합으로 조회된 재고를 응답 DTO로 받아 클라이언트에게 제공")
    public ResponseEntity<InventoryResponse> getInventory(@AuthenticationPrincipal MemberPrincipal memberPrincipal, @RequestParam Long productId, @RequestParam Long warehouseId) {
        InventoryResponse response = inventoryService.findInventory(memberPrincipal.getId(), productId, warehouseId);
        return ResponseEntity.status(HttpStatus.OK).body(response);
    }

    @GetMapping("/list")
    @Operation(summary = "재고 리스트 조회 API", description = "관리자 계정으로 모든 창고의 모든 재고 현황을 조회하여 응답 DTO 페이지로 받아 클라이언트에게 반환")
    public ResponseEntity<Page<InventoryResponse>> getAccessibleInventory(@AuthenticationPrincipal MemberPrincipal memberPrincipal, @ParameterObject Pageable pageable) {
        Page<InventoryResponse> result = inventoryService.findAllInventory(pageable);
        return ResponseEntity.status(HttpStatus.OK).body(result);
    }
}
