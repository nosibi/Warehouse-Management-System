package com.nosibi.wms.service;

import com.nosibi.wms.common.exception.InsufficientStockException;
import com.nosibi.wms.common.exception.NotFoundException;
import com.nosibi.wms.inventory.InventoryRepository;
import com.nosibi.wms.inventory.InventoryService;
import com.nosibi.wms.inventory.dto.InventoryResponse;
import com.nosibi.wms.member.MemberRepository;
import com.nosibi.wms.member.MemberService;
import com.nosibi.wms.member.dto.MemberRequest;
import com.nosibi.wms.member.dto.MemberResponse;
import com.nosibi.wms.product.ProductRepository;
import com.nosibi.wms.product.ProductService;
import com.nosibi.wms.product.dto.ProductRequest;
import com.nosibi.wms.product.dto.ProductResponse;
import com.nosibi.wms.stockmovement.StockMovementItemRepository;
import com.nosibi.wms.stockmovement.StockMovementRepository;
import com.nosibi.wms.stockmovement.StockMovementService;
import com.nosibi.wms.stockmovement.StockMovementStatus;
import com.nosibi.wms.stockmovement.dto.StockMovementRequest;
import com.nosibi.wms.stockmovement.dto.StockMovementRequestItem;
import com.nosibi.wms.stockmovement.dto.StockMovementResponse;
import com.nosibi.wms.warehouse.WarehouseAssignmentRepository;
import com.nosibi.wms.warehouse.WarehouseRepository;
import com.nosibi.wms.warehouse.WarehouseService;
import com.nosibi.wms.warehouse.WarehouseStatus;
import com.nosibi.wms.warehouse.dto.WarehouseRequest;
import com.nosibi.wms.warehouse.dto.WarehouseResponse;
import lombok.extern.slf4j.Slf4j;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.test.context.ActiveProfiles;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static com.nosibi.wms.member.MemberRole.*;
import static com.nosibi.wms.stockmovement.MovementType.*;
import static com.nosibi.wms.stockmovement.StockMovementStatus.*;
import static org.assertj.core.api.Assertions.*;

@SpringBootTest
@ActiveProfiles("test")
@Slf4j
class StockMovementServiceTest {

    @Autowired
    private StockMovementService stockMovementService;
    @Autowired
    private StockMovementRepository stockMovementRepository;
    @Autowired
    private WarehouseService warehouseService;
    @Autowired
    private MemberService memberService;
    @Autowired
    private ProductService productService;
    @Autowired
    private InventoryService inventoryService;
    @Autowired
    private ProductRepository productRepository;
    @Autowired
    private WarehouseRepository warehouseRepository;
    @Autowired
    private MemberRepository memberRepository;
    @Autowired
    private WarehouseAssignmentRepository warehouseAssignmentRepository;
    @Autowired
    private StockMovementItemRepository stockMovementItemRepository;
    @Autowired
    private InventoryRepository inventoryRepository;

    @AfterEach
    void afterEach() {
        warehouseAssignmentRepository.deleteAll();
        inventoryRepository.deleteAll();
        stockMovementItemRepository.deleteAll();
        stockMovementRepository.deleteAll();
        warehouseRepository.deleteAll();
        memberRepository.deleteAll();
        productRepository.deleteAll();
    }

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

