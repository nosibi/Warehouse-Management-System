package com.nosibi.wms.common;

import com.nosibi.wms.member.MemberRepository;
import com.nosibi.wms.member.MemberService;
import com.nosibi.wms.member.dto.MemberRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.core.env.Environment;
import org.springframework.stereotype.Component;

import static com.nosibi.wms.member.MemberRole.ADMIN;

@Component
@RequiredArgsConstructor
@ConditionalOnProperty(
        prefix = "wms.bootstrap.admin",
        name = "enabled",
        havingValue = "true"
)
public class AdminInitializer implements CommandLineRunner {

    private final MemberService memberService;
    private final MemberRepository memberRepository;
    private final Environment environment;

    @Override
    public void run(String... args) throws Exception {

        if(memberRepository.existsByRole(ADMIN)){
            return;
        }

        String loginId = environment.getRequiredProperty("WMS_ADMIN_LOGIN_ID");
        String password = environment.getRequiredProperty("WMS_ADMIN_PASSWORD");

        if(loginId.isBlank() || password.isBlank()){
            throw new IllegalStateException("초기 관리자 아이디와 비밀번호를 입력해야 합니다.");
        }

        memberService.registerAdmin(new MemberRequest(loginId,password,"관리자"));
    }
}
