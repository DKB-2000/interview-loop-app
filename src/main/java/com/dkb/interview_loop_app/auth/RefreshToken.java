package com.dkb.interview_loop_app.auth;

import com.dkb.interview_loop_app.user.User;
import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.OnDelete;
import org.hibernate.annotations.OnDeleteAction;

import java.time.Duration;
import java.time.Instant;

@Entity
@Table(name = "refresh_token")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class RefreshToken {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id", nullable = false)
    @OnDelete(action = OnDeleteAction.CASCADE)   // 사용자가 지워지면 토큰도 삭제
    private User user;

    @Column(nullable = false, unique = true, length = 64)
    private String tokenHash;

    @Column(nullable = false)
    private Instant expiresAt;

    private Instant usedAt;   // null이면 아직 쓰지 않은 토큰

    public RefreshToken(User user, String tokenHash, Instant expiresAt) {
        this.user = user;
        this.tokenHash = tokenHash;
        this.expiresAt = expiresAt;
    }

    public boolean isUsable(Instant now, Duration reuseGrace) {
        if (!now.isBefore(expiresAt)) {
            return false;
        }
        return usedAt == null || now.isBefore(usedAt.plus(reuseGrace));
    }

    public void markUsed(Instant now) {
        if (usedAt == null) {   // 다시 써도 유예 시간이 늘어나지 않게
            usedAt = now;
        }
    }
}