package fr._42.transcendence.userservice.config;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.nio.charset.StandardCharsets;
import java.security.Key;
import java.util.Date;

@Component
public class JwtUtils {
    @Value("${app.jwtSecret}")
    private String jwtSecret;
    @Value("${app.jwtExpirationMs}")
    private int jwtExpirationMs;
    @Value("${app.jwt2faExpirationMs}")
    private int jwt2faExpirationMs;

    private Key getSigningKey(){
        byte[] keyBytes = jwtSecret.getBytes(StandardCharsets.UTF_8);
        return Keys.hmacShaKeyFor(keyBytes);
    }

    public String generateJwToken(long userId, String role) {
        return buildToken(userId, role, jwtExpirationMs);       // 24 h
    }

    public String generate2faToken(long userId) {
        return buildToken(userId, "2FA", jwt2faExpirationMs);   // 5 min
    }

    private String buildToken(long userId, String role, long expirationMs) {
        long nowMs = System.currentTimeMillis();
        return Jwts.builder()
                .setSubject(String.valueOf(userId))
                .claim("role", role)
                .claim("iat_ms", nowMs)
                .setIssuedAt(new Date(nowMs))
                .setExpiration(new Date(nowMs + expirationMs))
                .signWith(getSigningKey(), SignatureAlgorithm.HS256)
                .compact();
    }

    public long getIssuedAtMsFromJwtToken(String token) {
        Claims claims = Jwts.parserBuilder()
                .setSigningKey(getSigningKey())
                .build()
                .parseClaimsJws(token)
                .getBody();
        Number iatMs = claims.get("iat_ms", Number.class);
        if (iatMs != null) {
            return iatMs.longValue();
        }
        Date issuedAt = claims.getIssuedAt();
        if (issuedAt != null) {
            return issuedAt.getTime();
        }
        return 0L;
    }

    public String getUserIdFromJwtToken(String token) {
        return Jwts.parserBuilder()
                .setSigningKey(getSigningKey())
                .build()
                .parseClaimsJws(token)
                .getBody()
                .getSubject();
    }

    public String generateInternalToken() {
        return Jwts.builder()
                .setSubject("internal-service")
                .claim("role", "INTERNAL")
                .setIssuedAt(new Date())
                .setExpiration(new Date(System.currentTimeMillis() + 30000L))
                .signWith(getSigningKey(), SignatureAlgorithm.HS256)
                .compact();
    }

        public String getRoleFromJwtToken(String token) {
        return Jwts.parserBuilder()
                .setSigningKey(getSigningKey())
                .build()
                .parseClaimsJws(token)
                .getBody()
                .get("role", String.class);
    }

    public void validateJwtToken(String authToken) {
            Jwts.parserBuilder()
                    .setSigningKey(getSigningKey())
                    .build()
                    .parseClaimsJws(authToken);
    }

    public long getRemainingTime(String token) {
        Date expiration = Jwts.parserBuilder()
                .setSigningKey(getSigningKey())
                .build()
                .parseClaimsJws(token)
                .getBody()
                .getExpiration();

        long remainingTime = expiration.getTime() - System.currentTimeMillis();
        if (remainingTime < 0)
            return 0;
        return remainingTime;
    }
}
