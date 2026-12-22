package com.nosibi.wms.warehouse;

import com.nosibi.wms.security.principal.MemberPrincipal;
import com.nosibi.wms.warehouse.dto.WarehouseResponse;
import io.swagger.v3.oas.annotations.Operation;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/warehouse")
@RequiredArgsConstructor
public class WarehouseController {
    private final WarehouseService warehouseService;

    @GetMapping("/{warehouseId}")
    @Operation(summary = "창고 조회 API", description = "로그인 한 사용자의 id와 창고 id를 통해 권한이 있는 창고일 경우 반환하여 클라이언트가 조회 가능")
    public ResponseEntity<WarehouseResponse> getWarehouse(@PathVariable Long warehouseId, @AuthenticationPrincipal MemberPrincipal memberPrincipal) {
        return ResponseEntity.status(HttpStatus.OK).body(warehouseService.findWarehouse(warehouseId, memberPrincipal.getId()));
    }

    @GetMapping
    @Operation(summary = "창고 관리자의 창고 리스트 조회 API")
    public ResponseEntity<List<WarehouseResponse>> getAllAuthorizedWarehouses(@AuthenticationPrincipal MemberPrincipal memberPrincipal) {
        return ResponseEntity.status(HttpStatus.OK).body(warehouseService.findAllAuthorizedWarehouse(memberPrincipal.getId()));
    }
}
