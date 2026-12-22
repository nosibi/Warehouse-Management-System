package com.nosibi.wms.service;

import com.nosibi.wms.common.exception.AccessDeniedException;
import com.nosibi.wms.inventory.InventoryService;
import com.nosibi.wms.member.MemberService;
import com.nosibi.wms.member.dto.MemberRequest;
import com.nosibi.wms.member.dto.MemberResponse;
import com.nosibi.wms.product.ProductService;
import com.nosibi.wms.product.dto.ProductRequest;
import com.nosibi.wms.product.dto.ProductResponse;
import com.nosibi.wms.stockmovement.MovementType;
import com.nosibi.wms.stockmovement.StockMovementService;
import com.nosibi.wms.stockmovement.dto.StockMovementRequest;
import com.nosibi.wms.stockmovement.dto.StockMovementRequestItem;
import com.nosibi.wms.stockmovement.dto.StockMovementResponse;
import com.nosibi.wms.warehouse.WarehouseService;
import com.nosibi.wms.warehouse.dto.WarehouseRequest;
import com.nosibi.wms.warehouse.dto.WarehouseResponse;
import lombok.RequiredArgsConstructor;
import org.assertj.core.api.Assertions;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.test.context.ActiveProfiles;

import java.util.List;

import static com.nosibi.wms.member.MemberRole.*;
import static com.nosibi.wms.warehouse.WarehouseStatus.*;
import static org.assertj.core.api.Assertions.*;

@SpringBootTest
@ActiveProfiles("test")
public class InventoryServiceTest {

    @Autowired
    private InventoryService inventoryService;
    @Autowired
    private MemberService memberService;
    @Autowired
    private WarehouseService warehouseService;
    @Autowired
    private ProductService productService;
    @Autowired
    private StockMovementService stockMovementService;

    private void authenticateAsAdmin(){
        authenticateAs("admin","ADMIN");
    }

    private void authenticateAsWarehouseManager(){
        authenticateAs("manager","WAREHOUSE_MANAGER");
    }

    private void authenticateAs(String username, String role){
        UsernamePasswordAuthenticationToken authentication =
                new UsernamePasswordAuthenticationToken(
                        username,null, List.of(
                        new SimpleGrantedAuthority("ROLE_"+role)));
        SecurityContextHolder.getContext().setAuthentication(authentication);
    }

    @RequiredArgsConstructor
    static class InboundFixture{

        private final MemberService memberService;
        private final WarehouseService warehouseService;
        private final ProductService productService;
        private final StockMovementService stockMovementService;

        Long adminId;
        Long warehouseId1;
        Long warehouseId2;
        Long productId;
        Long stockMovementId1;
        Long stockMovementId2;
        Long managerId1;
        Long managerId2;

        void registerInbound(){
            MemberResponse adminResponse = memberService.registerAdmin(new MemberRequest("admin", "1234", "관리자"));
            MemberResponse managerResponse1 = memberService.enrollMember(new MemberRequest("manager1", "1234", "창고 담당자1"));
            MemberResponse managerResponse2 = memberService.enrollMember(new MemberRequest("manager2", "1234", "창고 담당자2"));
            memberService.approveMember(managerResponse1.getId());
            memberService.approveMember(managerResponse2.getId());
            memberService.changeMemberRole(adminResponse.getId(), managerResponse1.getId(), WAREHOUSE_MANAGER);
            memberService.changeMemberRole(adminResponse.getId(), managerResponse2.getId(), WAREHOUSE_MANAGER);
            WarehouseResponse warehouseResponse1 = warehouseService.registerWarehouse(new WarehouseRequest("NYJ-1", "남양주 창고 1호", "경기도 남양주시 다산동", ACTIVE));
            WarehouseResponse warehouseResponse2 = warehouseService.registerWarehouse(new WarehouseRequest("NYJ-2", "남양주 창고 2호", "경기도 남양주시 별내동", ACTIVE));
            memberService.assignWarehouseManager(managerResponse1.getId(), warehouseResponse1.getId());
            memberService.assignWarehouseManager(managerResponse2.getId(), warehouseResponse2.getId());
            ProductResponse productResponse = productService.registerProduct(new ProductRequest("ELEC-1", "LAPTOP", "EA"));
            StockMovementRequest stockMovementRequest1 = new StockMovementRequest(warehouseResponse1.getId(), MovementType.INBOUND);
            stockMovementRequest1.addItems(new StockMovementRequestItem(productResponse.getId(), 3));
            StockMovementRequest stockMovementRequest2 = new StockMovementRequest(warehouseResponse2.getId(), MovementType.INBOUND);
            stockMovementRequest2.addItems(new StockMovementRequestItem(productResponse.getId(), 3));
            StockMovementResponse stockMovementResponse1 = stockMovementService.registerStockMovement(stockMovementRequest1, adminResponse.getId());
            StockMovementResponse stockMovementResponse2 = stockMovementService.registerStockMovement(stockMovementRequest2, adminResponse.getId());

            this.adminId = adminResponse.getId();
            this.warehouseId1 = warehouseResponse1.getId();
            this.warehouseId2 = warehouseResponse2.getId();
            this.productId = productResponse.getId();
            this.stockMovementId1 = stockMovementResponse1.getId();
            this.stockMovementId2 = stockMovementResponse2.getId();
            this.managerId1 = managerResponse1.getId();
            this.managerId2 = managerResponse2.getId();
        }
    }

    private InboundFixture processInbound(InboundFixture inboundFixture){
        authenticateAsWarehouseManager();
        stockMovementService.processStockMovement(inboundFixture.stockMovementId1, inboundFixture.managerId1);
        stockMovementService.processStockMovement(inboundFixture.stockMovementId2, inboundFixture.managerId2);
        return inboundFixture;
    }

    private InboundFixture prepareInboundFixture(){
        authenticateAsAdmin();
        InboundFixture inboundFixture = new InboundFixture(memberService, warehouseService, productService, stockMovementService);
        inboundFixture.registerInbound();
        return inboundFixture;
    }

    /* [1] 담당 창고와 미담당 창고에 동일한 상품 재고 조회 */
    @Test
    void findAccessibleInventory(){
        //given
        InboundFixture inboundFixture = processInbound(prepareInboundFixture());

        //when, then
        assertThat(inventoryService.findInventory(inboundFixture.managerId1, inboundFixture.productId, inboundFixture.warehouseId1).getQuantity()).isEqualTo(3);
        assertThatThrownBy(()-> inventoryService.findInventory(inboundFixture.managerId1, inboundFixture.productId, inboundFixture.warehouseId2)).isInstanceOf(AccessDeniedException.class);
    }
}
