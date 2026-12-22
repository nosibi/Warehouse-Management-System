package com.nosibi.wms.security.listener;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

@Component
public class AuthorizationDeniedEvent<T>{

    private final Logger logger = LoggerFactory.getLogger(this.getClass());

    @EventListener
    public void onFailure(org.springframework.security.authorization.event.AuthorizationDeniedEvent<T> event) {
        var authentication = event.getAuthentication().get();
        var principal = authentication.getPrincipal();
        logger.info("Authorization Denied! Principal : {} {}", principal,event.getAuthorizationResult());
    }
}
