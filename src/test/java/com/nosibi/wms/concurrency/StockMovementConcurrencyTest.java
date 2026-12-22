package com.nosibi.wms.concurrency;

import com.nosibi.wms.inventory.InventoryService;
import com.nosibi.wms.member.MemberRole;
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
import com.nosibi.wms.warehouse.WarehouseStatus;
import com.nosibi.wms.warehouse.dto.WarehouseRequest;
import com.nosibi.wms.warehouse.dto.WarehouseResponse;
import lombok.RequiredArgsConstructor;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.FutureTask;
import java.util.concurrent.TimeUnit;

import static com.nosibi.wms.stockmovement.MovementType.*;
import static org.assertj.core.api.Assertions.*;

/* 입출고 처리 간 동시성 문제 해결 테스트 */
@SpringBootTest
public class StockMovementConcurrencyTest {

    @Autowired
    private StockMovementService stockMovementService;
    @Autowired
    private ProductService productService;
    @Autowired
    private WarehouseService warehouseService;
    @Autowired
    private MemberService memberService;
    @Autowired
    private InventoryService inventoryService;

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

        private final StockMovementService stockMovementService;
        private final ProductService productService;
        private final WarehouseService warehouseService;
        private final MemberService memberService;

        Long stockMovementId1;
        Long stockMovementId2;
        Long warehouseId;
        Long adminId;
        Long memberId1;
        Long memberId2;
        Long productId;

