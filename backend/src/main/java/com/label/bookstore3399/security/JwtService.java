package com.label.bookstore3399.security;

import com.label.bookstore3399.api.AppException;
import com.label.bookstore3399.model.User;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Date;
import java.util.Map;

@Service
public class JwtService {

    @Value("${app.jwt-secret}")
    private String jwtSecret;

    @Value("${app.jwt-expire-minutes:1440}")
    private long expireMinutes;

    public String createToken(User user) {
        Instant now = Instant.now();
        Instant exp = now.plus(expireMinutes, ChronoUnit.MINUTES);
        return Jwts.builder()
                .claims(Map.of(
                        "uid", user.getId(),
                        "account", user.getAccount(),
                        "role", user.getRole().name()
                ))
                .subject(user.getAccount())
                .issuedAt(Date.from(now))
                .expiration(Date.from(exp))
                .signWith(Keys.hmacShaKeyFor(jwtSecret.getBytes(StandardCharsets.UTF_8)), Jwts.SIG.HS256)
                .compact();
    }

    public JwtPrincipal parseBearerToken(String bearerToken) {
        if (!bearerToken.startsWith("Bearer ")) {
            throw new AppException(401, "登录信息无效");
        }
        String token = bearerToken.substring(7);
        try {
            Claims claims = Jwts.parser()
                    .verifyWith(Keys.hmacShaKeyFor(jwtSecret.getBytes(StandardCharsets.UTF_8)))
                    .build()
                    .parseSignedClaims(token)
                    .getPayload();
            Long userId = claims.get("uid", Number.class).longValue();
            String account = claims.get("account", String.class);
            String role = claims.get("role", String.class);
            return new JwtPrincipal(userId, account, role);
        } catch (Exception ex) {
            throw new AppException(401, "登录已过期，请重新登录");
        }
    }

    public record JwtPrincipal(Long userId, String account, String role) {
    }
}
