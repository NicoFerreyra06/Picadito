package com.nicoferreyra.picadito.auth;

import org.springframework.transaction.annotation.Transactional;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.time.Duration;
import java.time.Instant;
import java.util.Base64;
import java.util.HexFormat;
import java.util.Optional;

@Service
public class RefreshTokenService {

    private static final int TOKEN_BYTES = 32;

    private final RefreshTokenRepository refreshTokenRepository;
    private final Duration duration;
    private final SecureRandom secureRandom = new SecureRandom();

    public RefreshTokenService(RefreshTokenRepository refreshTokenRepository,
                               @Value("${auth.refresh-token-expiration}") Duration duration) {
        this.refreshTokenRepository = refreshTokenRepository;
        this.duration = duration;
    }

    public String generateToken(User user) {
        byte[] bytes = new byte[TOKEN_BYTES];
        secureRandom.nextBytes(bytes);
        String token = Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);

        RefreshToken refreshToken = RefreshToken.builder()
                .user(user)
                .tokenHash(hash(token))
                .expires(Instant.now().plus(duration))
                .build();
        refreshTokenRepository.save(refreshToken);

        return token;
    }

    @Transactional
    public User redeemToken(String token) {
        String hash = hash(token);

        RefreshToken tokenHash = refreshTokenRepository.findByTokenHash(hash)
                .orElseThrow(TokenInvalidException::new);

        if (!tokenHash.isUsable(Instant.now())){
            throw new TokenInvalidException();
        }

        tokenHash.revoke(Instant.now());

        return tokenHash.getUser();
    }

    @Transactional
    public void revokeToken (String refreshToken) {
        String hash = hash(refreshToken);

        refreshTokenRepository.findByTokenHash(hash)
                .filter(token -> token.isUsable(Instant.now()))
                .ifPresent(token -> token.revoke(Instant.now()));
    }



    private String hash(String token) {
        try {
            byte[] digest = MessageDigest.getInstance("SHA-256")
                    .digest(token.getBytes(StandardCharsets.UTF_8));
            return HexFormat.of().formatHex(digest);
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException("SHA-256 no está disponible", e);
        }
    }
}
