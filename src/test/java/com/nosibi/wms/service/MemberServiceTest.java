package com.nosibi.wms.service;

import com.nosibi.wms.common.exception.AlreadyExistsException;
import com.nosibi.wms.common.exception.InvalidRoleException;
import com.nosibi.wms.common.exception.NotFoundException;
import com.nosibi.wms.member.*;
import com.nosibi.wms.member.dto.MemberRequest;
import com.nosibi.wms.member.dto.MemberResponse;
import com.nosibi.wms.member.dto.MemberUpdate;
import com.nosibi.wms.security.principal.MemberPrincipal;
import com.nosibi.wms.warehouse.*;
import com.nosibi.wms.warehouse.dto.WarehouseRequest;
import com.nosibi.wms.warehouse.dto.WarehouseResponse;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.test.context.TestSecurityContextHolder;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.ActiveProfiles;

import java.util.NoSuchElementException;

import static org.assertj.core.api.Assertions.*;

@SpringBootTest
@ActiveProfiles("test")
class MemberServiceTest {

    @Autowired
    private MemberService memberService;
    @Autowired
    private WarehouseService warehouseService;
    @Autowired
    private MemberRepository memberRepository;
    @Autowired
    private WarehouseAssignmentRepository warehouseAssignmentRepository;
    @Autowired
    private WarehouseRepository warehouseRepository;
    @Autowired
    private PasswordEncoder passwordEncoder;

    @AfterEach
    void afterEach(){
        warehouseAssignmentRepository.deleteAll();
        warehouseRepository.deleteAll();
        memberRepository.deleteAll();
    }

    /* [1] 일반 사용자 등록*/
    @Test
    void registerUser() {
        //given
        MemberRequest userRequest = new MemberRequest("user","1234","일반 사용자");

        //when
        MemberResponse memberResponse = memberService.enrollMember(userRequest);

        //then
        Member member = memberRepository.findById(memberResponse.getId()).orElseThrow(() -> new NoSuchElementException("Member not found"));
        assertThat(member.getLoginId()).isEqualTo(userRequest.getLoginId());
        assertThat(passwordEncoder.matches(userRequest.getPassword(),member.getPassword())).isTrue();
        assertThat(member.getName()).isEqualTo( userRequest.getName());
        assertThat(member.getRole()).isEqualTo(MemberRole.USER);
        assertThat(member.getStatus()).isEqualTo(MemberStatus.PENDING);
    }

    /* [2] 관리자 계정 등록 */
    @Test
    void registerAdmin(){
        //given
        MemberRequest adminRequest = new MemberRequest("initAdmin","admin1234","관리자");

        //when
        MemberResponse adminResponse = memberService.registerAdmin(adminRequest);
        Member admin = memberRepository.findById(adminResponse.getId()).orElseThrow(() -> new NoSuchElementException("Member not found"));

        //then
        assertThat(admin.getLoginId()).isEqualTo(adminRequest.getLoginId());
        assertThat(passwordEncoder.matches(adminRequest.getPassword(),admin.getPassword())).isTrue();
        assertThat(admin.getName()).isEqualTo(adminRequest.getName());
        assertThat(admin.getRole()).isEqualTo(MemberRole.ADMIN);
        assertThat(admin.getStatus()).isEqualTo(MemberStatus.APPROVED);
    }

    /* [3] 가입 대기 사용자 승인 */
    @Test
    @WithMockUser(roles = "ADMIN")
    void approveUser(){
        //given
        MemberRequest userRequest = new MemberRequest("user","1234","일반 사용자");
        MemberResponse userResponse = memberService.enrollMember(userRequest);

        //when
        memberService.approveMember(userResponse.getId());
        MemberResponse memberResponse = memberService.findMember(userResponse.getId());
        //then
        assertThat(memberResponse.getStatus()).isEqualTo(MemberStatus.APPROVED);
    }

