package com.example.movietracker.config;

import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.Authentication;
import org.springframework.security.web.authentication.AuthenticationSuccessHandler;
import org.springframework.security.oauth2.core.oidc.user.OidcUser;

import java.io.IOException;
import java.util.Map;

public class JwtAuthenticationSuccessHandler implements AuthenticationSuccessHandler {
    @Value("${FRONTEND_REDIRECT_URL:http://localhost:5173}")
    private String frontendOrigin;

    @Override
    public void onAuthenticationSuccess(HttpServletRequest request, HttpServletResponse response, Authentication authentication)
            throws IOException, ServletException {
        OidcUser oidcUser = (OidcUser) authentication.getPrincipal();
        String email = oidcUser.getEmail();
        String name = oidcUser.getFullName();
        Map<String, Object> claims = oidcUser.getAttributes();
        String jwt = JwtUtil.generateTokenWithClaims(email, name, claims);
        // Redirect to frontend with JWT as fragment for security
        String redirectUrl = frontendOrigin + "/#token=" + jwt;
        response.sendRedirect(redirectUrl);
    }
}
