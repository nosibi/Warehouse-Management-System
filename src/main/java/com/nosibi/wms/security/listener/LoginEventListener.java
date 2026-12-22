package com.nosibi.wms.security.listener;

import com.nosibi.wms.security.principal.MemberPrincipal;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.event.EventListener;
import org.springframework.security.authentication.event.AbstractAuthenticationFailureEvent;
import org.springframework.security.authentication.event.AuthenticationSuccessEvent;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.stream.Collectors;

@Component
public class LoginEventListener {
    private final Logger logger = LoggerFactory.getLogger(this.getClass());

    @EventListener
    public void onLoginSuccess(AuthenticationSuccessEvent event) {
        Object principal = event.getAuthentication().getPrincipal();
        if(principal instanceof MemberPrincipal) {
            String loginId = ((MemberPrincipal) principal).getUsername();
            String role = ((MemberPrincipal) principal).getAuthorities().stream().map(GrantedAuthority::getAuthority).collect(Collectors.joining(","));
            logger.info("Login Success! loginId : {} role : {} loginAt : {}", loginId, role, LocalDateTime.now());
        }
    }

    @EventListener
    public void onLoginFailure(AbstractAuthenticationFailureEvent event) {
        String loginId = event.getAuthentication().getName();
        String failureType = event.getException().getClass().getSimpleName();
        logger.warn("Login Failure! loginId : {} failureType : {} failAt : {}", loginId, failureType, LocalDateTime.now());
    }
}
