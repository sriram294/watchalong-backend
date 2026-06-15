package com.example.movietracker.service;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AuthServiceTest {

    @InjectMocks
    private AuthService authService;

    @Mock
    private Authentication authentication;

    @Mock
    private HttpServletRequest request;

    @Mock
    private HttpSession session;

    @Test
    void checkAuth_whenAuthenticated_returnsAuthenticatedTrueWithUsername() {
        when(authentication.isAuthenticated()).thenReturn(true);
        when(authentication.getName()).thenReturn("test@example.com");

        ResponseEntity<?> response = authService.checkAuth(authentication);

        assertThat(response.getStatusCode().value()).isEqualTo(200);
        @SuppressWarnings("unchecked")
        Map<String, Object> body = (Map<String, Object>) response.getBody();
        assertThat(body).containsEntry("authenticated", true);
        assertThat(body).containsEntry("username", "test@example.com");
    }

    @Test
    void checkAuth_whenNullAuthentication_returnsAuthenticatedFalse() {
        ResponseEntity<?> response = authService.checkAuth(null);

        @SuppressWarnings("unchecked")
        Map<String, Object> body = (Map<String, Object>) response.getBody();
        assertThat(body).containsEntry("authenticated", false);
        assertThat(body).doesNotContainKey("username");
    }

    @Test
    void checkAuth_whenNotAuthenticated_returnsAuthenticatedFalse() {
        when(authentication.isAuthenticated()).thenReturn(false);

        ResponseEntity<?> response = authService.checkAuth(authentication);

        @SuppressWarnings("unchecked")
        Map<String, Object> body = (Map<String, Object>) response.getBody();
        assertThat(body).containsEntry("authenticated", false);
    }

    @Test
    void logout_withActiveSession_invalidatesSessionAndReturnsLogoutTrue() {
        when(request.getSession(false)).thenReturn(session);

        ResponseEntity<?> response = authService.logout(request, authentication);

        verify(session).invalidate();
        assertThat(response.getStatusCode().value()).isEqualTo(200);
        @SuppressWarnings("unchecked")
        Map<String, Object> body = (Map<String, Object>) response.getBody();
        assertThat(body).containsEntry("logout", true);
    }

    @Test
    void logout_withNoSession_returnsLogoutTrue() {
        when(request.getSession(false)).thenReturn(null);

        ResponseEntity<?> response = authService.logout(request, null);

        @SuppressWarnings("unchecked")
        Map<String, Object> body = (Map<String, Object>) response.getBody();
        assertThat(body).containsEntry("logout", true);
    }
}
