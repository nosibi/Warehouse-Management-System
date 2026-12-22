package com.nosibi.wms.service;

import com.nosibi.wms.common.exception.NotFoundException;
import com.nosibi.wms.member.*;
import com.nosibi.wms.member.dto.MemberRequest;
import com.nosibi.wms.member.dto.MemberResponse;
import com.nosibi.wms.warehouse.*;
import com.nosibi.wms.warehouse.dto.WarehouseRequest;
import com.nosibi.wms.warehouse.dto.WarehouseResponse;
import com.nosibi.wms.warehouse.dto.WarehouseUpdate;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.ActiveProfiles;


import java.util.List;
import java.util.NoSuchElementException;

import static com.nosibi.wms.warehouse.WarehouseStatus.*;
import static com.nosibi.wms.warehouse.WarehouseStatus.ACTIVE;
import static org.assertj.core.api.Assertions.*;


@SpringBootTest
@ActiveProfiles("test")
class WarehouseServiceTest {

    @Autowired
    private WarehouseService warehouseService;
    @Autowired
    private WarehouseRepository warehouseRepository;
    @Autowired
    private MemberRepository memberRepository;
    @Autowired
    private MemberService memberService;
    @Autowired
    private WarehouseAssignmentRepository warehouseAssignmentRepository;

    @AfterEach
    void afterEach() {
        warehouseAssignmentRepository.deleteAll();
        warehouseRepository.deleteAll();
        memberRepository.deleteAll();
    }

    /* [1] 창고 등록 */
    @Test
    @WithMockUser(roles = "ADMIN")
    void registerWarehouse() {
        //given
        MemberRequest adminRequest = new MemberRequest("admin","1234","관리자");
        MemberResponse adminResponse = memberService.registerAdmin(adminRequest);
        WarehouseRequest warehouseRequest = new WarehouseRequest("NYJ-1","WarehouseNYJ", "Gyeonggi-Namyangju-si", ACTIVE);

        //when
        WarehouseResponse warehouseResponse = warehouseService.registerWarehouse(warehouseRequest);

        //then
        Warehouse warehouse = warehouseRepository.findById(warehouseResponse.getId()).orElseThrow(() -> new NoSuchElementException("Warehouse not found"));
        assertThat(warehouse.getCode()).isEqualTo(warehouseRequest.getCode());
        assertThat(warehouse.getName()).isEqualTo(warehouseRequest.getName());
        assertThat(warehouse.getAddress()).isEqualTo(warehouseRequest.getAddress());
        assertThat(warehouse.getStatus()).isEqualTo(warehouseRequest.getStatus());

    }

    /* [2] 창고 정보 수정 */
    @Test
    @WithMockUser(roles = "ADMIN")
    void updateWarehouse() {
        //given
        WarehouseRequest createRequest = new WarehouseRequest("NYJ-1","WarehouseNYJ", "Gyeonggi-Namyangju-si", INACTIVE);
        WarehouseResponse warehouseResponse = warehouseService.registerWarehouse(createRequest);
        WarehouseUpdate updateRequest = new WarehouseUpdate("NYJ-2", "WarehouseGuri", "Gyeonggi-Namyangju-si-Guri", ACTIVE);

        //when
        warehouseService.updateWarehouse(warehouseResponse.getId(),updateRequest);

        //then
        Warehouse warehouse = warehouseRepository.findById(warehouseResponse.getId()).orElseThrow(() -> new NoSuchElementException("Warehouse not found"));
        assertThat(warehouse.getCode()).isEqualTo(updateRequest.getCode());
        assertThat(warehouse.getName()).isEqualTo(updateRequest.getName());
        assertThat(warehouse.getAddress()).isEqualTo(updateRequest.getAddress());
        assertThat(warehouse.getStatus()).isEqualTo(updateRequest.getStatus());
    }

    /* [3] 비활성 창고 활성화 */
    @Test
    @WithMockUser(roles = "ADMIN")
    void activateWarehouse() {
        //given
        WarehouseRequest warehouseRequest = new WarehouseRequest("NYJ-1","WarehouseNYJ", "Gyeonggi-Namyangju-si", INACTIVE);
        WarehouseResponse warehouseResponse = warehouseService.registerWarehouse(warehouseRequest);

        //when
        warehouseService.activateWarehouse(warehouseResponse.getId());

        //then
        Warehouse warehouse = warehouseRepository.findById(warehouseResponse.getId()).orElseThrow(() -> new NoSuchElementException("Warehouse not found"));
        assertThat(warehouseResponse.getStatus()).isEqualTo(INACTIVE);
        assertThat(warehouse.getStatus()).isEqualTo(ACTIVE);
    }

