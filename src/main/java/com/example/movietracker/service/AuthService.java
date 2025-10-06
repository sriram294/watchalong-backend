package com.example.movietracker.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import java.util.HashMap;
import java.util.Map;

@Service
public class AuthService {
    private static final Logger logger = LoggerFactory.getLogger(AuthService.class);

    public ResponseEntity<?> checkAuth(Authentication authentication) {
        logger.info("[SERVICE] Checking authentication for user: {}", authentication != null ? authentication.getName() : "anonymous");
        Map<String, Object> response = new HashMap<>();
        if (authentication != null && authentication.isAuthenticated()) {
            response.put("authenticated", true);
            response.put("username", authentication.getName());
        } else {
            response.put("authenticated", false);
        }
        return ResponseEntity.ok(response);
    }

    public ResponseEntity<?> logout(HttpServletRequest request, Authentication authentication) {
        if (authentication != null) {
            logger.info("[SERVICE] Logging out user: {}", authentication.getName());
        } else {
            logger.info("[SERVICE] Logging out anonymous user");
        }
        HttpSession session = request.getSession(false);
        if (session != null) {
            session.invalidate();
        }
        Map<String, Object> response = new HashMap<>();
        response.put("logout", true);
        return ResponseEntity.ok(response);
    }
}

