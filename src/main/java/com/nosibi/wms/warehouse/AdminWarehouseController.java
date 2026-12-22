package com.nosibi.wms.warehouse;

import com.nosibi.wms.security.principal.MemberPrincipal;
import com.nosibi.wms.warehouse.dto.WarehouseRequest;
import com.nosibi.wms.warehouse.dto.WarehouseResponse;
import com.nosibi.wms.warehouse.dto.WarehouseUpdate;
import io.swagger.v3.oas.annotations.Operation;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/admin/warehouse")
@RequiredArgsConstructor
public class AdminWarehouseController {

    private final WarehouseService warehouseService;

    @GetMapping
    @Operation(summary = "창고 조회 API", description = "특정 창고를 조회하여 응답 DTO로 클라이언트에게 결과값을 제공")
    public ResponseEntity<WarehouseResponse> getWarehouse(@AuthenticationPrincipal MemberPrincipal memberPrincipal, @RequestParam Long warehouseId) {
        return ResponseEntity.status(HttpStatus.OK).body(warehouseService.findWarehouse(warehouseId, memberPrincipal.getId()));
    }

    @GetMapping("/all")
    @Operation(summary = "전체 창고 조회 API", description = "등록된 모든 창고를 조회하여 리스트 형태로 클라이언트에게 제공")
    public ResponseEntity<List<WarehouseResponse>> getAllWarehouse() {
        return ResponseEntity.status(HttpStatus.OK).body(warehouseService.findAllWarehouse());
    }

    @PostMapping
    @Operation(summary = "창고 등록 API")
    public ResponseEntity<WarehouseResponse> registerWarehouse(@RequestBody WarehouseRequest warehouseRequest){
        WarehouseResponse warehouseResponse = warehouseService.registerWarehouse(warehouseRequest);
        return ResponseEntity.status(HttpStatus.CREATED).body(warehouseResponse);
    }

    @PutMapping
    @Operation(summary = "창고 정보 수정 API", description = "입력한 내용에 대한 정보만 수정 후 반영")
    public ResponseEntity<Void> updateWarehouse(@AuthenticationPrincipal MemberPrincipal memberPrincipal, @RequestParam Long warehouseId, @RequestBody WarehouseUpdate updateRequest){
        warehouseService.updateWarehouse(memberPrincipal.getId(), updateRequest);
        return ResponseEntity.status(HttpStatus.NO_CONTENT).build();
    }
}
