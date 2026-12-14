package com.nicoferreyra.picadito.auth;

import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.Instant;

@Entity
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@Table(name = "refresh_tokens")
public class RefreshToken {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id")
    private User user;

    @Column(unique = true, name = "token_hash", nullable = false)
    private String tokenHash;

    @Column(name = "expires_at", nullable = false)
    private Instant expires;

    @Column(name = "revoked_at")
    private Instant revoked;

    @Builder
    public RefreshToken(User user, String tokenHash, Instant expires) {
        this.user = user;
        this.tokenHash = tokenHash;
        this.expires = expires;
    }

    public boolean isUsable (Instant now) {
        return revoked == null && now.isBefore(expires);
    }

    public void revoke (Instant now) {
        revoked = now;
    }
}
