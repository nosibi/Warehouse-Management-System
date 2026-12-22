package com.nosibi.wms.security;

import com.nosibi.wms.common.exception.AccessDeniedException;
import com.nosibi.wms.member.*;
import com.nosibi.wms.member.dto.MemberRequest;
import com.nosibi.wms.member.dto.MemberResponse;
import com.nosibi.wms.stockmovement.StockMovementService;
import com.nosibi.wms.warehouse.WarehouseService;
import com.nosibi.wms.warehouse.WarehouseStatus;
import com.nosibi.wms.warehouse.dto.WarehouseRequest;
import com.nosibi.wms.warehouse.dto.WarehouseResponse;
import org.assertj.core.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.security.authentication.AuthenticationCredentialsNotFoundException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.authorization.AuthorizationDeniedException;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static com.nosibi.wms.warehouse.WarehouseStatus.*;
import static org.assertj.core.api.Assertions.*;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;


@SpringBootTest
@ActiveProfiles("test")
@AutoConfigureMockMvc
public class SecurityTest {

    @Autowired
    private MockMvc mockMvc;
    @Autowired
    private MemberService memberService;
    @Autowired
    private MemberRepository memberRepository;
    @Autowired
    private WarehouseService warehouseService;
    @Autowired
    private StockMovementService stockMovementService;

    private void authenticate(String loginId, String role){
        UsernamePasswordAuthenticationToken authentication =
                new UsernamePasswordAuthenticationToken(
                        loginId,null, List.of(
                        new SimpleGrantedAuthority("ROLE_"+role)));
        SecurityContextHolder.getContext().setAuthentication(authentication);
    }


    private void setUp(){
        MemberResponse adminResponse = memberService.registerAdmin(new MemberRequest("admin", "1234", "관리자"));
        MemberResponse memberResponse1 = memberService.enrollMember(new MemberRequest("user1", "1234", "승인된 사용자"));
        MemberResponse memberResponse2 = memberService.enrollMember(new MemberRequest("user2", "1234", "미승인된 사용자"));
        memberRepository.save(new Member("user3","1234","탈퇴한 사용자", MemberRole.USER, MemberStatus.WITHDRAWN));
        authenticate("admin","ADMIN");
        memberService.approveMember(memberResponse1.getId());
    }

    /* [1] 정상 계정, 미승인·탈퇴 계정 및 잘못된 비밀번호를 통한 로그인 */
    @Test
    void loginByAccountStatus() throws Exception {
        setUp();

        mockMvc.perform(
                post("/login")
                        .with(csrf())
                        .param("username","user1")
                        .param("password","1234"))
                .andExpect(status().is2xxSuccessful());

        mockMvc.perform(
                post("/login")
                        .with(csrf())
                        .param("username","user2")
                        .param("password","1234"))
                .andExpect(status().is4xxClientError());

        mockMvc.perform(
                        post("/login")
                                .with(csrf())
                                .param("username","user3")
                                .param("password","1234"))
                .andExpect(status().is4xxClientError());
    }

    /* [2] 권한이 없는 역할로 보호된 API 접근 */
    @Test
    void denyUnauthorizedRequest(){
        //given
        MemberResponse adminResponse = memberService.registerAdmin(new MemberRequest("admin", "1234", "관리자"));
        MemberResponse managerResponse = memberService.enrollMember(new MemberRequest("manager", "1234", "창고 담당자"));
        authenticate("admin","ADMIN");
        memberService.approveMember(managerResponse.getId());
        memberService.changeMemberRole(adminResponse.getId(), managerResponse.getId(), MemberRole.WAREHOUSE_MANAGER);
        WarehouseResponse warehouseResponse = warehouseService.registerWarehouse(new WarehouseRequest("NYJ-1", "남양주 창고 1호", "경기도 남양주시 별내동", ACTIVE));
        //when,then
        assertThatThrownBy(()->stockMovementService.findStockMovementHistory(warehouseResponse.getId(), managerResponse.getId())).isInstanceOf(AccessDeniedException.class);
    }

    /* [3] 권한이 없는 사용자로 인가가 적용된 서비스 메서드 호출 */
    @Test
    void denyUnauthorizedServiceCall(){
        MemberResponse userResponse = memberService.enrollMember(new MemberRequest("user", "1234", "일반 사용자"));
        //관리자에게 인가된 메서드에 인가되지 않은 사용자가 접근
        assertThatThrownBy(()->memberService.approveMember(userResponse.getId())).isInstanceOf(AuthenticationCredentialsNotFoundException.class);
    }
}
