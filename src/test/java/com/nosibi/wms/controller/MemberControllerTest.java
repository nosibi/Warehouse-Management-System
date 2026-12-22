package com.nosibi.wms.controller;

import com.nosibi.wms.member.MemberController;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.web.bind.MethodArgumentNotValidException;

import static org.assertj.core.api.Assertions.*;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@ActiveProfiles("test")
@AutoConfigureMockMvc
public class MemberControllerTest {
    @Autowired
    private MemberController memberController;

    @Autowired
    private MockMvc mockMvc;
    
    /* [1] 정상적인 회원가입 요청과 규칙에 맞지 않는 아이디·비밀번호 또는 필수 정보가 누락된 요청 */
    @Test
    void registerMemberWithValidation() throws Exception {

        //정상적인 회원가입 요청(성공시 로그인 페이지로 리다이렉트)
        mockMvc.perform(post("/api/v1/members/enroll")
                .with(csrf())
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {
                        "loginId" : "initUser",
                        "password" : "user1234!@#",
                        "name" : "사용자"
                        }
                        """))
                .andExpect(status().is2xxSuccessful());

        //유효하지 않은 아아디, 비밀번호로 회원가입 요청
        mockMvc.perform(post("/api/v1/members/enroll")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                        {
                        "loginId" : "user",
                        "password" : "1234",
                        "name" : "잘못된 사용자"
                        }
                        """))
                .andExpect(status().is4xxClientError())
                .andExpect(result -> {
                    assertThat(result.getResolvedException()).isInstanceOf(MethodArgumentNotValidException.class);
                });
    }
}
