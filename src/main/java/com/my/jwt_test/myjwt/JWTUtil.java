package com.my.jwt_test.myjwt;

import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.Date;
import java.util.Map;

@Component
public class JWTUtil {

    private final SecretKey key;
    private final long accessExp;
    private final long refreshExp;

    public JWTUtil(
            @Value("${jwt.secret}") String secret,
            @Value("${jwt.access-exp-seconds}") long accessExp,
            @Value("${jwt.refresh-exp-seconds}") long refreshExp) {

        // 시크릿 문자열로 HMAC-SHA 키 생성 (Secretkey 반환)
        this.key = Keys.hmacShaKeyFor(secret.getBytes(StandardCharsets.UTF_8));
        this.accessExp = accessExp;
        this.refreshExp = refreshExp;
    }

    public String createAccessToken(String username, String role) {
        return buildToken(username, role, accessExp);
    }
    public String createRefreshToken(String username, String role) {
        return buildToken(username, role, refreshExp);
    }

    private String buildToken(String username, String role, long expSeconds) {
        Instant now = Instant.now();
        return Jwts.builder()
                .subject(username)
                .claims(Map.of("role", role))
                .issuedAt(Date.from(now))
                .expiration(Date.from(now.plusSeconds(expSeconds)))
                .signWith(key)
                .compact();
    }

    public String getUsername(String token) {
        return Jwts.parser().verifyWith(key).build()
                .parseSignedClaims(token).getPayload().getSubject();
    }

    public String getRole(String token) {
        Object r = Jwts.parser().verifyWith(key).build()
                .parseSignedClaims(token).getPayload().get("role");
        return r == null ? null : r.toString();
    }

    public boolean isExpired(String token) {
        Date exp = Jwts.parser().verifyWith(key).build()
                .parseSignedClaims(token).getPayload().getExpiration();
        return exp.before(new Date());
    }
}
