package com.intern.voice_notes.security;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class JwtUtilTest {

    private JwtUtil jwtUtil;
    private final String VALID_SECRET = "supersecretkeymustbeatleast32byteslongformac";
    private final long ACCESS_EXPIRATION = 60000; // 1 minute
    private final long REFRESH_EXPIRATION = 120000; // 2 minutes

    @BeforeEach
    void setUp() {
        jwtUtil = new JwtUtil();
        ReflectionTestUtils.setField(jwtUtil, "jwtSecret", VALID_SECRET);
        ReflectionTestUtils.setField(jwtUtil, "jwtExpirationMs", ACCESS_EXPIRATION);
        ReflectionTestUtils.setField(jwtUtil, "refreshExpirationMs", REFRESH_EXPIRATION);
        jwtUtil.init();
    }

    @Test
    void init_ShouldThrowException_WhenSecretIsMissing() {
        JwtUtil invalidJwtUtil = new JwtUtil();
        ReflectionTestUtils.setField(invalidJwtUtil, "jwtSecret", "");
        
        assertThatThrownBy(invalidJwtUtil::init)
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("JWT_SECRET environment variable is missing!");
    }

    @Test
    void init_ShouldThrowException_WhenSecretIsTooShort() {
        JwtUtil invalidJwtUtil = new JwtUtil();
        ReflectionTestUtils.setField(invalidJwtUtil, "jwtSecret", "tooshortkey");
        
        assertThatThrownBy(invalidJwtUtil::init)
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("JWT_SECRET must be at least 256 bits");
    }

    @Test
    void generateAccessToken_ShouldCreateValidToken() {
        String email = "test@example.com";
        String token = jwtUtil.generateAccessToken(email);

        assertThat(token).isNotEmpty();
        assertThat(jwtUtil.validateToken(token)).isTrue();
        assertThat(jwtUtil.getEmailFromToken(token)).isEqualTo(email);
    }

    @Test
    void generateRefreshToken_ShouldCreateValidToken() {
        String email = "test@example.com";
        String token = jwtUtil.generateRefreshToken(email);

        assertThat(token).isNotEmpty();
        assertThat(jwtUtil.validateToken(token)).isTrue();
        assertThat(jwtUtil.getEmailFromToken(token)).isEqualTo(email);
    }

    @Test
    void validateToken_ShouldReturnFalse_WhenTokenIsMalformed() {
        assertThat(jwtUtil.validateToken("invalid.token.here")).isFalse();
    }

    @Test
    void validateToken_ShouldReturnFalse_WhenTokenIsExpired() {
        // Create an expired JwtUtil
        JwtUtil expiredJwtUtil = new JwtUtil();
        ReflectionTestUtils.setField(expiredJwtUtil, "jwtSecret", VALID_SECRET);
        ReflectionTestUtils.setField(expiredJwtUtil, "jwtExpirationMs", -1000L); // Negative expiration makes it immediately expired
        ReflectionTestUtils.setField(expiredJwtUtil, "refreshExpirationMs", REFRESH_EXPIRATION);
        expiredJwtUtil.init();

        String expiredToken = expiredJwtUtil.generateAccessToken("expired@example.com");
        
        assertThat(jwtUtil.validateToken(expiredToken)).isFalse();
    }
}
