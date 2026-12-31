package com.dkb.interview_loop_app.auth;

import com.dkb.interview_loop_app.user.User;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.time.Duration;
import java.time.Instant;
import java.util.Base64;
import java.util.HexFormat;

@Service
public class RefreshTokenService {
    private final RefreshTokenRepository refreshTokenRepository;
    private final Duration ttl;
    private final Duration reuseGrace;
    private final SecureRandom random = new SecureRandom();

    public RefreshTokenService(RefreshTokenRepository refreshTokenRepository,
                               @Value("${auth.refresh-token-ttl}") Duration ttl,
                               @Value("${auth.refresh-reuse-grace}") Duration reuseGrace) {
        this.refreshTokenRepository = refreshTokenRepository;
        this.ttl = ttl;
        this.reuseGrace = reuseGrace;
    }

    // 새 토큰 발급. 원문은 여기서만 돌려주고 DB에는 해시만 남긴다
    @Transactional
    public String issue(User user) {
        Instant now = Instant.now();
        refreshTokenRepository.deleteUnusable(user, now, now.minus(reuseGrace));

        byte[] bytes = new byte[32];
        random.nextBytes(bytes);
        String token = Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
        refreshTokenRepository.save(new RefreshToken(user, hash(token), now.plus(ttl)));
        return token;
    }

    // 토큰을 확인해 사용 처리하고 주인을 돌려준다
    @Transactional
    public User use(String token) {
        Instant now = Instant.now();
        RefreshToken refreshToken = refreshTokenRepository.findByTokenHash(hash(token))
                .filter(t -> t.isUsable(now, reuseGrace))
                .orElseThrow(InvalidRefreshTokenException::new);
        refreshToken.markUsed(now);
        return refreshToken.getUser();
    }

    @Transactional
    public void revoke(String token) {
        refreshTokenRepository.deleteByTokenHash(hash(token));
    }

    private String hash(String token) {
        try {
            byte[] digest = MessageDigest.getInstance("SHA-256").digest(token.getBytes(StandardCharsets.UTF_8));
            return HexFormat.of().formatHex(digest);
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException(e);
        }
    }
}