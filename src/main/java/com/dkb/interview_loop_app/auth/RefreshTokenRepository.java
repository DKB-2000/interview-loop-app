package com.dkb.interview_loop_app.auth;

import com.dkb.interview_loop_app.user.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;

import java.time.Instant;
import java.util.Optional;

public interface RefreshTokenRepository extends JpaRepository<RefreshToken, Long> {
    Optional<RefreshToken> findByTokenHash(String tokenHash);

    void deleteByTokenHash(String tokenHash);

    // 만료됐거나 유예 시간이 지난 토큰 정리
    @Modifying
    @Query("delete from RefreshToken t where t.user = :user and (t.expiresAt <= :now or t.usedAt <= :usedBefore)")
    void deleteUnusable(User user, Instant now, Instant usedBefore);
}