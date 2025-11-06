package com.cgarcia.excercise.util;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;

import javax.crypto.SecretKey;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.security.Key;
import java.util.Date;

import static org.junit.jupiter.api.Assertions.*;

class JwtUtilTest {

    private JwtUtil jwtUtil;

    private final String secret = "MySuperSecretKeyForJwtAuth123456";
    private final long expirationMs = 3600000; // 1 hour

    @BeforeEach
    void setUp() {
        jwtUtil = new JwtUtil();

        // inject propiedades en vez de usar contexto Spring
        jwtUtil.getClass().getDeclaredFields();
        inject(jwtUtil, "secretKey", secret);
        inject(jwtUtil, "expirationMs", expirationMs);
    }

    // helper para inyectar valores en campos privados
    private static void inject(Object target, String field, Object value) {
        try {
            var f = target.getClass().getDeclaredField(field);
            f.setAccessible(true);
            f.set(target, value);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    @Test
    void generateToken_shouldCreateValidJwt() {
        String email = "test@example.com";

        String token = jwtUtil.generateToken(email);
        assertNotNull(token);

        Key key = Keys.hmacShaKeyFor(secret.getBytes());

        Claims claims = Jwts.parser()
                .verifyWith((SecretKey) key)
                .build()
                .parseSignedClaims(token)
                .getPayload();

        assertEquals(email, claims.getSubject());
        assertNotNull(claims.getIssuedAt());
        assertNotNull(claims.getExpiration());

        long diff = claims.getExpiration().getTime() - claims.getIssuedAt().getTime();
        assertEquals(expirationMs, diff, 1000);  // ±1 sec tolerance
    }

    @Test
    void generateToken_shouldExpireInFuture() {
        String token = jwtUtil.generateToken("a@a.com");

        Key key = Keys.hmacShaKeyFor(secret.getBytes());

        Claims claims = Jwts.parser()
                .verifyWith((SecretKey) key)
                .build()
                .parseSignedClaims(token)
                .getPayload();

        assertTrue(claims.getExpiration().after(new Date()));
    }
}
