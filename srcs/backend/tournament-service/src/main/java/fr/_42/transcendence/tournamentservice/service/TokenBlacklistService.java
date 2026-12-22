package fr._42.transcendence.tournamentservice.service;

import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

@Service
public class TokenBlacklistService {

    private static final String REVOKED_BEFORE_PREFIX = "revoked_before:";

    private final StringRedisTemplate redisTemplate;

    public TokenBlacklistService(StringRedisTemplate redisTemplate) {
        this.redisTemplate = redisTemplate;
    }

    public boolean isBlacklisted(String token) {
        return Boolean.TRUE.equals(redisTemplate.hasKey(token));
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
