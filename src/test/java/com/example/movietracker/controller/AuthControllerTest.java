package com.example.movietracker.controller;

import com.example.movietracker.config.JwtUtil;
import com.example.movietracker.service.AuthService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Import;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.web.servlet.MockMvc;

import jakarta.servlet.http.HttpServletRequest;
import java.util.Map;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doReturn;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(AuthController.class)
@Import(TestSecurityConfig.class)
@TestPropertySource(properties = "spring.session.store-type=none")
class AuthControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private AuthService authService;

    private String jwtToken;

    @BeforeEach
    void setUp() {
        jwtToken = JwtUtil.generateTokenWithClaims("test@example.com", "Test User", null);
    }

    @Test
    void checkAuth_withValidJwt_returnsAuthenticated() throws Exception {
        doReturn(ResponseEntity.ok(Map.of("authenticated", true, "username", "test@example.com")))
                .when(authService).checkAuth(any(Authentication.class));

        mockMvc.perform(get("/api/auth/check")
                        .header("Authorization", "Bearer " + jwtToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.authenticated").value(true))
                .andExpect(jsonPath("$.username").value("test@example.com"));
    }

    @Test
    void checkAuth_withoutJwt_returns403() throws Exception {
        // /api/** requires authentication; no JWT means Spring Security blocks the request
        mockMvc.perform(get("/api/auth/check"))
                .andExpect(status().isForbidden());
    }

    @Test
    void logout_withValidJwt_returnsLogoutTrue() throws Exception {
        doReturn(ResponseEntity.ok(Map.of("logout", true)))
                .when(authService).logout(any(HttpServletRequest.class), any());

        mockMvc.perform(post("/api/auth/logout")
                        .header("Authorization", "Bearer " + jwtToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.logout").value(true));
    }

    @Test
    void logout_withoutJwt_returns403() throws Exception {
        // /api/** requires authentication; no JWT means Spring Security blocks the request
        mockMvc.perform(post("/api/auth/logout"))
                .andExpect(status().isForbidden());
    }
}
