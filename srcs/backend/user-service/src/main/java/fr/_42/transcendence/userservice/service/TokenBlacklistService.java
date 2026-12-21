package fr._42.transcendence.userservice.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

import java.util.concurrent.TimeUnit;

@Service
public class TokenBlacklistService {

    private static final String REVOKED_BEFORE_PREFIX = "revoked_before:";

    private final StringRedisTemplate redisTemplate;
    private final long jwtExpirationMs;

    public TokenBlacklistService(StringRedisTemplate redisTemplate,
                                 @Value("${app.jwtExpirationMs:86400000}") long jwtExpirationMs) {
        this.redisTemplate = redisTemplate;
        this.jwtExpirationMs = jwtExpirationMs;
    }

    public void blacklistToken(String token, long tiempoRestanteMilisegundos) {
        if (tiempoRestanteMilisegundos <= 0)
            return;
        redisTemplate.opsForValue().set(token, "revocado", tiempoRestanteMilisegundos, TimeUnit.MILLISECONDS);
    }

    public boolean isBlacklisted(String token) {
        return Boolean.TRUE.equals(redisTemplate.hasKey(token));
    }

    public void revokeUserTokens(Long userId) {
        if (userId == null) {
            return;
        }
        long now = System.currentTimeMillis();
        redisTemplate.opsForValue().set(
                REVOKED_BEFORE_PREFIX + userId,
                String.valueOf(now),
                jwtExpirationMs,
                TimeUnit.MILLISECONDS
        );
    }

    public boolean isUserRevoked(String userId, long tokenIssuedAtMs) {
        String revokedBeforeStr = redisTemplate.opsForValue().get(REVOKED_BEFORE_PREFIX + userId);
        if (revokedBeforeStr == null) {
            return false;
        }
        try {
            long revokedBefore = Long.parseLong(revokedBeforeStr);
            return tokenIssuedAtMs <= revokedBefore;
        } catch (NumberFormatException ex) {
            return true;
        }
    }
}
