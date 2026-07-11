package com.interviewprep.ecom_project_be.security;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.List;

import static org.assertj.core.api.Assertions.*;

class JwtTokenProviderTest {

    private JwtTokenProvider jwtTokenProvider;

    private static final String SECRET =
            "TestSecretKeyThatIsAtLeast256BitsLongForHS512AlgorithmSecurityCryptoKey0123456789ABCDEF";
    private static final int EXPIRATION = 3600000; // 1 hour

    @BeforeEach
    void setUp() {
        jwtTokenProvider = new JwtTokenProvider();
        ReflectionTestUtils.setField(jwtTokenProvider, "jwtSecret", SECRET);
        ReflectionTestUtils.setField(jwtTokenProvider, "jwtExpiration", EXPIRATION);
    }

    // ── generateToken ─────────────────────────────────────────────────────────

    @Test
    @DisplayName("generateToken returns non-null JWT string")
    void generateToken_returnsNonNullJwt() {
        Authentication auth = new UsernamePasswordAuthenticationToken(
                "admin", null,
                List.of(new SimpleGrantedAuthority("ROLE_ADMIN")));

        String token = jwtTokenProvider.generateToken(auth);

        assertThat(token).isNotBlank();
        // JWT format: header.payload.signature
        assertThat(token.split("\\.")).hasSize(3);
    }

    // ── getUsernameFromToken ──────────────────────────────────────────────────

    @Test
    @DisplayName("getUsernameFromToken extracts correct username")
    void getUsernameFromToken_returnsUsername() {
        Authentication auth = new UsernamePasswordAuthenticationToken(
                "johndoe", null,
                List.of(new SimpleGrantedAuthority("ROLE_USER")));

        String token = jwtTokenProvider.generateToken(auth);
        String username = jwtTokenProvider.getUsernameFromToken(token);

        assertThat(username).isEqualTo("johndoe");
    }

    // ── getAuthoritiesFromToken ───────────────────────────────────────────────

    @Test
    @DisplayName("getAuthoritiesFromToken extracts comma-separated authorities")
    void getAuthoritiesFromToken_returnsSingleAuthority() {
        Authentication auth = new UsernamePasswordAuthenticationToken(
                "user", null,
                List.of(new SimpleGrantedAuthority("ROLE_USER")));

        String token = jwtTokenProvider.generateToken(auth);
        String authorities = jwtTokenProvider.getAuthoritiesFromToken(token);

        assertThat(authorities).contains("ROLE_USER");
    }

    @Test
    @DisplayName("getAuthoritiesFromToken extracts multiple roles")
    void getAuthoritiesFromToken_returnsMultipleRoles() {
        Authentication auth = new UsernamePasswordAuthenticationToken(
                "admin", null,
                List.of(
                        new SimpleGrantedAuthority("ROLE_ADMIN"),
                        new SimpleGrantedAuthority("ROLE_USER")));

        String token = jwtTokenProvider.generateToken(auth);
        String authorities = jwtTokenProvider.getAuthoritiesFromToken(token);

        assertThat(authorities).contains("ROLE_ADMIN");
        assertThat(authorities).contains("ROLE_USER");
    }

    // ── validateToken ─────────────────────────────────────────────────────────

    @Test
    @DisplayName("validateToken returns true for a freshly generated token")
    void validateToken_trueForValidToken() {
        Authentication auth = new UsernamePasswordAuthenticationToken(
                "admin", null,
                List.of(new SimpleGrantedAuthority("ROLE_ADMIN")));

        String token = jwtTokenProvider.generateToken(auth);

        assertThat(jwtTokenProvider.validateToken(token)).isTrue();
    }

    @Test
    @DisplayName("validateToken returns false for a tampered token")
    void validateToken_falseForTamperedToken() {
        Authentication auth = new UsernamePasswordAuthenticationToken(
                "admin", null,
                List.of(new SimpleGrantedAuthority("ROLE_ADMIN")));

        String token = jwtTokenProvider.generateToken(auth);
        String tampered = token + "tampered";

        assertThat(jwtTokenProvider.validateToken(tampered)).isFalse();
    }

    @Test
    @DisplayName("validateToken returns false for a blank string")
    void validateToken_falseForBlankToken() {
        assertThat(jwtTokenProvider.validateToken("")).isFalse();
    }

    @Test
    @DisplayName("validateToken returns false for an expired token")
    void validateToken_falseForExpiredToken() {
        // Set expiration to -1 ms so the token is already expired
        ReflectionTestUtils.setField(jwtTokenProvider, "jwtExpiration", -1);

        Authentication auth = new UsernamePasswordAuthenticationToken(
                "admin", null,
                List.of(new SimpleGrantedAuthority("ROLE_ADMIN")));

        String expiredToken = jwtTokenProvider.generateToken(auth);

        assertThat(jwtTokenProvider.validateToken(expiredToken)).isFalse();
    }

    @Test
    @DisplayName("validateToken returns false for token signed with a different key")
    void validateToken_falseForDifferentKey() {
        // Generate with different secret
        JwtTokenProvider other = new JwtTokenProvider();
        ReflectionTestUtils.setField(other, "jwtSecret",
                "DifferentSecretKeyThatIsAlsoAtLeast256BitsLongForHS512Security0123456789ABCDEF");
        ReflectionTestUtils.setField(other, "jwtExpiration", EXPIRATION);

        Authentication auth = new UsernamePasswordAuthenticationToken(
                "admin", null,
                List.of(new SimpleGrantedAuthority("ROLE_ADMIN")));

        String foreignToken = other.generateToken(auth);

        assertThat(jwtTokenProvider.validateToken(foreignToken)).isFalse();
    }
}