    /* [4] 사용자 역할 변경 */
    @Test
    @WithMockUser(roles = "ADMIN")
    void changeMemberRole(){
        //given
        MemberRequest adminRequest = new MemberRequest("admin","1234","관리자");
        MemberRequest userRequest1 = new MemberRequest("user1","1234","일반 사용자1");
        MemberRequest userRequest2 = new MemberRequest("user2","1234","일반 사용자2");
        MemberRequest userRequest3 = new MemberRequest("user3","1234","일반 사용자3");

        //when
        MemberResponse adminResponse = memberService.registerAdmin(adminRequest);
        MemberResponse userResponse1 = memberService.enrollMember(userRequest1);
        MemberResponse userResponse2 = memberService.enrollMember(userRequest2);
        MemberResponse userResponse3 = memberService.enrollMember(userRequest3);
        memberService.approveMember(userResponse1.getId());
        memberService.approveMember(userResponse2.getId());
        memberService.approveMember(userResponse3.getId());
        memberService.changeMemberRole(adminResponse.getId(),userResponse1.getId(),MemberRole.WAREHOUSE_MANAGER);

        //then
        assertThat(memberService.findMember(userResponse1.getId()).getRole()).isEqualTo(MemberRole.WAREHOUSE_MANAGER);
        assertThatThrownBy(()->memberService.changeMemberRole(adminResponse.getId(),userResponse2.getId(),MemberRole.USER)).isInstanceOf(InvalidRoleException.class);
        assertThatThrownBy(()->memberService.changeMemberRole(adminResponse.getId(),userResponse3.getId(),MemberRole.ADMIN)).isInstanceOf(InvalidRoleException.class);
    }

    /* [5] 창고 담당자에게 창고 권한 부여 */
    @Test
    @WithMockUser(roles = "ADMIN")
    void assignWarehouseToManager(){
        //given
        MemberRequest adminRequest = new MemberRequest("admin","1234","관리자");
        MemberResponse adminResponse = memberService.registerAdmin(adminRequest);

        MemberRequest userRequest = new MemberRequest("user","1234","일반 사용자");
        MemberResponse userResponse = memberService.enrollMember(userRequest);
        memberService.approveMember(userResponse.getId());

        MemberRequest managerRequest = new MemberRequest("manager","1234","창고 권한 없는 관리자");
        MemberResponse managerResponse = memberService.enrollMember(managerRequest);
        memberService.approveMember(managerResponse.getId());
        memberService.changeMemberRole(adminResponse.getId(),managerResponse.getId(),MemberRole.WAREHOUSE_MANAGER);

        WarehouseResponse warehouseResponse = warehouseService.registerWarehouse(new WarehouseRequest("SEOUL-1", "잠실 창고", "서울특별시 송파구", WarehouseStatus.ACTIVE));

        //when
        memberService.assignWarehouseManager(managerResponse.getId(),warehouseResponse.getId());

        //then
        assertThatThrownBy(()->memberService.assignWarehouseManager(adminResponse.getId(), warehouseResponse.getId())).isInstanceOf(InvalidRoleException.class);
        assertThatThrownBy(()->memberService.assignWarehouseManager(userResponse.getId(), warehouseResponse.getId())).isInstanceOf(InvalidRoleException.class);
        assertThatThrownBy(()->memberService.assignWarehouseManager(managerResponse.getId(), warehouseResponse.getId())).isInstanceOf(AlreadyExistsException.class);
    }

    /* [6] 창고 권한 박탈 */
    @Test
    @WithMockUser(roles = "ADMIN")
    void depriveWarehouseManager(){
        //given
        MemberRequest adminRequest = new MemberRequest("admin","1234","관리자");
        MemberResponse adminResponse = memberService.registerAdmin(adminRequest);

        MemberRequest userRequest = new MemberRequest("user","1234","일반 사용자");
        MemberResponse userResponse = memberService.enrollMember(userRequest);
        memberService.approveMember(userResponse.getId());

        MemberRequest managerRequest1 = new MemberRequest("manager1","1234","창고 권한 없는 관리자");
        MemberResponse managerResponse1 = memberService.enrollMember(managerRequest1);
        memberService.approveMember(managerResponse1.getId());
        memberService.changeMemberRole(adminResponse.getId(),managerResponse1.getId(),MemberRole.WAREHOUSE_MANAGER);

        MemberRequest managerRequest2 = new MemberRequest("manager2","1234","창고 권한 있는 관리자");
        MemberResponse managerResponse2 = memberService.enrollMember(managerRequest2);
        memberService.approveMember(managerResponse2.getId());
        memberService.changeMemberRole(adminResponse.getId(),managerResponse2.getId(),MemberRole.WAREHOUSE_MANAGER);

        WarehouseResponse warehouseResponse = warehouseService.registerWarehouse(new WarehouseRequest("SEOUL-1", "잠실 창고", "서울특별시 송파구", WarehouseStatus.ACTIVE));

        memberService.assignWarehouseManager(managerResponse1.getId(),warehouseResponse.getId());
        memberService.assignWarehouseManager(managerResponse2.getId(),warehouseResponse.getId());

        //when
        memberService.depriveWarehouseManager(managerResponse1.getId(),warehouseResponse.getId());
        memberService.depriveWarehouseManager(managerResponse2.getId(),warehouseResponse.getId());

        //then
        assertThatThrownBy(()-> memberService.depriveWarehouseManager(userResponse.getId(),warehouseResponse.getId())).isInstanceOf(InvalidRoleException.class);
        assertThatThrownBy(()-> memberService.depriveWarehouseManager(managerResponse1.getId(),warehouseResponse.getId())).isInstanceOf(InvalidRoleException.class);
        assertThat(warehouseAssignmentRepository.findByWarehouseIdAndMemberId(warehouseResponse.getId(), managerResponse2.getId()).get().getAuthority()).isEqualTo(WarehouseAuthority.UNAUTHORIZED);
    }