    Map<String,Long> registerInboundStockMovement() {
        authenticateAsAdmin();
        ProductResponse productResponse = productService.registerProduct(new ProductRequest("ELEC-1", "Laptop", "개"));
        MemberResponse adminResponse = memberService.registerAdmin(new MemberRequest("admin", "1234", "관리자"));
        MemberResponse managerResponse = memberService.enrollMember(new MemberRequest("manager","1234","창고 담당자"));
        WarehouseResponse warehouseResponse = warehouseService.registerWarehouse(new WarehouseRequest("NYJ-1","WarehouseNYJ", "Gyeonggi-Namyangju-si", WarehouseStatus.ACTIVE));
        memberService.approveMember(managerResponse.getId());
        memberService.changeMemberRole(adminResponse.getId(),managerResponse.getId(), WAREHOUSE_MANAGER);
        memberService.assignWarehouseManager(managerResponse.getId(),warehouseResponse.getId());
        StockMovementRequest stockMovementRequest = new StockMovementRequest(warehouseResponse.getId(), INBOUND);
        stockMovementRequest.addItems(new StockMovementRequestItem(productResponse.getId(),3));
        StockMovementResponse stockMovementResponse = stockMovementService.registerStockMovement(stockMovementRequest, managerResponse.getId());

        Map<String,Long> map = new HashMap<>();
        
        map.put("stockMovementId",stockMovementResponse.getId());
        map.put("managerId", managerResponse.getId());
        map.put("productId",productResponse.getId());
        map.put("warehouseId",warehouseResponse.getId());

        return map;
    }

    Map<String,Long> registerOutboundStockMovement() {
        authenticateAsAdmin();
        ProductResponse productResponse = productService.registerProduct(new ProductRequest("ELEC-1", "Laptop", "개"));
        MemberResponse adminResponse = memberService.registerAdmin(new MemberRequest("admin", "1234", "관리자"));
        MemberResponse managerResponse = memberService.enrollMember(new MemberRequest("manager","1234","창고 담당자"));
        WarehouseResponse warehouseResponse = warehouseService.registerWarehouse(new WarehouseRequest("NYJ-1","WarehouseNYJ", "Gyeonggi-Namyangju-si", WarehouseStatus.ACTIVE));
        memberService.approveMember(managerResponse.getId());
        memberService.changeMemberRole(adminResponse.getId(),managerResponse.getId(), WAREHOUSE_MANAGER);
        memberService.assignWarehouseManager(managerResponse.getId(),warehouseResponse.getId());
        StockMovementRequest stockMovementRequest = new StockMovementRequest(warehouseResponse.getId(), OUTBOUND);
        stockMovementRequest.addItems(new StockMovementRequestItem(productResponse.getId(),3));
        StockMovementResponse stockMovementResponse = stockMovementService.registerStockMovement(stockMovementRequest, managerResponse.getId());

        Map<String,Long> map = new HashMap<>();

        map.put("stockMovementId",stockMovementResponse.getId());
        map.put("managerId",managerResponse.getId());
        map.put("productId",productResponse.getId());
        map.put("warehouseId",warehouseResponse.getId());

        return map;
    }

    /* [1] 재고가 없는 상품의 입고 처리 */
    @Test
    void processInboundStockMovementWithoutInventory(){
        //given
        Map<String, Long> map = registerInboundStockMovement();
        //when
        authenticateAsWarehouseManager();
        stockMovementService.processStockMovement(map.get("stockMovementId"), map.get("managerId"));
        //then
        InventoryResponse inventory = inventoryService.findInventory(map.get("managerId"),map.get("productId"), map.get("warehouseId"));
        assertThat(inventory.getProductName()).isEqualTo(productRepository.findById(map.get("productId")).get().getName());
        assertThat(inventory.getWarehouseName()).isEqualTo(warehouseRepository.findById(map.get("warehouseId")).get().getName());
        assertThat(inventory.getQuantity()).isEqualTo(3);
    }

    /* [2] 기존 재고가 있는 상품의 입고 처리 */
    @Test
    void processInboundStockMovementWithExistingInventory(){
        //given
        Map<String, Long> map = registerInboundStockMovement();
        authenticateAsWarehouseManager();
        stockMovementService.processStockMovement(map.get("stockMovementId"), map.get("managerId"));
        StockMovementRequest stockMovementRequest = new StockMovementRequest(map.get("warehouseId"), INBOUND);
        stockMovementRequest.addItems(new StockMovementRequestItem(map.get("productId"),3));
        authenticateAsAdmin();
        StockMovementResponse secondMovement = stockMovementService.registerStockMovement(stockMovementRequest, map.get("managerId"));
        //when
        authenticateAsWarehouseManager();
        stockMovementService.processStockMovement(secondMovement.getId(), secondMovement.getMemberId());
        //then
        assertThat(inventoryService.findInventory(map.get("managerId"),map.get("productId"),map.get("warehouseId")).getQuantity()).isEqualTo(6);
    }

