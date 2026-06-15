package com.example.movietracker.controller;

import com.example.movietracker.config.JwtUtil;
import com.example.movietracker.model.User;
import com.example.movietracker.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.web.servlet.MockMvc;

import java.util.Optional;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(UserController.class)
@Import(TestSecurityConfig.class)
@TestPropertySource(properties = "spring.session.store-type=none")
class UserControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private UserRepository userRepository;

    private String jwtToken;

    @BeforeEach
    void setUp() {
        jwtToken = JwtUtil.generateTokenWithClaims("test@example.com", "Test User", null);
    }

    @Test
    void getMe_withValidJwt_returnsUserId() throws Exception {
        User user = new User();
        user.setId("user-uuid-123");
        user.setEmail("test@example.com");
        when(userRepository.findByEmail("test@example.com")).thenReturn(Optional.of(user));

        mockMvc.perform(get("/api/user/me")
                        .header("Authorization", "Bearer " + jwtToken))
                .andExpect(status().isOk())
                .andExpect(content().string("user-uuid-123"));
    }

    @Test
    void getMe_userNotInDb_returns404() throws Exception {
        when(userRepository.findByEmail("test@example.com")).thenReturn(Optional.empty());

        mockMvc.perform(get("/api/user/me")
                        .header("Authorization", "Bearer " + jwtToken))
                .andExpect(status().isNotFound());
    }

    @Test
    void getMe_withoutJwt_returns401Or403() throws Exception {
        mockMvc.perform(get("/api/user/me"))
                .andExpect(status().is4xxClientError());
    }
}