        void registerInboundStockMovement(){
            ProductResponse productResponse = productService.registerProduct(new ProductRequest("ELEC-1", "Laptop", "개"));
            MemberResponse adminResponse = memberService.registerAdmin(new MemberRequest("admin", "1234", "관리자"));
            MemberResponse managerResponse1 = memberService.enrollMember(new MemberRequest("manager1","1234","창고 담당자1"));
            MemberResponse managerResponse2 = memberService.enrollMember(new MemberRequest("manager2","1234","창고 담당자2"));
            WarehouseResponse warehouseResponse = warehouseService.registerWarehouse(new WarehouseRequest("NYJ-1","WarehouseNYJ", "Gyeonggi-Namyangju-si", WarehouseStatus.ACTIVE));
            memberService.approveMember(managerResponse1.getId());
            memberService.approveMember(managerResponse2.getId());
            memberService.changeMemberRole(adminResponse.getId(),managerResponse1.getId(), MemberRole.WAREHOUSE_MANAGER);
            memberService.changeMemberRole(adminResponse.getId(),managerResponse2.getId(), MemberRole.WAREHOUSE_MANAGER);
            memberService.assignWarehouseManager(managerResponse1.getId(),warehouseResponse.getId());
            memberService.assignWarehouseManager(managerResponse2.getId(),warehouseResponse.getId());

            StockMovementRequest stockMovementRequest1 = new StockMovementRequest(warehouseResponse.getId(), INBOUND);
            stockMovementRequest1.addItems(new StockMovementRequestItem(productResponse.getId(),3));
            StockMovementResponse stockMovementResponse1 = stockMovementService.registerStockMovement(stockMovementRequest1, managerResponse1.getId());

            StockMovementRequest stockMovementRequest2 = new StockMovementRequest(warehouseResponse.getId(), INBOUND);
            stockMovementRequest2.addItems(new StockMovementRequestItem(productResponse.getId(),3));
            StockMovementResponse stockMovementResponse2 = stockMovementService.registerStockMovement(stockMovementRequest2, managerResponse2.getId());

            this.stockMovementId1 = stockMovementResponse1.getId();
            this.stockMovementId2 = stockMovementResponse2.getId();
            this.warehouseId = warehouseResponse.getId();
            this.adminId = adminResponse.getId();
            this.memberId1 = managerResponse1.getId();
            this.memberId2 = managerResponse2.getId();
            this.productId = productResponse.getId();
        }

    }

    // 창고, 상품, 담당자와 +3 입고 건 두 개를 먼저 등록
    private InboundFixture prepareInboundFixture(){
        InboundFixture inboundFixture = new InboundFixture(stockMovementService, productService, warehouseService, memberService);
        inboundFixture.registerInboundStockMovement();
        return inboundFixture;
    }

    private List<Throwable> runConcurrently(Runnable first, Runnable second){
        CountDownLatch start = new CountDownLatch(1);

        FutureTask<Void> firstTask = new FutureTask<>(() -> {
            start.await(); // 테스트 스레드가 출발 신호를 보낼 때까지 대기
            first.run(); // 작업 스레드에서 서비스 호출
            return null;
        });

        FutureTask<Void> secondTask = new FutureTask<>(() -> {
            start.await(); // 테스트 스레드가 출발 신호를 보낼 때까지 대기
            second.run(); // 작업 스레드에서 서비스 호출
            return null;
        });

        new Thread(firstTask, "inbound-request1").start();
        new Thread(secondTask,"inbound-request2").start();

        // 두 스레드에 공통 출발 신호
        // 어떤 요청이 DB 락을 먼저 얻을지는 미정
        start.countDown();
        
        List<Throwable> failures = new ArrayList<>();

        for (FutureTask<Void> task : List.of(firstTask, secondTask)) {
            try{
                // 두 스레드의 작업이 끝나기까지 대기(10초 설정)
                task.get(10, TimeUnit.SECONDS);
            }catch (Exception e){
                // 작업 하나 완료 후 다른 작업 시작시 IllegalStateException 발생
                // 예외를 리스트에 추가
                failures.add(e.getCause());
            }
        }
        return failures;

    }

    //==================================================================================================================

    @RequiredArgsConstructor
    static class InboundAndOutboundFixture{

        private final StockMovementService stockMovementService;
        private final ProductService productService;
        private final WarehouseService warehouseService;
        private final MemberService memberService;

        Long stockMovementId1;
        Long stockMovementId2;
        Long stockMovementId3;
        Long warehouseId;
        Long adminId;
        Long memberId1;
        Long memberId2;
        Long productId;

        void registerInboundStockMovement(){
            ProductResponse productResponse = productService.registerProduct(new ProductRequest("ELEC-1", "Laptop", "개"));
            MemberResponse adminResponse = memberService.registerAdmin(new MemberRequest("admin", "1234", "관리자"));
            MemberResponse managerResponse1 = memberService.enrollMember(new MemberRequest("manager1","1234","창고 담당자1"));
            MemberResponse managerResponse2 = memberService.enrollMember(new MemberRequest("manager2","1234","창고 담당자2"));
            WarehouseResponse warehouseResponse = warehouseService.registerWarehouse(new WarehouseRequest("NYJ-1","WarehouseNYJ", "Gyeonggi-Namyangju-si", WarehouseStatus.ACTIVE));
            memberService.approveMember(managerResponse1.getId());
            memberService.approveMember(managerResponse2.getId());
            memberService.changeMemberRole(adminResponse.getId(),managerResponse1.getId(), MemberRole.WAREHOUSE_MANAGER);
            memberService.changeMemberRole(adminResponse.getId(),managerResponse2.getId(), MemberRole.WAREHOUSE_MANAGER);
            memberService.assignWarehouseManager(managerResponse1.getId(),warehouseResponse.getId());
            memberService.assignWarehouseManager(managerResponse2.getId(),warehouseResponse.getId());

            StockMovementRequest stockMovementRequest1 = new StockMovementRequest(warehouseResponse.getId(), INBOUND);
            stockMovementRequest1.addItems(new StockMovementRequestItem(productResponse.getId(),10));
            StockMovementResponse stockMovementResponse1 = stockMovementService.registerStockMovement(stockMovementRequest1, managerResponse1.getId());

            StockMovementRequest stockMovementRequest2 = new StockMovementRequest(warehouseResponse.getId(), OUTBOUND);
            stockMovementRequest2.addItems(new StockMovementRequestItem(productResponse.getId(),7));
            StockMovementResponse stockMovementResponse2 = stockMovementService.registerStockMovement(stockMovementRequest2, managerResponse2.getId());

            StockMovementRequest stockMovementRequest3 = new StockMovementRequest(warehouseResponse.getId(), OUTBOUND);
            stockMovementRequest3.addItems(new StockMovementRequestItem(productResponse.getId(),7));
            StockMovementResponse stockMovementResponse3 = stockMovementService.registerStockMovement(stockMovementRequest3, managerResponse2.getId());

            this.stockMovementId1 = stockMovementResponse1.getId();
            this.stockMovementId2 = stockMovementResponse2.getId();
            this.stockMovementId3 = stockMovementResponse3.getId();
            this.warehouseId = warehouseResponse.getId();
            this.adminId = adminResponse.getId();
            this.memberId1 = managerResponse1.getId();
            this.memberId2 = managerResponse2.getId();
            this.productId = productResponse.getId();
        }

    }

    // 창고, 상품, 담당자와 +10 입고 건 1 개, -7 출고 건 2개를 등록
    private InboundAndOutboundFixture prepareInboundAndOutboundFixture(){
        InboundAndOutboundFixture inboundAndOutboundFixture = new InboundAndOutboundFixture(stockMovementService, productService, warehouseService, memberService);
        inboundAndOutboundFixture.registerInboundStockMovement();
        return inboundAndOutboundFixture;
    }

    //==================================================================================================================


    /* [1] 동일한 입출고 요청에 대한 동시 처리 */
    @Test
    void sameStockMovementConcurrencyTest(){
        authenticateAsAdmin();
        InboundFixture fixture = prepareInboundFixture();

        List<Throwable> failures = runConcurrently(
                () -> {
                    authenticateAsWarehouseManager();
                    stockMovementService.processStockMovement(fixture.stockMovementId1, fixture.memberId1);
                },
                () -> {
                    authenticateAsWarehouseManager();
                    stockMovementService.processStockMovement(fixture.stockMovementId1, fixture.memberId2);
                }
        );
        // 두 스레드의 작업 모두 끝났고 성공 1건, 실패 1건
        assertThat(failures).hasSize(1);
        // 실패 1건은 이미 작업 완료되어 등록된 입고가 COMPLETED 상태여서 발생한 예외
        assertThat(failures.get(0)).isInstanceOf(IllegalStateException.class).hasMessage("처리할 수 없는 상태입니다.");

        int quantity = inventoryService.findInventory(fixture.adminId, fixture.productId, fixture.warehouseId).getQuantity();

        // 하나의 요청만 처리되었으므로 재고는 3개
        assertThat(quantity).isEqualTo(3);

    }

    /* [2] 재고 정보가 없는 동일 창고·상품에 대한 서로 다른 입고 요청 동시 처리 */
    @Test
    void differentStockMovementConcurrencyTest(){
        authenticateAsAdmin();
        InboundFixture fixture = prepareInboundFixture();

        List<Throwable> failures = runConcurrently(
                () -> {
                    authenticateAsWarehouseManager();
                    stockMovementService.processStockMovement(fixture.stockMovementId1, fixture.memberId1);
                },
                () -> {
                    authenticateAsWarehouseManager();
                    stockMovementService.processStockMovement(fixture.stockMovementId2, fixture.memberId2);
                }
        );
        // 서로 다른 입고 건이므로 모두 완료되어 예외가 없어야 함
        assertThat(failures).hasSize(0);

        int quantity = inventoryService.findInventory(fixture.adminId, fixture.productId, fixture.warehouseId).getQuantity();

        // 두 요청 모두 처리되었으므로 재고는 6개
        assertThat(quantity).isEqualTo(6);
    }

    /* [3] 초기 재고 10개인 상품에 대해 각각 7개씩 동시 출고 */
    @Test
    void outboundConcurrencyTest(){
        authenticateAsAdmin();
        InboundAndOutboundFixture fixture = prepareInboundAndOutboundFixture();

        //입고 처리(Laptop 재고가 10개)
        authenticateAsWarehouseManager();
        stockMovementService.processStockMovement(fixture.stockMovementId1, fixture.memberId1);

        //7개씩 동시 출고
        List<Throwable> failures = runConcurrently(
                () -> {
                    authenticateAsWarehouseManager();
                    stockMovementService.processStockMovement(fixture.stockMovementId2, fixture.memberId1);
                },
                () -> {
                    authenticateAsWarehouseManager();
                    stockMovementService.processStockMovement(fixture.stockMovementId3, fixture.memberId2);
                }
        );

        //재고 부족으로 예외 1건 발생
        assertThat(failures).hasSize(1);

        //재고 10개 중 출고 1건만 성공하였기 때문에 재고는 3개
        int quantity = inventoryService.findInventory(fixture.adminId, fixture.productId, fixture.warehouseId).getQuantity();
        assertThat(quantity).isEqualTo(3);
    }

    /* [4] 동일한 입출고 요청에 대한 처리와 취소의 동시 실행 */
    @Test
    void processAndCancelConcurrencyTest(){
        authenticateAsAdmin();
        InboundFixture fixture = prepareInboundFixture();

        List<Throwable> failures = runConcurrently(
                () -> {
                    authenticateAsAdmin();
                    stockMovementService.cancelStockMovement(fixture.stockMovementId1, fixture.adminId);
                },
                () -> {
                    authenticateAsWarehouseManager();
                    stockMovementService.processStockMovement(fixture.stockMovementId1, fixture.memberId1);
                }
        );
        assertThat(failures).hasSize(1);
        assertThat(failures.get(0)).isInstanceOf(IllegalStateException.class);

    }
}