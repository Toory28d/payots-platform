package com.payouts.tasks.security;

import com.payouts.tasks.dto.UserInfo;
import org.springframework.security.authentication.AbstractAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;

import java.util.List;

public class UserAuthenticationToken extends AbstractAuthenticationToken {

    private final UserInfo userInfo;

    public UserAuthenticationToken(UserInfo userInfo) {
        super(List.of(new SimpleGrantedAuthority("ROLE_" + userInfo.role().toUpperCase())));
        this.userInfo = userInfo;
        setAuthenticated(true);
    }

    @Override
    public Object getCredentials() {
        return null;
    }

    @Override
    public Object getPrincipal() {
        return userInfo;
    }
}
