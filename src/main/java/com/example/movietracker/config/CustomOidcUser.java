package com.example.movietracker.config;

import org.springframework.security.oauth2.core.oidc.user.OidcUser;
import org.springframework.security.oauth2.core.oidc.OidcIdToken;
import org.springframework.security.oauth2.core.oidc.OidcUserInfo;
import org.springframework.security.core.GrantedAuthority;
import java.util.Collection;
import java.util.Map;

public class CustomOidcUser implements OidcUser {
    private final String name;
    private final String email;
    private final Map<String, Object> attributes;
    private final Collection<? extends GrantedAuthority> authorities;

    public CustomOidcUser(String name, String email, Map<String, Object> attributes, Collection<? extends GrantedAuthority> authorities) {
        this.name = name;
        this.email = email;
        this.attributes = attributes;
        this.authorities = authorities;
    }

    @Override
    public Map<String, Object> getAttributes() {
        return attributes;
    }

    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        return authorities;
    }

    @Override
    public String getName() {
        return name;
    }

    public String getEmail() {
        return email;
    }

    @Override
    public OidcIdToken getIdToken() {
        return null;
    }

    @Override
    public Map<String, Object> getClaims() {
        // Return all attributes as claims for OIDC compatibility
        return attributes;
    }

    @Override
    public OidcUserInfo getUserInfo() {
        return null;
    }
}
