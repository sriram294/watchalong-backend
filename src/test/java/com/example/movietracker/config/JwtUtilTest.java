package com.example.movietracker.config;

import org.junit.jupiter.api.Test;

import java.util.Date;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class JwtUtilTest {

    private static final String TEST_EMAIL = "user@example.com";
    private static final String TEST_NAME = "Test User";

    @Test
    void generateToken_producesNonEmptyString() {
        String token = JwtUtil.generateToken(TEST_EMAIL);

        assertThat(token).isNotBlank();
    }

    @Test
    void extractUsername_returnsSubjectFromToken() {
        String token = JwtUtil.generateToken(TEST_EMAIL);

        String username = JwtUtil.extractUsername(token);

        assertThat(username).isEqualTo(TEST_EMAIL);
    }

    @Test
    void validateToken_withMatchingUsername_returnsTrue() {
        String token = JwtUtil.generateToken(TEST_EMAIL);

        Boolean valid = JwtUtil.validateToken(token, TEST_EMAIL);

        assertThat(valid).isTrue();
    }

    @Test
    void validateToken_withMismatchedUsername_returnsFalse() {
        String token = JwtUtil.generateToken(TEST_EMAIL);

        Boolean valid = JwtUtil.validateToken(token, "other@example.com");

        assertThat(valid).isFalse();
    }

    @Test
    void extractExpiration_returnsDateInFuture() {
        String token = JwtUtil.generateToken(TEST_EMAIL);

        Date expiration = JwtUtil.extractExpiration(token);

        assertThat(expiration).isAfter(new Date());
    }

    @Test
    void generateTokenWithClaims_includesEmailAndNameClaims() {
        String token = JwtUtil.generateTokenWithClaims(TEST_EMAIL, TEST_NAME, null);

        Map<String, Object> claims = JwtUtil.extractAllClaimsMap(token);
        assertThat(claims).containsEntry("email", TEST_EMAIL);
        assertThat(claims).containsEntry("name", TEST_NAME);
        assertThat(claims.get("sub")).isEqualTo(TEST_EMAIL);
    }

    @Test
    void generateTokenWithClaims_mergesAdditionalClaims() {
        Map<String, Object> extra = Map.of("role", "admin");

        String token = JwtUtil.generateTokenWithClaims(TEST_EMAIL, TEST_NAME, extra);

        Map<String, Object> claims = JwtUtil.extractAllClaimsMap(token);
        assertThat(claims).containsEntry("role", "admin");
    }

    @Test
    void extractAllClaimsMap_invalidToken_throwsException() {
        assertThatThrownBy(() -> JwtUtil.extractAllClaimsMap("not.a.valid.jwt"))
                .isInstanceOf(Exception.class);
    }

    @Test
    void twoTokensForSameUser_areDifferentDueToIssuedAt() throws InterruptedException {
        String token1 = JwtUtil.generateToken(TEST_EMAIL);
        Thread.sleep(1100); // JWT uses second-level precision for iat
        String token2 = JwtUtil.generateToken(TEST_EMAIL);

        assertThat(token1).isNotEqualTo(token2);
    }
}
