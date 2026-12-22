package com.nosibi.wms.security.service;

import com.nosibi.wms.member.Member;
import com.nosibi.wms.member.MemberRepository;
import com.nosibi.wms.security.principal.MemberPrincipal;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
/* UserDetailsService 인스턴스는 사용자 정보를 조회하는 책임을 가짐 */
public class CustomUserDetailsService implements UserDetailsService {

    private final MemberRepository memberRepository;

    /* 조회한 사용자 정보를 UserDetails 인스턴스에 담아 반환 */
    @Override
    public UserDetails loadUserByUsername(String loginId) throws UsernameNotFoundException {
        /* 사용자의 로그인 ID를 기준으로 조회*/
        Member member = memberRepository.findByLoginId(loginId).orElseThrow(()->new UsernameNotFoundException("회원을 찾을 수 없습니다."));
        /* UserDetails를 구현한 MemberPrincipal에 사용자 정보를 담아 반환 */
        return new MemberPrincipal(member);
    }
}