package com.nosibi.wms.security.principal;

import com.nosibi.wms.member.Member;
import com.nosibi.wms.member.MemberRole;
import com.nosibi.wms.member.MemberStatus;
import org.jspecify.annotations.Nullable;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import java.util.Collection;
import java.util.List;

public class MemberPrincipal implements UserDetails {
    private final Long id;
    private final String loginId;
    private final String password;
    private final MemberRole role;
    private final MemberStatus status;

    public MemberPrincipal(Member member) {
        this.id = member.getId();
        this.loginId = member.getLoginId();
        this.password = member.getPassword();
        this.role = member.getRole();
        this.status = member.getStatus();
    }

    public Long getId() {
        return id;
    }

    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        return List.of(new SimpleGrantedAuthority("ROLE_" + role.name()));
    }

    @Override
    public @Nullable String getPassword() {
        return password;
    }

    @Override
    public String getUsername() {
        return loginId;
    }

    @Override
    public boolean isAccountNonExpired() {
        return true;
    }

    @Override
    public boolean isAccountNonLocked() {
        return true;
    }

    @Override
    public boolean isCredentialsNonExpired() {
        return true;
    }

    @Override
    public boolean isEnabled() {
        return status == MemberStatus.APPROVED;
    }

    @Override
    public String toString() {
        return "id=" + id + ", loginId='" + loginId + ", role=" + role + ", status=" + status;
    }
}