    /* [4] 창고 삭제 */
    @Test
    @WithMockUser(roles = "ADMIN")
    void deleteWarehouse(){
        //given
        WarehouseRequest warehouseRequest = new WarehouseRequest("NYJ-1","WarehouseNYJ", "Gyeonggi-Namyangju-si", ACTIVE);
        WarehouseResponse warehouseResponse = warehouseService.registerWarehouse(warehouseRequest);

        //when
        warehouseService.deleteWarehouse(warehouseResponse.getId());

        //then
        Warehouse warehouse = warehouseRepository.findById(warehouseResponse.getId()).orElseThrow(() -> new NoSuchElementException("Warehouse not found"));
        assertThat(warehouseResponse.getStatus()).isEqualTo(ACTIVE);
        assertThat(warehouse.getStatus()).isEqualTo(INACTIVE);
    }

    /* [5] 괸리자의 전체 창고 조회 */
    @Test
    @WithMockUser(roles = "ADMIN")
    void findAllWarehouse() {
        //given
        WarehouseRequest warehouseRequest1 = new WarehouseRequest("NYJ-1","WarehouseNYJ", "Gyeonggi-Namyangju-si", ACTIVE);
        WarehouseRequest warehouseRequest2 = new WarehouseRequest("NYJ-2","WarehouseNYJ", "Gyeonggi-Namyangju-si", ACTIVE);
        WarehouseRequest warehouseRequest3 = new WarehouseRequest("NYJ-3","WarehouseNYJ", "Gyeonggi-Namyangju-si", ACTIVE);

        warehouseService.registerWarehouse(warehouseRequest1);
        warehouseService.registerWarehouse(warehouseRequest2);
        warehouseService.registerWarehouse(warehouseRequest3);

        //when
        List<WarehouseResponse> allWarehouse = warehouseService.findAllWarehouse();

        //then
        assertThat(allWarehouse.size()).isEqualTo(3);
    }

    /* [6] 관리자와 창고 담당자의 창고 조회 */
    @Test
    @WithMockUser(roles = {"ADMIN","WAREHOUSE_MANAGER"})
    void findWarehouse(){
        //given
        MemberRequest adminRequest = new MemberRequest("admin","1234","관리자");
        MemberResponse adminResponse = memberService.registerAdmin(adminRequest);
        WarehouseRequest warehouseRequest = new WarehouseRequest("NYJ-1","WarehouseNYJ", "Gyeonggi-Namyangju-si", ACTIVE);
        WarehouseResponse warehouseResponse = warehouseService.registerWarehouse(warehouseRequest);

        //창고 권한이 없는 담당자
        MemberRequest managerRequest1 = new MemberRequest("manager1","1234","창고담당자1");
        MemberResponse managerResponse1 = memberService.enrollMember(managerRequest1);
        memberService.approveMember(managerResponse1.getId());
        memberService.changeMemberRole(adminResponse.getId(),managerResponse1.getId(),MemberRole.WAREHOUSE_MANAGER);

        //창고 권한이 부여된 담당자
        MemberRequest managerRequest2 = new MemberRequest("manager2","1234","창고담당자2");
        MemberResponse managerResponse2 = memberService.enrollMember(managerRequest2);
        memberService.approveMember(managerResponse2.getId());
        memberService.changeMemberRole(adminResponse.getId(),managerResponse2.getId(),MemberRole.WAREHOUSE_MANAGER);

        //when
        memberService.assignWarehouseManager(managerResponse2.getId(),warehouseResponse.getId());

        //then
        assertThat(warehouseService.findWarehouse(warehouseResponse.getId(), adminResponse.getId()).getCode()).isEqualTo(warehouseResponse.getCode());
        assertThatThrownBy(()->warehouseService.findWarehouse(warehouseResponse.getId(), managerResponse1.getId())).isInstanceOf(NotFoundException.class);
        assertThat(warehouseService.findWarehouse(warehouseResponse.getId(),managerResponse2.getId()).getCode()).isEqualTo(warehouseResponse.getCode());
    }
}