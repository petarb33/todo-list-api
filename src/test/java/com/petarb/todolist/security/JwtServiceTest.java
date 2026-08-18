package com.petarb.todolist.security;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;

import static org.assertj.core.api.Assertions.assertThat;

class JwtServiceTest {

    // HS256 needs a key of at least 32 bytes; this is 40 chars.
    private static final String SECRET = "0123456789012345678901234567890123456789";

    private JwtService jwtService;

    @BeforeEach
    void setUp() {
        jwtService = new JwtService();
        ReflectionTestUtils.setField(jwtService, "secretKey", SECRET);
        ReflectionTestUtils.setField(jwtService, "expirationMs", 3_600_000L);
    }

    @Test
    void generatedToken_roundTrips_theEmail() {
        String token = jwtService.generateToken("alice@example.com", "USER");

        assertThat(jwtService.extractEmail(token)).isEqualTo("alice@example.com");
    }

    @Test
    void validToken_isReportedValid() {
        String token = jwtService.generateToken("alice@example.com", "USER");

        assertThat(jwtService.isTokenValid(token)).isTrue();
    }

    @Test
    void garbageToken_isReportedInvalid() {
        assertThat(jwtService.isTokenValid("not-a-real-token")).isFalse();
    }

    @Test
    void expiredToken_isReportedInvalid() {
        ReflectionTestUtils.setField(jwtService, "expirationMs", -1_000L);
        String token = jwtService.generateToken("alice@example.com", "USER");

        assertThat(jwtService.isTokenValid(token)).isFalse();
    }

    @Test
    void tokenSignedWithDifferentSecret_isReportedInvalid() {
        String token = jwtService.generateToken("alice@example.com", "USER");

        JwtService other = new JwtService();
        ReflectionTestUtils.setField(other, "secretKey", "abcdefghijklmnopqrstuvwxyzabcdefghijklmn");
        ReflectionTestUtils.setField(other, "expirationMs", 3_600_000L);

        assertThat(other.isTokenValid(token)).isFalse();
    }
}