    /* [3] 보유 수량 이내의 상품 출고 */
    @Test
    void processOutboundStockMovement(){
        //given
        Map<String, Long> map = registerInboundStockMovement();
        authenticateAsWarehouseManager();
        stockMovementService.processStockMovement(map.get("stockMovementId"), map.get("managerId"));
        //when
        StockMovementRequest stockMovementRequest = new StockMovementRequest(map.get("warehouseId"), OUTBOUND);
        stockMovementRequest.addItems(new StockMovementRequestItem(map.get("productId"),3));
        authenticateAsAdmin();
        StockMovementResponse stockMovementResponse = stockMovementService.registerStockMovement(stockMovementRequest, map.get("managerId"));
        authenticateAsWarehouseManager();
        stockMovementService.processStockMovement(stockMovementResponse.getId(), stockMovementResponse.getMemberId());
        //then
        assertThat(inventoryService.findInventory(map.get("managerId"), map.get("productId"),map.get("warehouseId")).getQuantity()).isEqualTo(0);
    }

    /* [4] 재고가 존재하지 않는 상품의 출고 */
    @Test
    void processOutboundStockMovementWithoutInventory(){
        //given
        Map<String, Long> map = registerOutboundStockMovement();
        authenticateAsWarehouseManager();
        //when, then
        assertThatThrownBy(()-> stockMovementService.processStockMovement(map.get("stockMovementId"), map.get("managerId")))
                .isInstanceOf(NotFoundException.class);
    }

    /* [5] 보유 재고보다 많은 수량의 출고 */
    @Test
    void processOutboundStockMovementWithInsufficientStock(){
        //given
        Map<String, Long> map = registerInboundStockMovement();
        authenticateAsWarehouseManager();
        stockMovementService.processStockMovement(map.get("stockMovementId"), map.get("managerId"));
        //when
        StockMovementRequest stockMovementRequest = new StockMovementRequest(map.get("warehouseId"), OUTBOUND);
        stockMovementRequest.addItems(new StockMovementRequestItem(map.get("productId"),5));
        authenticateAsAdmin();
        StockMovementResponse stockMovementResponse = stockMovementService.registerStockMovement(stockMovementRequest, map.get("managerId"));
        authenticateAsWarehouseManager();
        //then
        assertThatThrownBy(()->stockMovementService.processStockMovement(stockMovementResponse.getId(), map.get("managerId")))
                .isInstanceOf(InsufficientStockException.class);
        //예외 발생 시 재고 변경이 롤백되는지 확인
        assertThat(inventoryService.findInventory(map.get("managerId"),map.get("productId"),map.get("warehouseId")).getQuantity()).isEqualTo(3);
    }

    /* [6] 이미 처리된 입출고 요청 재처리 */
    @Test
    void processCompletedStockMovement(){
        //given
        Map<String, Long> map = registerInboundStockMovement();
        //when
        authenticateAsWarehouseManager();
        StockMovementResponse stockMovementResponse = stockMovementService.processStockMovement(map.get("stockMovementId"), map.get("managerId"));
        //then
        assertThatThrownBy(()->stockMovementService.processStockMovement(stockMovementResponse.getId(), map.get("managerId"))).isInstanceOf(IllegalStateException.class);
    }

    /* [7] 등록된 입출고 요청 취소 후 처리 시도 */
    @Test
    void cancelStockMovement(){
        //given
        Map<String, Long> map = registerInboundStockMovement();
        //when
        stockMovementService.cancelStockMovement(map.get("stockMovementId"), map.get("adminId"));
        authenticateAsWarehouseManager();
        //then
        assertThatThrownBy(()-> stockMovementService.processStockMovement(map.get("stockMovementId"), map.get("managerId"))).isInstanceOf(IllegalStateException.class);
    }