    /* [7] 사용자 단건 조회 */
    @Test
    @WithMockUser(roles = "ADMIN")
    void findMember(){
        //given
        MemberRequest request = new MemberRequest("asdf", "1234", "사용자");
        MemberResponse memberResponse = memberService.enrollMember(request);
        memberService.approveMember(memberResponse.getId());

        //when
        MemberResponse response = memberService.findMember(memberResponse.getId());

        //then
        assertThat(response.getId()).isEqualTo(memberResponse.getId());
        assertThat(response.getName()).isEqualTo(memberResponse.getName());
        assertThat(passwordEncoder.matches(request.getPassword(), memberRepository.findById(memberResponse.getId()).get().getPassword())).isTrue();
        assertThat(response.getRole()).isEqualTo(memberResponse.getRole());
        assertThat(response.getStatus()).isEqualTo(MemberStatus.APPROVED);
    }

    /* [8] 사용자 목록 조회 */
    @Test
    @WithMockUser(roles = "ADMIN")
    void findMemberList(){
        //given
        MemberRequest request1 = new MemberRequest("asdf", "1234", "사용자1");
        MemberRequest request2 = new MemberRequest("qwer", "1234", "사용자2");
        MemberRequest request3 = new MemberRequest("zxcv", "1234", "사용자3");
        MemberResponse response1 = memberService.enrollMember(request1);
        MemberResponse response2 = memberService.enrollMember(request2);
        MemberResponse response3 = memberService.enrollMember(request3);
        memberService.approveMember(response1.getId());
        memberService.approveMember(response2.getId());
        memberService.approveMember(response3.getId());

        PageRequest pageable = PageRequest.of(0, 10, Sort.by(Sort.Direction.ASC, "name"));

        //when
        Page<MemberResponse> memberList = memberService.findMemberList(pageable);

        //then
        assertThat(memberList.getContent()).hasSize(3); //현재 페이지의 데이터
        assertThat(memberList.getNumber()).isEqualTo(0); //현재 페이지 번호
        assertThat(memberList.getTotalElements()).isEqualTo(3);
    }

    /* [9] 사용자 정보 수정 */
    @Test
    @WithMockUser(roles = "ADMIN")
    void updateMember(){
        //given
        MemberRequest createRequest = new MemberRequest("asdf", "1234", "사용자1");
        MemberResponse memberCreate = memberService.enrollMember(createRequest);
        memberService.approveMember(memberCreate.getId());

        Member member = memberRepository.findById(memberCreate.getId()).orElseThrow();
        MemberPrincipal memberPrincipal = new MemberPrincipal(member);

        TestSecurityContextHolder.setAuthentication(
                UsernamePasswordAuthenticationToken.authenticated(
                        memberPrincipal,null, memberPrincipal.getAuthorities()));

        MemberUpdate updateRequest = new MemberUpdate("1q2w3e4r", "사용자2");

        //when
        MemberResponse memberUpdate = memberService.updateMember(memberCreate.getId(), updateRequest);

        //then
        assertThat(memberUpdate.getName()).isNotEqualTo(memberCreate.getName());
        assertThat(passwordEncoder.matches(updateRequest.getPassword(), memberRepository.findById(memberUpdate.getId()).get().getPassword())).isTrue();
    }

    /* [10] 사용자 탈퇴 */
    @Test
    void deleteMember(){
        //given
        MemberRequest createRequest = new MemberRequest("asdf", "1234", "사용자1");
        MemberResponse memberCreate = memberService.enrollMember(createRequest);
        Member member = memberRepository.findById(memberCreate.getId()).orElseThrow();
        MemberPrincipal memberPrincipal = new MemberPrincipal(member);
        TestSecurityContextHolder.setAuthentication
                (UsernamePasswordAuthenticationToken.authenticated(
                        memberPrincipal,null, memberPrincipal.getAuthorities()));

        //when
        memberService.deleteMember(memberCreate.getId());

        //then
        assertThat(memberRepository.findById(memberCreate.getId()).get().getStatus()).isEqualTo(MemberStatus.WITHDRAWN);
    }

}