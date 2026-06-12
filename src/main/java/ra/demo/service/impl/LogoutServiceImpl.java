package ra.demo.service.impl;

import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;
import ra.demo.model.dto.request.LogoutRequest;
import ra.demo.model.entity.RefreshToken;
import ra.demo.repository.RefreshTokenRepository;
import ra.demo.security.jwt.JWTProvider;
import ra.demo.service.LogoutService;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.time.Duration;
import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
public class LogoutServiceImpl implements LogoutService {
    private final RefreshTokenRepository refreshTokenRepository;
    private final JWTProvider jwtProvider;
    private final StringRedisTemplate redisTemplate;

    @Value("${app.redis.token-blacklist-prefix:auth:blacklist:}")
    private String tokenBlacklistPrefix;

    @Transactional
    @Override
    public void logout(String authorizationHeader, LogoutRequest request) {
        String accessToken = extractBearerToken(authorizationHeader);
        jwtProvider.validateToken(accessToken);

        blacklistAccessToken(accessToken);

        if (request != null && StringUtils.hasText(request.getRefreshToken())) {
            refreshTokenRepository.findByToken(request.getRefreshToken())
                    .ifPresent(this::revokeRefreshToken);
        }
    }

    @Override
    public boolean isAccessTokenRevoked(String accessToken) {
        // Moi request chi can EXISTS key trong Redis, nhanh hon query bang token_blacklist trong DB.
        return Boolean.TRUE.equals(redisTemplate.hasKey(buildBlacklistKey(accessToken)));
    }

    private String extractBearerToken(String authorizationHeader) {
        if (!StringUtils.hasText(authorizationHeader) || !authorizationHeader.startsWith("Bearer ")) {
            throw new IllegalArgumentException("Thieu Authorization Bearer token");
        }
        return authorizationHeader.substring(7);
    }

    private void revokeRefreshToken(RefreshToken refreshToken) {
        refreshToken.setRevoked(true);
        refreshTokenRepository.save(refreshToken);
    }

    private void blacklistAccessToken(String accessToken) {
        LocalDateTime expiryAt = jwtProvider.getExpirationFromToken(accessToken);
        Duration ttl = Duration.between(LocalDateTime.now(), expiryAt);
        if (ttl.isNegative() || ttl.isZero()) {
            ttl = Duration.ofSeconds(1);
        }

        /*
         * Redis se tu xoa key khi TTL het han, nen khong can job cleanup blacklist.
         * TTL phai bang thoi gian con lai cua access token de blacklist song vua du.
         */
        redisTemplate.opsForValue().set(buildBlacklistKey(accessToken), "revoked", ttl);
    }

    private String buildBlacklistKey(String accessToken) {
        /*
         * Khong luu raw JWT lam Redis key. Hash token de key ngan hon va tranh lo token
         * khi ai do xem danh sach key trong Redis.
         */
        return tokenBlacklistPrefix + sha256(accessToken);
    }

    private String sha256(String value) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] bytes = digest.digest(value.getBytes(StandardCharsets.UTF_8));
            StringBuilder hex = new StringBuilder();
            for (byte current : bytes) {
                hex.append(String.format("%02x", current));
            }
            return hex.toString();
        } catch (Exception e) {
            throw new IllegalStateException("Khong the hash access token", e);
        }
    }
}