    /* [8] 여러 상품 중 일부 상품의 재고 부족으로 출고 실패 */
    @Test
    void rollbackStockMovementWithInsufficientStock(){
        //given
        //상품 정보 등록
        authenticateAsAdmin();
        ProductResponse productResponse1 = productService.registerProduct(new ProductRequest("ELEC-1", "LAPTOP", "EA"));
        ProductResponse productResponse2 = productService.registerProduct(new ProductRequest("ELEC-2", "KEYBOARD", "EA"));
        //창고 등록
        WarehouseResponse warehouseResponse = warehouseService.registerWarehouse(new WarehouseRequest("NYJ-1", "WarehouseNYJ", "Gyeonggi-Namyangju-si", WarehouseStatus.ACTIVE));
        //창고 담당자 계정 생성 및 권한 부여
        MemberResponse adminResponse = memberService.registerAdmin(new MemberRequest("admin", "1234", "관리자"));
        MemberResponse managerResponse = memberService.enrollMember(new MemberRequest("manager", "1234", "창고 담당자"));
        memberService.approveMember(managerResponse.getId());
        memberService.changeMemberRole(adminResponse.getId(), managerResponse.getId(), WAREHOUSE_MANAGER);
        memberService.assignWarehouseManager(managerResponse.getId(),warehouseResponse.getId());
        //입고 등록 및 처리(노트북 3개, 키보드 3개 입고)
        StockMovementRequestItem inboundItem1 = new StockMovementRequestItem(productResponse1.getId(), 3);
        StockMovementRequestItem inboundItem2 = new StockMovementRequestItem(productResponse2.getId(), 3);
        StockMovementRequest inboundRequest = new StockMovementRequest(warehouseResponse.getId(), INBOUND);
        inboundRequest.addItems(inboundItem1);
        inboundRequest.addItems(inboundItem2);
        StockMovementResponse inboundMovementResponse = stockMovementService.registerStockMovement(inboundRequest, adminResponse.getId());
        authenticateAsWarehouseManager();
        stockMovementService.processStockMovement(inboundMovementResponse.getId(), managerResponse.getId());
        //when
        //출고 등록(노트북 2개, 키보드 4개)
        StockMovementRequestItem outboundItem1 = new StockMovementRequestItem(productResponse1.getId(), 2);
        StockMovementRequestItem outboundItem2 = new StockMovementRequestItem(productResponse2.getId(), 4);
        StockMovementRequest outboundRequest = new StockMovementRequest(warehouseResponse.getId(), OUTBOUND);
        outboundRequest.addItems(outboundItem1);
        outboundRequest.addItems(outboundItem2);
        authenticateAsAdmin();
        StockMovementResponse outboundMovementResponse = stockMovementService.registerStockMovement(outboundRequest, adminResponse.getId());
        //then
        authenticateAsWarehouseManager();
        //노트북은 출고량보다 재고가 많으나 키보드는 출고량보다 부족하여 예외 및 롤백 발생
        assertThatThrownBy(()->stockMovementService.processStockMovement(outboundMovementResponse.getId(),managerResponse.getId())).isInstanceOf(InsufficientStockException.class);
        //재고 수량은 노트북 3개, 키보드 3개로 변동이 없어야 함
        assertThat(inventoryService.findInventory(managerResponse.getId(),productResponse1.getId(),warehouseResponse.getId()).getQuantity()).isEqualTo(3);
        assertThat(inventoryService.findInventory(managerResponse.getId(),productResponse2.getId(),warehouseResponse.getId()).getQuantity()).isEqualTo(3);
        //출고 요청은 PENDING 상태로 유지
        assertThat(stockMovementService.findStockMovement(outboundMovementResponse.getId(),managerResponse.getId()).getStockMovementStatus()).isEqualTo(PENDING);
    }
}